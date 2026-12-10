package com.yin.music.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yin.music.model.R;
import com.yin.music.model.request.AiChatRequest;
import com.yin.music.model.request.AiConversationSaveRequest;
import com.yin.music.model.request.AiGenerateRequest;
import com.yin.music.model.response.AiHistoryResponse;
import com.yin.music.model.response.AiTaskResponse;
import com.yin.music.model.response.AiTaskStatusResponse;
import com.yin.music.service.AiMusicService;
import com.yin.music.support.SessionUser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * AI 音乐：流式对话与生成任务。
 */
@Slf4j
@RequiredArgsConstructor
@RestController
public class AiMusicController {

    private final AiMusicService aiMusicService;

    @PostMapping(value = "/ai/music/chat", produces = "text/plain;charset=UTF-8")
    public void chat(@RequestBody AiChatRequest request, HttpServletResponse response, HttpSession session) {
        // 对话会消耗 LLM 额度，必须与前端登录门禁一致；未登录由 GlobalExceptionHandler 返回 401 JSON
        SessionUser.requireUserId(session);
        response.setContentType("text/plain;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        try {
            aiMusicService.streamChat(request, response.getOutputStream());
        } catch (IllegalArgumentException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (IllegalStateException ex) {
            // 配置缺失或上游报错时保留具体原因，便于前端直接展示「未配置」等可操作信息
            log.warn("AI 对话不可用: {}", ex.getMessage());
            writeError(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE, ex.getMessage());
        } catch (Exception ex) {
            log.warn("AI 对话失败: {}", ex.toString());
            writeError(response, HttpServletResponse.SC_BAD_GATEWAY,
                    "AI 对话服务暂时不可用，请稍后再试");
        }
    }

    @GetMapping("/ai/music/conversations")
    public R<?> conversations(HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        return R.success("查询成功", aiMusicService.listConversations(userId));
    }

    @PostMapping("/ai/music/conversations")
    public R<?> createConversation(@RequestBody(required = false) AiConversationSaveRequest request,
            HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        try {
            Integer id = aiMusicService.createConversation(request == null ? null : request.getPayload(), userId);
            return R.success("已创建", Collections.singletonMap("id", id));
        } catch (IllegalArgumentException ex) {
            return R.error(ex.getMessage());
        }
    }

    @GetMapping("/ai/music/conversations/{id}")
    public R<?> conversation(@PathVariable Integer id, HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        try {
            return R.success("查询成功", aiMusicService.getConversation(id, userId));
        } catch (IllegalArgumentException ex) {
            return R.error(ex.getMessage());
        }
    }

    @PutMapping("/ai/music/conversations/{id}")
    public R<?> saveConversation(@PathVariable Integer id,
            @RequestBody(required = false) AiConversationSaveRequest request, HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        if (request == null || (request.getPayload() == null && request.getTitle() == null)) {
            return R.error("没有可保存的内容");
        }
        try {
            aiMusicService.saveConversation(id, request.getPayload(), request.getTitle(), userId);
            return R.success("已保存", true);
        } catch (IllegalArgumentException ex) {
            return R.error(ex.getMessage());
        }
    }

    @DeleteMapping("/ai/music/conversations/{id}")
    public R<?> deleteConversation(@PathVariable Integer id, HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        boolean deleted = aiMusicService.deleteConversation(id, userId);
        if (deleted) {
            return R.success("已删除", true);
        }
        return R.error("会话不存在或无权删除");
    }

    @PostMapping("/ai/music/tasks")
    public R<?> createTask(@RequestBody AiGenerateRequest request, HttpSession session) {
        try {
            // 未登录也可生成，只是不记录历史
            String taskId = aiMusicService.createTask(request, SessionUser.getUserId(session));
            return R.success("任务已创建", new AiTaskResponse(taskId));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return R.error(ex.getMessage());
        }
    }

    @GetMapping("/ai/music/history")
    public R<?> history(HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        List<AiHistoryResponse> list = aiMusicService.listHistory(userId);
        return R.success("查询成功", list);
    }

    @DeleteMapping("/ai/music/history/{id}")
    public R<?> deleteHistory(@PathVariable Integer id, HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        boolean deleted = aiMusicService.deleteHistory(id, userId);
        if (deleted) {
            return R.success("已删除", true);
        }
        return R.error("记录不存在或无权删除");
    }

    @GetMapping("/ai/music/tasks/{taskId}")
    public R<?> taskStatus(@PathVariable String taskId) {
        AiTaskStatusResponse status = aiMusicService.getTask(taskId);
        if (status == null) {
            return R.error("任务不存在或已过期");
        }
        return R.success("任务状态", status);
    }

    @PostMapping("/ai/music/tasks/{taskId}/cancel")
    public R<?> cancel(@PathVariable String taskId, HttpSession session) {
        boolean cancelled = aiMusicService.cancelTask(taskId, SessionUser.getUserId(session));
        if (cancelled) {
            return R.success("已停止生成", true);
        }
        return R.error("任务不存在、已结束或无权取消");
    }

    @PostMapping("/ai/music/tasks/{taskId}/publish")
    public R<?> publish(@PathVariable String taskId, HttpSession session) {
        Integer userId = SessionUser.requireUserId(session);
        try {
            aiMusicService.publishTask(taskId, userId);
            return R.success("已提交审核", true);
        } catch (IllegalArgumentException ex) {
            return R.error(ex.getMessage());
        }
    }

    @GetMapping("/ai/music/square")
    public R<?> square() {
        return R.success("查询成功", aiMusicService.listSquare());
    }

    private static void writeError(HttpServletResponse response, int status, String message) {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(status);
        try {
            // 不能用 getWriter()：流式分支已取过 getOutputStream()
            response.getOutputStream().write(
                    (message == null ? "AI 服务不可用" : message).getBytes(StandardCharsets.UTF_8));
            response.flushBuffer();
        } catch (IOException ignored) {
            // 客户端已断开
        }
    }
}
