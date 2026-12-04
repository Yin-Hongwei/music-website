package com.yin.music.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/**
 * AI 音乐相关配置（{@code app.ai.*}）。
 *
 * <p>模型名、服务地址、凭据、超时等一律由配置文件 / 环境变量注入，代码里不内置
 * 任何具体模型名或服务地址。未配置时由 {@code requireXxx()} 给出带配置键的明确报错，
 * 避免请求发出去之后才由远端返回一个看不懂的错误。</p>
 */
@ConfigurationProperties(prefix = "app.ai")
public class AiMusicProperties {

    private final Llm llm = new Llm();
    private final Music music = new Music();
    private final Audio audio = new Audio();
    private final Http http = new Http();

    public Llm getLlm() {
        return llm;
    }

    public Music getMusic() {
        return music;
    }

    public Audio getAudio() {
        return audio;
    }

    public Http getHttp() {
        return http;
    }

    /** 对话模型名；未配置时直接报出应修改的配置键 / 环境变量。 */
    public String requireLlmModel() {
        if (!StringUtils.hasText(llm.getModel())) {
            throw new IllegalStateException(
                    "未配置 AI 对话模型，请设置 app.ai.llm.model（环境变量 APP_AI_LLM_MODEL）");
        }
        return llm.getModel().trim();
    }

    /** 对话服务地址（Ollama /api/chat 或 OpenAI /chat/completions，由 protocol 决定）。 */
    public String requireLlmBaseUrl() {
        if (!StringUtils.hasText(llm.getBaseUrl())) {
            throw new IllegalStateException(
                    "未配置 AI 对话服务地址，请设置 app.ai.llm.base-url（环境变量 APP_AI_LLM_BASE_URL）");
        }
        return trimTrailingSlash(llm.getBaseUrl());
    }

    /** OpenAI 兼容协议的凭据；云端服务必须配置。 */
    public String requireLlmApiKey() {
        if (!StringUtils.hasText(llm.getApiKey())) {
            throw new IllegalStateException(
                    "未配置 AI 对话服务凭据，请设置 app.ai.llm.api-key（环境变量 APP_AI_LLM_API_KEY）");
        }
        return llm.getApiKey().trim();
    }

    /** 音频生成服务地址。 */
    public String requireMusicBaseUrl() {
        if (!StringUtils.hasText(music.getBaseUrl())) {
            throw new IllegalStateException(
                    "未配置音乐生成服务地址，请设置 app.ai.music.base-url（环境变量 APP_AI_MUSIC_BASE_URL）");
        }
        return trimTrailingSlash(music.getBaseUrl());
    }

    private static String trimTrailingSlash(String url) {
        String value = url.trim();
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    /** 对话/作词模型（LLM）相关配置。 */
    public static class Llm {

        /** 对话协议：openai（/chat/completions，默认）或 ollama（/api/chat）。 */
        private String protocol = "openai";

        /** 服务根地址；protocol=ollama 时需兼容 /api/chat、/api/generate，protocol=openai 时为其 API 根地址。 */
        private String baseUrl = "";

        /** 模型名（含版本标签，如 <模型>:<tag>），由配置提供，代码中不设默认值。 */
        private String model = "";

        /** Bearer 凭据；ollama 服务可留空，openai 协议必填。 */
        private String apiKey = "";

        /** 对话请求的 keep_alive，控制模型驻留时长。 */
        private String keepAlive = "10m";

        /** 生成音乐前是否请求卸载对话模型；仅本地共存部署需要，托管服务应关闭。 */
        private boolean unloadOnGenerate = false;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getProtocol() {
            return protocol;
        }

        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        /** 默认走 OpenAI 兼容协议，只有显式配置 ollama 才切到 /api/chat。 */
        public boolean isOpenAi() {
            return !"ollama".equalsIgnoreCase(protocol == null ? "" : protocol.trim());
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getKeepAlive() {
            return keepAlive;
        }

        public void setKeepAlive(String keepAlive) {
            this.keepAlive = keepAlive;
        }

        public boolean isUnloadOnGenerate() {
            return unloadOnGenerate;
        }

        public void setUnloadOnGenerate(boolean unloadOnGenerate) {
            this.unloadOnGenerate = unloadOnGenerate;
        }
    }

    /** 音频生成服务相关配置。 */
    public static class Music {

        private String baseUrl = "";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    /** 生成音频的本地留存配置。 */
    public static class Audio {

        /** 生成音频保留时长（小时），到期由定时任务清理。 */
        private long ttlHours = 24;

        public long getTtlHours() {
            return ttlHours;
        }

        public void setTtlHours(long ttlHours) {
            this.ttlHours = ttlHours;
        }
    }

    /** 调用 AI 服务的 HTTP 客户端超时（秒）。 */
    public static class Http {

        private long connectTimeoutSeconds = 5;
        private long readTimeoutSeconds = 300;
        private long writeTimeoutSeconds = 30;

        public long getConnectTimeoutSeconds() {
            return connectTimeoutSeconds;
        }

        public void setConnectTimeoutSeconds(long connectTimeoutSeconds) {
            this.connectTimeoutSeconds = connectTimeoutSeconds;
        }

        public long getReadTimeoutSeconds() {
            return readTimeoutSeconds;
        }

        public void setReadTimeoutSeconds(long readTimeoutSeconds) {
            this.readTimeoutSeconds = readTimeoutSeconds;
        }

        public long getWriteTimeoutSeconds() {
            return writeTimeoutSeconds;
        }

        public void setWriteTimeoutSeconds(long writeTimeoutSeconds) {
            this.writeTimeoutSeconds = writeTimeoutSeconds;
        }
    }
}
