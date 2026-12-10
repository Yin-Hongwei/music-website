package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class LoginAttemptServiceTest {

    private LoginAttemptService service;

    @BeforeEach
    void setUp() {
        service = new LoginAttemptService();
        ReflectionTestUtils.setField(service, "maxFailedAttempts", 3);
        ReflectionTestUtils.setField(service, "lockMinutes", 10);
    }

    private HttpServletRequest request(String remoteAddr) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn(remoteAddr);
        return request;
    }

    @Test
    void blocksAfterMaxFailedAttempts() {
        HttpServletRequest request = request("10.0.0.1");

        service.onLoginFailure("Admin", request);
        service.onLoginFailure("Admin", request);
        assertThat(service.isBlocked("admin", request)).isFalse();

        service.onLoginFailure("admin", request);
        service.onLoginFailure("admin", request);
        service.onLoginFailure("admin", request);
        assertThat(service.isBlocked("  ADMIN ", request)).isTrue();
        assertThat(service.getRemainingSeconds("admin", request)).isPositive();
    }

    @Test
    void successClearsFailures() {
        HttpServletRequest request = request("10.0.0.2");

        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);
        service.onLoginSuccess("bob", request);

        service.onLoginFailure("bob", request);
        assertThat(service.isBlocked("bob", request)).isFalse();
    }

    @Test
    void differentIpIsIsolated() {
        HttpServletRequest first = request("10.0.0.3");
        HttpServletRequest second = request("10.0.0.4");

        service.onLoginFailure("bob", first);
        service.onLoginFailure("bob", first);
        service.onLoginFailure("bob", first);

        assertThat(service.isBlocked("bob", first)).isTrue();
        assertThat(service.isBlocked("bob", second)).isFalse();
    }

    @Test
    void prefersFirstForwardedForIp() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn(" 203.0.113.7, 10.0.0.1 ");

        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);

        assertThat(service.isBlocked("bob", request)).isTrue();

        HttpServletRequest another = mock(HttpServletRequest.class);
        when(another.getHeader("X-Forwarded-For")).thenReturn("198.51.100.9");
        assertThat(service.isBlocked("bob", another)).isFalse();
    }

    @Test
    void usesRealIpHeaderWhenForwardedForMissing() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Real-IP")).thenReturn("203.0.113.8");

        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);

        assertThat(service.isBlocked("bob", request)).isTrue();
    }

    @Test
    void lockExpiresImmediatelyWhenLockMinutesIsZero() {
        ReflectionTestUtils.setField(service, "lockMinutes", 0);
        HttpServletRequest request = request("10.0.0.5");

        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);
        service.onLoginFailure("bob", request);

        assertThat(service.isBlocked("bob", request)).isFalse();
        assertThat(service.getRemainingSeconds("bob", request)).isZero();
    }

    @Test
    void unknownAttemptHasNoRemainingSeconds() {
        assertThat(service.getRemainingSeconds("nobody", request("10.0.0.6"))).isZero();
    }
}
