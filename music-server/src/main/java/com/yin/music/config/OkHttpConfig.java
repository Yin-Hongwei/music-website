package com.yin.music.config;

import java.util.concurrent.TimeUnit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import okhttp3.OkHttpClient;

/**
 * 本机 / 远程 AI 服务（对话/作词、音频生成）调用用的 HTTP 客户端。
 * 超时来自 {@code app.ai.http.*}，可按部署环境调整；对话为流式响应，读超时需放宽。
 */
@Configuration
public class OkHttpConfig {

    private final AiMusicProperties aiProperties;

    public OkHttpConfig(AiMusicProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    @Bean
    public OkHttpClient okHttpClient() {
        AiMusicProperties.Http http = aiProperties.getHttp();
        return new OkHttpClient.Builder()
                .connectTimeout(http.getConnectTimeoutSeconds(), TimeUnit.SECONDS)
                .readTimeout(http.getReadTimeoutSeconds(), TimeUnit.SECONDS)
                .writeTimeout(http.getWriteTimeoutSeconds(), TimeUnit.SECONDS)
                .build();
    }
}
