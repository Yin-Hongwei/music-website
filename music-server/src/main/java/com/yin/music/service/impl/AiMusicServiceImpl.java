package com.yin.music.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.yin.music.config.AiMusicProperties;
import com.yin.music.config.MediaProperties;
import com.yin.music.mapper.AiChatConversationMapper;
import com.yin.music.mapper.AiChatSessionMapper;
import com.yin.music.mapper.AiMusicHistoryMapper;
import com.yin.music.mapper.AppUserMapper;
import com.yin.music.model.domain.AiChatConversation;
import com.yin.music.model.domain.AiChatSession;
import com.yin.music.model.domain.AiMusicHistory;
import com.yin.music.model.domain.AppUser;
import com.yin.music.model.request.AiChatRequest;
import com.yin.music.model.request.AiGenerateRequest;
import com.yin.music.model.response.AiConversationDetailResponse;
import com.yin.music.model.response.AiConversationSummaryResponse;
import com.yin.music.model.response.AiHistoryResponse;
import com.yin.music.model.response.AiReviewItemResponse;
import com.yin.music.model.response.AiSquareItemResponse;
import com.yin.music.model.response.AiTaskStatusResponse;
import com.yin.music.service.AiMusicService;
import com.yin.music.support.AiConversationText;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.BufferedSource;

/**
 * AI 音乐：对话/作词服务负责流式文本生成，音频生成服务负责合成音频。
 * 任务状态保存在内存中，音频写本地 media 目录并定时清理。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiMusicServiceImpl implements AiMusicService {

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final int MIN_DURATION_SECONDS = 10;
    private static final int MAX_DURATION_SECONDS = 120;
    private static final int MAX_SESSION_CHARS = 1_000_000;
    /** 与 ai_music_history 的列宽保持一致，避免超长字符串写库失败被吞掉 */
    private static final int MAX_GENRE_CHARS = 32;
    private static final int MAX_VOCAL_LANGUAGE_CHARS = 8;
    private static final int MAX_VOCAL_GENDER_CHARS = 16;
    private static final int MAX_VOCAL_TIMBRE_CHARS = 64;

    private static final String SYSTEM_PROMPT = String.join("\n",
            "你是「Yin Music」的音乐创作助手，擅长作词与歌曲风格设计，用简体中文简短交流。",
            "当用户描述想做的歌曲时，请直接给出一版可演唱的完整歌词，并严格按以下格式输出（不要使用 Markdown 代码块）：",
            "【歌词】",
            "[verse]",
            "...",
            "[chorus]",
            "...",
            "【风格提示】",
            "一行英文风格描述（曲风、乐器、情绪、速度）",
            "如果用户只是闲聊，简短回应即可，不要输出上述格式。");

    /** 按所选类型生成歌词语言约束；纯音乐则要求只输出风格提示 */
    private static String buildChatSystemPrompt(String vocalLanguage, String genre) {
        String lang = vocalLanguage == null ? "zh" : vocalLanguage.trim().toLowerCase();
        if ("instrumental".equals(lang)) {
            return SYSTEM_PROMPT
                    + "\n本次为纯音乐：不需要歌词，【歌词】部分留空，只在【风格提示】写一行英文风格描述。";
        }
        String languageRule;
        switch (lang) {
            case "en":
                languageRule = "歌词必须用英文（English）创作。";
                break;
            case "yue":
                languageRule = "歌词必须用粤语书写，使用粤语口语用字（如 係、唔、嘅、咗、佢、哋、呢、嗰、啲），不要写成普通话书面语。";
                break;
            case "ko":
                languageRule = "歌词必须用韩语（한국어）创作。";
                break;
            case "ja":
                languageRule = "歌词必须用日语创作。";
                break;
            default:
                languageRule = "歌词用简体中文创作。";
        }
        StringBuilder prompt = new StringBuilder(SYSTEM_PROMPT).append("\n").append(languageRule);
        if (genre != null && !genre.isBlank()) {
            prompt.append("\n曲风偏好：").append(genre.trim()).append("，风格提示需与之匹配。");
        }
        return prompt.toString();
    }

    /**
     * 只转发 user / assistant 两种角色：客户端若传 system 会覆盖服务端系统提示，
     * 属于提示词注入，直接拒绝而不是静默丢弃。
     */
    static List<AiChatRequest.Message> validatedChatMessages(AiChatRequest request) {
        List<AiChatRequest.Message> result = new ArrayList<>();
        if (request == null || request.getMessages() == null) {
            throw new IllegalArgumentException("消息不能为空");
        }
        int userMessages = 0;
        for (AiChatRequest.Message message : request.getMessages()) {
            if (message == null || isBlank(message.getRole()) || isBlank(message.getContent())) {
                continue;
            }
            String role = message.getRole().trim();
            if (!"user".equals(role) && !"assistant".equals(role)) {
                throw new IllegalArgumentException("非法的消息角色");
            }
            AiChatRequest.Message clean = new AiChatRequest.Message();
            clean.setRole(role);
            clean.setContent(message.getContent());
            result.add(clean);
            if ("user".equals(role)) {
                userMessages++;
            }
        }
        if (userMessages == 0) {
            throw new IllegalArgumentException("消息不能为空");
        }
        return result;
    }

    /** ACE-Step 返回的是「JSON 字符串套 JSON」，且内含未转义换行，需宽松解析 */
    private final JsonMapper json = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();

    private final OkHttpClient okHttpClient;
    private final AiMusicProperties aiProperties;
    private final MediaProperties mediaProperties;
    private final AiMusicHistoryMapper historyMapper;
    private final AiChatSessionMapper chatSessionMapper;
    private final AiChatConversationMapper conversationMapper;
    private final AppUserMapper appUserMapper;

    private final Map<String, TaskState> tasks = new ConcurrentHashMap<>();
    private final Map<Integer, Object> migrationLocks = new ConcurrentHashMap<>();

    @Override
    public void streamChat(AiChatRequest request, OutputStream out) throws IOException {
        String llmModel = aiProperties.requireLlmModel();
        String llmBaseUrl = aiProperties.requireLlmBaseUrl();
        String systemPrompt = buildChatSystemPrompt(
                request == null ? null : request.getVocalLanguage(),
                request == null ? null : clip(request.getGenre(), MAX_GENRE_CHARS));
        List<AiChatRequest.Message> messages = validatedChatMessages(request);

        boolean openAi = aiProperties.getLlm().isOpenAi();
        if (openAi) {
            // OpenAI 兼容服务需要凭据，缺失时提前给出可操作的配置错误
            aiProperties.requireLlmApiKey();
        }

        ObjectNode body = json.createObjectNode();
        body.put("model", llmModel);
        body.put("stream", true);
        if (!openAi) {
            // keep_alive 是 Ollama 专有参数，OpenAI 兼容协议不认
            body.put("keep_alive", aiProperties.getLlm().getKeepAlive());
        }
        ArrayNode jsonMessages = body.putArray("messages");
        jsonMessages.addObject().put("role", "system").put("content", systemPrompt);
        for (AiChatRequest.Message message : messages) {
            jsonMessages.addObject().put("role", message.getRole()).put("content", message.getContent());
        }
        String path = openAi ? "/chat/completions" : "/api/chat";

        Request http = llmRequestBuilder(llmBaseUrl + path)
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response response = okHttpClient.newCall(http).execute()) {
            ResponseBody responseBody = response.body();
            if (!response.isSuccessful() || responseBody == null) {
                String detail = responseBody == null ? "" : clip(responseBody.string(), 200);
                throw new IllegalStateException("AI 对话服务返回错误 " + response.code() + " " + detail);
            }
            BufferedSource source = responseBody.source();
            String line;
            while ((line = source.readUtf8Line()) != null) {
                if (openAi ? handleOpenAiSseLine(line, json, out) : handleOllamaLine(line, out)) {
                    break;
                }
            }
        }
    }

    /** 处理 Ollama /api/chat 的一行 JSON；返回 true 表示流结束。 */
    private boolean handleOllamaLine(String line, OutputStream out) throws IOException {
        if (line.trim().isEmpty()) {
            return false;
        }
        JsonNode node = json.readTree(line);
        if (node.hasNonNull("error")) {
            throw new IllegalStateException(upstreamErrorMessage(node));
        }
        writeChunk(node.path("message").path("content").asText(""), out);
        return node.path("done").asBoolean(false);
    }

    /** 处理 OpenAI 兼容 SSE：只认 data: 行，[DONE] 结束；返回 true 表示流结束。 */
    static boolean handleOpenAiSseLine(String line, JsonMapper json, OutputStream out) throws IOException {
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith(":")) {
            // 空行与 ": keep-alive" 之类的注释行
            return false;
        }
        if (!trimmed.startsWith("data:")) {
            return false;
        }
        String data = trimmed.substring("data:".length()).trim();
        if ("[DONE]".equals(data)) {
            return true;
        }
        JsonNode node = json.readTree(data);
        if (node.hasNonNull("error")) {
            throw new IllegalStateException(upstreamErrorMessage(node));
        }
        writeChunk(node.path("choices").path(0).path("delta").path("content").asText(""), out);
        return false;
    }

    private static String upstreamErrorMessage(JsonNode node) {
        JsonNode error = node.path("error");
        if (error.isObject()) {
            String message = error.path("message").asText("");
            if (!message.isEmpty()) {
                return message;
            }
        }
        String text = error.asText("");
        return text.isEmpty() ? "AI 对话服务返回错误" : text;
    }

    private static void writeChunk(String chunk, OutputStream out) throws IOException {
        if (chunk.isEmpty()) {
            return;
        }
        out.write(chunk.getBytes(StandardCharsets.UTF_8));
        out.flush();
    }

    @Override
    public List<AiConversationSummaryResponse> listConversations(Integer userId) {
        migrateLegacyChatSession(userId);
        List<AiChatConversation> rows = conversationMapper.selectList(
                new LambdaQueryWrapper<AiChatConversation>()
                        .eq(AiChatConversation::getUserId, userId)
                        .orderByDesc(AiChatConversation::getUpdateTime)
                        .orderByDesc(AiChatConversation::getId)
                        .last("LIMIT 100"));
        List<AiConversationSummaryResponse> result = new ArrayList<>(rows.size());
        for (AiChatConversation row : rows) {
            result.add(toConversationSummary(row));
        }
        return result;
    }

    @Override
    public AiConversationDetailResponse getConversation(Integer id, Integer userId) {
        AiChatConversation row = requireOwnConversation(id, userId);
        AiConversationDetailResponse response = new AiConversationDetailResponse();
        response.setTitle(row.getTitle());
        response.setPayload(row.getPayload());
        return response;
    }

    @Override
    public Integer createConversation(String payload, Integer userId) {
        String snapshot = normalizeConversationPayload(payload, true);
        AiChatConversation row = new AiChatConversation();
        row.setUserId(userId);
        row.setTitle(AiConversationText.deriveTitle(snapshot));
        row.setPayload(snapshot);
        conversationMapper.insert(row);
        return row.getId();
    }

    @Override
    public void saveConversation(Integer id, String payload, String title, Integer userId) {
        AiChatConversation row = requireOwnConversation(id, userId);
        if (payload != null) {
            String snapshot = normalizeConversationPayload(payload, false);
            row.setPayload(snapshot);
            if (isBlank(row.getTitle()) || AiConversationText.DEFAULT_TITLE.equals(row.getTitle())) {
                row.setTitle(AiConversationText.deriveTitle(snapshot));
            }
        }
        String normalized = AiConversationText.normalizeTitle(title);
        if (normalized != null) {
            row.setTitle(normalized);
        }
        conversationMapper.updateById(row);
    }

    @Override
    public boolean deleteConversation(Integer id, Integer userId) {
        AiChatConversation row = id == null ? null : conversationMapper.selectById(id);
        if (row == null || !row.getUserId().equals(userId)) {
            return false;
        }
        return conversationMapper.deleteById(id) > 0;
    }

    /** 旧版单会话快照只在用户尚无新会话时迁移一次，迁移后删除旧行避免重复导入。 */
    private void migrateLegacyChatSession(Integer userId) {
        // 迁移发生在会话列表查询中，并发首次访问时按用户加锁，避免重复导入
        Object lock = migrationLocks.computeIfAbsent(userId, key -> new Object());
        synchronized (lock) {
            try {
                Long count = conversationMapper.selectCount(new LambdaQueryWrapper<AiChatConversation>()
                        .eq(AiChatConversation::getUserId, userId));
                if (count != null && count > 0) {
                    return;
                }
                AiChatSession legacy = chatSessionMapper.selectById(userId);
                if (legacy == null || isBlank(legacy.getPayload()) || "[]".equals(legacy.getPayload().trim())) {
                    return;
                }
                String snapshot = normalizeConversationPayload(legacy.getPayload(), false);
                AiChatConversation row = new AiChatConversation();
                row.setUserId(userId);
                row.setTitle(AiConversationText.deriveTitle(snapshot));
                row.setPayload(snapshot);
                conversationMapper.insert(row);
                chatSessionMapper.deleteById(userId);
            } catch (Exception ex) {
                log.warn("迁移旧对话快照失败", ex);
            }
        }
    }

    private AiChatConversation requireOwnConversation(Integer id, Integer userId) {
        AiChatConversation row = id == null ? null : conversationMapper.selectById(id);
        if (row == null || !row.getUserId().equals(userId)) {
            throw new IllegalArgumentException("会话不存在或无权访问");
        }
        return row;
    }

    private static String normalizeConversationPayload(String payload, boolean required) {
        String snapshot = payload == null || payload.isBlank() ? "[]" : payload.trim();
        if (snapshot.length() > MAX_SESSION_CHARS) {
            throw new IllegalArgumentException("对话内容过长，请新建对话");
        }
        if (required && "[]".equals(snapshot)) {
            throw new IllegalArgumentException("对话内容为空");
        }
        return snapshot;
    }

    private static AiConversationSummaryResponse toConversationSummary(AiChatConversation row) {
        AiConversationSummaryResponse response = new AiConversationSummaryResponse();
        response.setId(row.getId());
        response.setTitle(row.getTitle());
        response.setUpdateTime(row.getUpdateTime());
        return response;
    }

    @Override
    public String createTask(AiGenerateRequest request, Integer userId) {
        if (request == null || (isBlank(request.getPrompt()) && isBlank(request.getLyrics()))) {
            throw new IllegalArgumentException("请先描述想要的音乐或提供歌词");
        }
        int duration = request.getDurationSeconds() == null ? 30 : request.getDurationSeconds();
        duration = Math.max(MIN_DURATION_SECONDS, Math.min(MAX_DURATION_SECONDS, duration));

        unloadChatModelQuietly();

        String basePrompt = request.getPrompt() == null ? "" : request.getPrompt().trim();
        String lyrics = request.getLyrics() == null ? "" : request.getLyrics().trim();
        boolean instrumental = Boolean.TRUE.equals(request.getInstrumental());
        String vocalLanguage = isBlank(request.getVocalLanguage())
                ? "zh"
                : request.getVocalLanguage().trim().toLowerCase();
        ObjectNode body = json.createObjectNode();
        String prompt = appendTag(basePrompt, clip(request.getGenre() == null ? "" : request.getGenre().trim(), 60));
        if (instrumental) {
            prompt = appendTag(prompt, "instrumental");
            body.put("lyrics", "[instrumental]");
        } else {
            prompt = appendTag(prompt, buildVoiceTag(request.getVocalGender(), request.getVocalTimbre()));
            body.put("lyrics", clip(lyrics, 4000));
        }
        body.put("prompt", clip(prompt, 800));
        body.put("thinking", false);
        body.put("vocal_language", vocalLanguage);
        body.put("time_signature", "4/4");
        body.put("audio_duration", duration);
        body.put("inference_steps", 8);
        body.put("batch_size", 1);
        body.put("audio_format", "wav");
        if (request.getBpm() != null) {
            body.put("bpm", Math.max(60, Math.min(200, request.getBpm())));
        }

        String aceTaskId = submitAceTask(body);
        String taskId = UUID.randomUUID().toString();
        tasks.put(taskId, new TaskState(aceTaskId, userId));
        saveHistory(taskId, userId, basePrompt, lyrics, vocalLanguage, instrumental, duration, request);
        return taskId;
    }

    @Override
    public AiTaskStatusResponse getTask(String taskId) {
        TaskState state = tasks.get(taskId);
        if (state == null) {
            return null;
        }
        if (isTerminal(state.status)) {
            return toResponse(taskId, state);
        }

        AceResult ace = queryAceTask(state.aceTaskId);
        if (ace == null) {
            state.status = "failed";
            state.error = "音乐生成服务暂时不可用，请稍后再试";
            syncHistory(taskId, state);
            return toResponse(taskId, state);
        }
        if (ace.status == 2) {
            state.status = "failed";
            state.error = isBlank(ace.error) ? "音乐生成失败，请重试" : ace.error;
            syncHistory(taskId, state);
        } else if (ace.status == 1) {
            if (isBlank(ace.file)) {
                state.status = "failed";
                state.error = "音频生成成功但保存失败";
                syncHistory(taskId, state);
            } else if (isTerminal(state.status)) {
                // 查询期间收到取消：放弃结果，不能把 cancelled 覆盖回 succeeded
                return toResponse(taskId, state);
            } else {
                String audioUrl;
                try {
                    audioUrl = downloadAudio(taskId, ace.file);
                } catch (IOException ex) {
                    log.warn("下载生成音频失败: {}", ex.getMessage());
                    state.status = "failed";
                    state.error = "音频保存失败：" + ex.getMessage();
                    syncHistory(taskId, state);
                    return toResponse(taskId, state);
                }
                if (isTerminal(state.status)) {
                    // 下载期间被取消：删除刚落盘的音频，保留 cancelled 状态
                    deleteAudioQuietly(taskId);
                    return toResponse(taskId, state);
                }
                state.audioUrl = audioUrl;
                state.progress = 100;
                state.stage = "done";
                state.status = "succeeded";
                syncHistory(taskId, state);
            }
        } else {
            state.progress = (int) Math.round(Math.max(0, Math.min(1, ace.progress)) * 100);
            state.stage = ace.stage;
            state.status = ace.stage != null && ace.stage.startsWith("queued") ? "queued" : "running";
        }
        return toResponse(taskId, state);
    }

    @Override
    public boolean cancelTask(String taskId, Integer userId) {
        TaskState state = tasks.get(taskId);
        if (state == null || isTerminal(state.status)) {
            return false;
        }
        // 匿名任务（无历史）允许取消；登录用户只能取消自己的任务
        if (state.userId != null && !state.userId.equals(userId)) {
            return false;
        }
        // ACE-Step 没有取消接口，这里只放弃结果，不再查询/下载
        state.status = "cancelled";
        state.stage = "cancelled";
        state.error = "已停止生成";
        syncHistory(taskId, state);
        return true;
    }

    private static boolean isTerminal(String status) {
        return "succeeded".equals(status) || "failed".equals(status) || "cancelled".equals(status);
    }

    @Override
    public List<AiHistoryResponse> listHistory(Integer userId) {
        List<AiMusicHistory> rows = historyMapper.selectList(new LambdaQueryWrapper<AiMusicHistory>()
                .eq(AiMusicHistory::getUserId, userId)
                .orderByDesc(AiMusicHistory::getCreateTime)
                .orderByDesc(AiMusicHistory::getId)
                .last("LIMIT 50"));
        List<AiHistoryResponse> result = new ArrayList<>(rows.size());
        for (AiMusicHistory row : rows) {
            result.add(toHistoryResponse(row));
        }
        return result;
    }

    @Override
    public boolean deleteHistory(Integer id, Integer userId) {
        AiMusicHistory row = historyMapper.selectById(id);
        if (row == null || !row.getUserId().equals(userId)) {
            return false;
        }
        tasks.remove(row.getTaskId());
        try {
            Files.deleteIfExists(mediaProperties.dataDir("ai-audio").resolve(row.getTaskId() + ".wav"));
        } catch (IOException ex) {
            log.warn("删除历史音频失败: {}", ex.getMessage());
        }
        return historyMapper.deleteById(id) > 0;
    }

    @Override
    public void publishTask(String taskId, Integer userId) {
        AiMusicHistory row = historyMapper.selectOne(new LambdaQueryWrapper<AiMusicHistory>()
                .eq(AiMusicHistory::getTaskId, taskId)
                .eq(AiMusicHistory::getUserId, userId));
        if (row == null) {
            throw new IllegalArgumentException("作品不存在");
        }
        if (!"succeeded".equals(row.getStatus()) || isBlank(row.getAudioUrl())) {
            throw new IllegalArgumentException("作品尚未生成完成");
        }
        if ("pending".equals(row.getReviewStatus()) || "approved".equals(row.getReviewStatus())) {
            return;
        }
        historyMapper.update(null, new LambdaUpdateWrapper<AiMusicHistory>()
                .eq(AiMusicHistory::getId, row.getId())
                .set(AiMusicHistory::getReviewStatus, "pending")
                .set(AiMusicHistory::getReviewNote, null)
                .set(AiMusicHistory::getReviewTime, null));
    }

    @Override
    public List<AiSquareItemResponse> listSquare() {
        List<AiMusicHistory> rows = historyMapper.selectList(new LambdaQueryWrapper<AiMusicHistory>()
                .eq(AiMusicHistory::getReviewStatus, "approved")
                .orderByDesc(AiMusicHistory::getReviewTime)
                .orderByDesc(AiMusicHistory::getId)
                .last("LIMIT 60"));
        Map<Integer, String> names = lookupUsernames(rows);
        List<AiSquareItemResponse> result = new ArrayList<>(rows.size());
        for (AiMusicHistory row : rows) {
            result.add(toSquareResponse(row, names.get(row.getUserId())));
        }
        return result;
    }

    @Override
    public List<AiReviewItemResponse> listReviews(String status) {
        LambdaQueryWrapper<AiMusicHistory> query = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank() && !"all".equalsIgnoreCase(status.trim())) {
            query.eq(AiMusicHistory::getReviewStatus, status.trim().toLowerCase());
        } else {
            query.ne(AiMusicHistory::getReviewStatus, "none");
        }
        List<AiMusicHistory> rows = historyMapper.selectList(
                query.orderByDesc(AiMusicHistory::getCreateTime)
                        .orderByDesc(AiMusicHistory::getId)
                        .last("LIMIT 100"));
        Map<Integer, String> names = lookupUsernames(rows);
        List<AiReviewItemResponse> result = new ArrayList<>(rows.size());
        for (AiMusicHistory row : rows) {
            result.add(toReviewResponse(row, names.get(row.getUserId())));
        }
        return result;
    }

    @Override
    public boolean review(Integer id, boolean approved, String note) {
        AiMusicHistory row = historyMapper.selectById(id);
        if (row == null || !"pending".equals(row.getReviewStatus())) {
            return false;
        }
        return historyMapper.update(null, new LambdaUpdateWrapper<AiMusicHistory>()
                .eq(AiMusicHistory::getId, id)
                .eq(AiMusicHistory::getReviewStatus, "pending")
                .set(AiMusicHistory::getReviewStatus, approved ? "approved" : "rejected")
                .set(AiMusicHistory::getReviewNote, approved ? null : clip(note, 200))
                .set(AiMusicHistory::getReviewTime, new Date())) > 0;
    }

    @Override
    public boolean takeOffline(Integer id) {
        return historyMapper.update(null, new LambdaUpdateWrapper<AiMusicHistory>()
                .eq(AiMusicHistory::getId, id)
                .eq(AiMusicHistory::getReviewStatus, "approved")
                .set(AiMusicHistory::getReviewStatus, "offline")) > 0;
    }

    private Map<Integer, String> lookupUsernames(List<AiMusicHistory> rows) {
        Set<Integer> ids = new HashSet<>();
        for (AiMusicHistory row : rows) {
            if (row.getUserId() != null) {
                ids.add(row.getUserId());
            }
        }
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Integer, String> names = new HashMap<>();
        for (AppUser user : appUserMapper.selectBatchIds(ids)) {
            names.put(user.getId(), user.getUsername());
        }
        return names;
    }

    @Scheduled(fixedDelay = 3_600_000L)
    public void cleanupExpiredTasks() {
        long cutoff = System.currentTimeMillis() - aiProperties.getAudio().getTtlHours() * 3_600_000L;
        Path audioDir = mediaProperties.dataDir("ai-audio");
        tasks.entrySet().removeIf(entry -> {
            if (entry.getValue().createdAt >= cutoff) {
                return false;
            }
            // 有历史记录的音频随历史保留，删除记录时再清理文件
            if (!isBlank(entry.getValue().audioUrl) && !hasHistory(entry.getKey())) {
                try {
                    Files.deleteIfExists(audioDir.resolve(entry.getKey() + ".wav"));
                } catch (IOException ex) {
                    log.debug("清理生成音频失败: {}", ex.getMessage());
                }
            }
            return true;
        });
    }

    private void saveHistory(String taskId, Integer userId, String prompt, String lyrics,
            String vocalLanguage, boolean instrumental, int duration, AiGenerateRequest request) {
        if (userId == null) {
            return;
        }
        try {
            AiMusicHistory row = new AiMusicHistory();
            row.setUserId(userId);
            row.setTaskId(taskId);
            row.setPrompt(clip(prompt, 800));
            row.setLyrics(instrumental ? null : clip(lyrics, 4000));
            row.setDurationSeconds(duration);
            row.setVocalLanguage(instrumental ? null : clip(vocalLanguage, MAX_VOCAL_LANGUAGE_CHARS));
            row.setInstrumental(instrumental);
            row.setGenre(isBlank(request.getGenre()) ? null
                    : clip(request.getGenre().trim(), MAX_GENRE_CHARS));
            row.setVocalGender(instrumental ? null : clip(request.getVocalGender(), MAX_VOCAL_GENDER_CHARS));
            row.setVocalTimbre(instrumental ? null : clip(request.getVocalTimbre(), MAX_VOCAL_TIMBRE_CHARS));
            row.setStatus("queued");
            historyMapper.insert(row);
        } catch (Exception ex) {
            log.warn("保存生成历史失败: {}", ex.getMessage());
        }
    }

    private void syncHistory(String taskId, TaskState state) {
        try {
            AiMusicHistory row = historyMapper.selectOne(new LambdaQueryWrapper<AiMusicHistory>()
                    .eq(AiMusicHistory::getTaskId, taskId));
            if (row == null) {
                return;
            }
            row.setStatus(state.status);
            row.setAudioUrl(state.audioUrl);
            row.setError(state.error);
            historyMapper.updateById(row);
        } catch (Exception ex) {
            log.warn("更新生成历史失败: {}", ex.getMessage());
        }
    }

    private boolean hasHistory(String taskId) {
        try {
            return historyMapper.selectCount(new LambdaQueryWrapper<AiMusicHistory>()
                    .eq(AiMusicHistory::getTaskId, taskId)) > 0;
        } catch (Exception ex) {
            log.warn("查询生成历史失败: {}", ex.getMessage());
            return true;
        }
    }

    private static AiHistoryResponse toHistoryResponse(AiMusicHistory row) {
        AiHistoryResponse response = new AiHistoryResponse();
        response.setId(row.getId());
        response.setTaskId(row.getTaskId());
        response.setPrompt(row.getPrompt());
        response.setLyrics(row.getLyrics());
        response.setDurationSeconds(row.getDurationSeconds());
        response.setVocalLanguage(row.getVocalLanguage());
        response.setInstrumental(row.getInstrumental());
        response.setGenre(row.getGenre());
        response.setVocalGender(row.getVocalGender());
        response.setVocalTimbre(row.getVocalTimbre());
        response.setStatus(row.getStatus());
        response.setError(row.getError());
        response.setAudioUrl(row.getAudioUrl());
        response.setReviewStatus(row.getReviewStatus());
        response.setCreateTime(row.getCreateTime());
        return response;
    }

    private static AiSquareItemResponse toSquareResponse(AiMusicHistory row, String authorName) {
        AiSquareItemResponse response = new AiSquareItemResponse();
        response.setId(row.getId());
        response.setPrompt(row.getPrompt());
        response.setLyrics(row.getLyrics());
        response.setDurationSeconds(row.getDurationSeconds());
        response.setVocalLanguage(row.getVocalLanguage());
        response.setInstrumental(row.getInstrumental());
        response.setGenre(row.getGenre());
        response.setVocalGender(row.getVocalGender());
        response.setVocalTimbre(row.getVocalTimbre());
        response.setAudioUrl(row.getAudioUrl());
        response.setAuthorName(authorName);
        response.setReviewTime(row.getReviewTime());
        return response;
    }

    private static AiReviewItemResponse toReviewResponse(AiMusicHistory row, String authorName) {
        AiReviewItemResponse response = new AiReviewItemResponse();
        response.setId(row.getId());
        response.setTaskId(row.getTaskId());
        response.setPrompt(row.getPrompt());
        response.setLyrics(row.getLyrics());
        response.setDurationSeconds(row.getDurationSeconds());
        response.setVocalLanguage(row.getVocalLanguage());
        response.setInstrumental(row.getInstrumental());
        response.setGenre(row.getGenre());
        response.setVocalGender(row.getVocalGender());
        response.setVocalTimbre(row.getVocalTimbre());
        response.setAudioUrl(row.getAudioUrl());
        response.setStatus(row.getStatus());
        response.setReviewStatus(row.getReviewStatus());
        response.setReviewNote(row.getReviewNote());
        response.setReviewTime(row.getReviewTime());
        response.setAuthorName(authorName);
        response.setCreateTime(row.getCreateTime());
        return response;
    }

    /** 把性别/音色转成 ACE-Step caption 标签，如 "breathy female vocal" */
    private static String buildVoiceTag(String gender, String timbre) {
        String g = gender == null ? "" : gender.trim().toLowerCase();
        if (!"female".equals(g) && !"male".equals(g)) {
            g = "";
        }
        String t = timbre == null ? "" : timbre.trim().replaceAll("[\\r\\n,]", " ");
        t = clip(t, 60).trim();
        if (g.isEmpty()) {
            return t.isEmpty() ? "" : t + " vocal";
        }
        return t.isEmpty() ? g + " vocal" : t + " " + g + " vocal";
    }

    private static String appendTag(String base, String tag) {
        if (isBlank(tag)) {
            return base;
        }
        String clean = tag.replaceAll("[\\r\\n,]", " ").trim();
        if (clean.isEmpty()) {
            return base;
        }
        return base.isEmpty() ? clean : base + ", " + clean;
    }

    private String submitAceTask(ObjectNode body) {
        Request http = new Request.Builder()
                .url(aiProperties.requireMusicBaseUrl() + "/release_task")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response response = okHttpClient.newCall(http).execute()) {
            ResponseBody responseBody = response.body();
            String text = responseBody == null ? "" : responseBody.string();
            JsonNode root = text.isEmpty() ? null : json.readTree(text);
            if (!response.isSuccessful() || root == null) {
                throw new IllegalStateException("音乐生成服务暂时不可用，请稍后再试");
            }
            JsonNode error = root.get("error");
            if (error != null && !error.isNull()) {
                throw new IllegalStateException("音乐生成服务返回错误：" + error.asText());
            }
            String aceTaskId = root.path("data").path("task_id").asText("");
            if (aceTaskId.isEmpty()) {
                throw new IllegalStateException("音乐生成服务未返回任务 id");
            }
            return aceTaskId;
        } catch (IOException ex) {
            log.warn("ACE-Step 提交失败: {}", ex.getMessage());
            throw new IllegalStateException("音乐生成服务暂时不可用，请稍后再试");
        }
    }

    private AceResult queryAceTask(String aceTaskId) {
        ObjectNode body = json.createObjectNode();
        body.putArray("task_id_list").add(aceTaskId);
        Request http = new Request.Builder()
                .url(aiProperties.requireMusicBaseUrl() + "/query_result")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response response = okHttpClient.newCall(http).execute()) {
            ResponseBody responseBody = response.body();
            if (!response.isSuccessful() || responseBody == null) {
                return null;
            }
            JsonNode root = json.readTree(responseBody.string());
            JsonNode data = root == null ? null : root.path("data");
            if (data == null || !data.isArray() || data.isEmpty()) {
                return null;
            }
            JsonNode item = data.get(0);
            AceResult result = new AceResult();
            result.status = item.path("status").asInt(0);
            String resultText = item.path("result").asText("");
            if (!isBlank(resultText)) {
                JsonNode entries = json.readTree(resultText);
                if (entries != null && entries.isArray() && !entries.isEmpty()) {
                    JsonNode entry = entries.get(0);
                    result.progress = entry.path("progress").asDouble(0);
                    result.stage = entry.path("stage").asText("");
                    result.file = entry.path("file").asText("");
                    JsonNode error = entry.get("error");
                    result.error = error == null || error.isNull() ? "" : error.asText();
                }
            }
            return result;
        } catch (IOException ex) {
            log.warn("ACE-Step 查询失败: {}", ex.getMessage());
            return null;
        }
    }

    private String downloadAudio(String taskId, String fileRef) throws IOException {
        Path audioDir = mediaProperties.dataDir("ai-audio");
        Files.createDirectories(audioDir);
        String fileName = taskId + ".wav";
        Path target = audioDir.resolve(fileName);
        String url = fileRef.startsWith("http") ? fileRef : aiProperties.requireMusicBaseUrl() + fileRef;
        Request http = new Request.Builder().url(url).get().build();
        try (Response response = okHttpClient.newCall(http).execute()) {
            ResponseBody responseBody = response.body();
            if (!response.isSuccessful() || responseBody == null) {
                throw new IOException("下载音频失败（HTTP " + response.code() + "）");
            }
            try (InputStream in = responseBody.byteStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        return "/ai-audio/" + fileName;
    }

    private void deleteAudioQuietly(String taskId) {
        try {
            Files.deleteIfExists(mediaProperties.dataDir("ai-audio").resolve(taskId + ".wav"));
        } catch (IOException ex) {
            log.debug("清理已取消任务的音频失败: {}", ex.getMessage());
        }
    }

    /** 为对话服务请求统一加上可选 Bearer 凭据（本地无鉴权服务不发送该头）。 */
    private Request.Builder llmRequestBuilder(String url) {
        Request.Builder builder = new Request.Builder().url(url);
        String apiKey = aiProperties.getLlm().getApiKey();
        if (StringUtils.hasText(apiKey)) {
            builder.header("Authorization", "Bearer " + apiKey.trim());
        }
        return builder;
    }

    /**
     * 生成音乐前按需请求卸载对话模型（本地小显存机器上两者不能同时驻留）。
     * 托管 / 远程 LLM 服务不需要也不应发起该请求，由 app.ai.llm.unload-on-generate 控制。
     */
    private void unloadChatModelQuietly() {
        AiMusicProperties.Llm llm = aiProperties.getLlm();
        if (llm.isOpenAi() || !llm.isUnloadOnGenerate() || !StringUtils.hasText(llm.getModel())
                || !StringUtils.hasText(llm.getBaseUrl())) {
            // /api/generate 是 Ollama 专有接口，OpenAI 兼容服务不能调用
            return;
        }
        ObjectNode body = json.createObjectNode();
        body.put("model", llm.getModel().trim());
        body.put("keep_alive", 0);
        String baseUrl = llm.getBaseUrl().trim().replaceAll("/+$", "");
        Request http = llmRequestBuilder(baseUrl + "/api/generate")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        try (Response ignored = okHttpClient.newCall(http).execute()) {
            log.debug("已请求释放对话模型 {}", llm.getModel());
        } catch (IOException ex) {
            log.debug("释放对话模型失败: {}", ex.getMessage());
        }
    }

    private AiTaskStatusResponse toResponse(String taskId, TaskState state) {
        return new AiTaskStatusResponse(
                taskId, state.status, state.progress, state.stage, state.audioUrl, state.error);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** 按 Unicode 码点截断，避免切开 emoji 等增补平面字符的代理对；null 原样返回 */
    static String clip(String value, int max) {
        if (value == null) {
            return null;
        }
        if (value.codePointCount(0, value.length()) <= max) {
            return value;
        }
        return value.substring(0, value.offsetByCodePoints(0, max));
    }

    private static class TaskState {
        private final String aceTaskId;
        /** 提交者；匿名任务为 null */
        private final Integer userId;
        private final long createdAt = System.currentTimeMillis();
        private volatile String status = "queued";
        private volatile int progress = 0;
        private volatile String stage = "queued";
        private volatile String audioUrl;
        private volatile String error;

        private TaskState(String aceTaskId, Integer userId) {
            this.aceTaskId = aceTaskId;
            this.userId = userId;
        }
    }

    private static class AceResult {
        private int status;
        private double progress;
        private String stage = "";
        private String file = "";
        private String error = "";
    }
}
