package com.yin.music.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

/** AI 配置全部来自 app.ai.*，代码里不应存在模型名 / 地址兜底值。 */
class AiMusicPropertiesTest {

    @Test
    void bindsAllAiSettingsFromConfiguration() {
        Map<String, Object> values = new HashMap<>();
        values.put("app.ai.llm.protocol", "openai");
        values.put("app.ai.llm.base-url", "https://llm.example.com/");
        values.put("app.ai.llm.model", "custom-model:latest");
        values.put("app.ai.llm.api-key", "secret");
        values.put("app.ai.llm.keep-alive", "30m");
        values.put("app.ai.llm.unload-on-generate", "true");
        values.put("app.ai.music.base-url", "https://music.example.com/");
        values.put("app.ai.audio.ttl-hours", "48");
        values.put("app.ai.http.read-timeout-seconds", "600");

        AiMusicProperties properties = new Binder(new MapConfigurationPropertySource(values))
                .bind("app.ai", Bindable.of(AiMusicProperties.class))
                .get();

        assertThat(properties.requireLlmModel()).isEqualTo("custom-model:latest");
        assertThat(properties.requireLlmBaseUrl()).isEqualTo("https://llm.example.com");
        assertThat(properties.requireMusicBaseUrl()).isEqualTo("https://music.example.com");
        assertThat(properties.getLlm().getApiKey()).isEqualTo("secret");
        assertThat(properties.getLlm().isOpenAi()).isTrue();
        assertThat(properties.requireLlmApiKey()).isEqualTo("secret");
        assertThat(properties.getLlm().getKeepAlive()).isEqualTo("30m");
        assertThat(properties.getLlm().isUnloadOnGenerate()).isTrue();
        assertThat(properties.getAudio().getTtlHours()).isEqualTo(48);
        assertThat(properties.getHttp().getReadTimeoutSeconds()).isEqualTo(600);
    }

    @Test
    void reportsMissingModelAndEndpointsInsteadOfUsingFallbacks() {
        AiMusicProperties properties = new AiMusicProperties();

        assertThat(properties.getLlm().getModel()).isEmpty();
        assertThat(properties.getLlm().getBaseUrl()).isEmpty();
        // 默认走 OpenAI 兼容协议，只有显式 ollama 才切到 /api/chat
        assertThat(properties.getLlm().isOpenAi()).isTrue();
        assertThat(properties.getMusic().getBaseUrl()).isEmpty();
        assertThatThrownBy(properties::requireLlmModel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_AI_LLM_MODEL");
        assertThatThrownBy(properties::requireLlmBaseUrl)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_AI_LLM_BASE_URL");
        assertThatThrownBy(properties::requireMusicBaseUrl)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_AI_MUSIC_BASE_URL");
        assertThatThrownBy(properties::requireLlmApiKey)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("APP_AI_LLM_API_KEY");
    }
}
