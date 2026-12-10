package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;

import com.yin.music.exception.UnauthorizedException;

class SessionUserTest {

    @Test
    void getUserIdSupportsIntegerAndOtherNumber() {
        HttpSession session = mock(HttpSession.class);

        when(session.getAttribute(SessionUser.ATTR_USER_ID)).thenReturn(7);
        assertThat(SessionUser.getUserId(session)).isEqualTo(7);

        when(session.getAttribute(SessionUser.ATTR_USER_ID)).thenReturn(9L);
        assertThat(SessionUser.getUserId(session)).isEqualTo(9);

        when(session.getAttribute(SessionUser.ATTR_USER_ID)).thenReturn("7");
        assertThat(SessionUser.getUserId(session)).isNull();

        assertThat(SessionUser.getUserId(null)).isNull();
    }

    @Test
    void bindStoresUserIdentity() {
        HttpSession session = mock(HttpSession.class);

        SessionUser.bind(session, 3, "alice");

        verify(session).setAttribute(SessionUser.ATTR_USER_ID, 3);
        verify(session).setAttribute(SessionUser.ATTR_USERNAME, "alice");
    }

    @Test
    void isAdminRequiresNonBlankName() {
        HttpSession session = mock(HttpSession.class);

        when(session.getAttribute(SessionUser.ATTR_ADMIN_NAME)).thenReturn("root");
        assertThat(SessionUser.isAdmin(session)).isTrue();

        when(session.getAttribute(SessionUser.ATTR_ADMIN_NAME)).thenReturn("   ");
        assertThat(SessionUser.isAdmin(session)).isFalse();

        when(session.getAttribute(SessionUser.ATTR_ADMIN_NAME)).thenReturn(null);
        assertThat(SessionUser.isAdmin(session)).isFalse();

        assertThat(SessionUser.isAdmin(null)).isFalse();
    }

    @Test
    void requireUserIdThrowsWhenMissing() {
        HttpSession session = mock(HttpSession.class);

        assertThatThrownBy(() -> SessionUser.requireUserId(session))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("请先登录");
    }

    @Test
    void requireAdminThrowsWhenNotAdmin() {
        HttpSession session = mock(HttpSession.class);

        assertThatThrownBy(() -> SessionUser.requireAdmin(session))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("请先登录管理后台");
    }

    @Test
    void adminMayActOnRequestedUser() {
        HttpSession admin = mock(HttpSession.class);
        when(admin.getAttribute(SessionUser.ATTR_ADMIN_NAME)).thenReturn("root");

        assertThat(SessionUser.resolveMutableUserId(admin, 42)).isEqualTo(42);

        assertThatThrownBy(() -> SessionUser.resolveMutableUserId(admin, null))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("缺少用户 ID");
    }

    @Test
    void appUserCanOnlyActAsSelf() {
        HttpSession user = mock(HttpSession.class);
        when(user.getAttribute(SessionUser.ATTR_USER_ID)).thenReturn(5);

        assertThat(SessionUser.resolveMutableUserId(user, 99)).isEqualTo(5);
    }

    @Test
    void requireAppUserOrAdminAcceptsEither() {
        HttpSession user = mock(HttpSession.class);
        when(user.getAttribute(SessionUser.ATTR_USER_ID)).thenReturn(5);
        SessionUser.requireAppUserOrAdmin(user);

        HttpSession admin = mock(HttpSession.class);
        when(admin.getAttribute(SessionUser.ATTR_ADMIN_NAME)).thenReturn("root");
        SessionUser.requireAppUserOrAdmin(admin);

        HttpSession anonymous = mock(HttpSession.class);
        assertThatThrownBy(() -> SessionUser.requireAppUserOrAdmin(anonymous))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void rotateInvalidatesOldSessionAndCreatesNew() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession old = mock(HttpSession.class);
        HttpSession fresh = mock(HttpSession.class);

        when(request.getSession(false)).thenReturn(old);
        when(request.getSession(true)).thenReturn(fresh);

        assertThat(SessionUser.rotate(request)).isSameAs(fresh);
        verify(old).invalidate();
    }

    @Test
    void rotateToleratesAlreadyInvalidatedSession() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpSession old = mock(HttpSession.class);
        HttpSession fresh = mock(HttpSession.class);

        when(request.getSession(false)).thenReturn(old);
        when(request.getSession(true)).thenReturn(fresh);
        org.mockito.Mockito.doThrow(new IllegalStateException()).when(old).invalidate();

        assertThat(SessionUser.rotate(request)).isSameAs(fresh);
    }
}
