package com.yin.music.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class RTest {

    @Test
    void successCarriesPayload() {
        R<String> result = R.success("ok", "payload");

        assertThat(result.getCode()).isEqualTo(R.CODE_OK);
        assertThat(result.getMessage()).isEqualTo("ok");
        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getType()).isEqualTo("success");
        assertThat(result.getData()).isEqualTo("payload");
    }

    @Test
    void successWithoutData() {
        R<Object> result = R.success("ok");

        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getData()).isNull();
    }

    @Test
    void warningIsSoftFailureWithOkCode() {
        R<Object> result = R.warning("warn");

        assertThat(result.getCode()).isEqualTo(R.CODE_OK);
        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getType()).isEqualTo("warning");
        assertThat(result.getData()).isNull();
    }

    @Test
    void errorIsSoftFailureWithOkCode() {
        R<Object> result = R.error("bad");

        assertThat(result.getCode()).isEqualTo(R.CODE_OK);
        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getType()).isEqualTo("error");
    }

    @Test
    void fatalUsesServerErrorCode() {
        R<Object> result = R.fatal("boom");

        assertThat(result.getCode()).isEqualTo(R.CODE_FATAL);
        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getType()).isEqualTo("error");
    }

    @Test
    void mutatorsExposeFields() {
        R<Object> result = R.success("ok", Arrays.asList("a", "b"));
        result.setMessage("changed");

        assertThat(result.getMessage()).isEqualTo("changed");
        assertThat(result.getData()).isEqualTo(Arrays.asList("a", "b"));
    }
}
