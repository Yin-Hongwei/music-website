package com.yin.music.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.yin.music.config.AiMusicProperties;
import com.yin.music.config.MediaProperties;
import com.yin.music.mapper.AiChatConversationMapper;
import com.yin.music.mapper.AiChatSessionMapper;
import com.yin.music.mapper.AiMusicHistoryMapper;
import com.yin.music.mapper.AppUserMapper;
import com.yin.music.model.domain.AiChatConversation;
import com.yin.music.model.domain.AiChatSession;
import com.yin.music.model.response.AiConversationSummaryResponse;

import okhttp3.OkHttpClient;

@ExtendWith(MockitoExtension.class)
class AiMusicConversationServiceTest {

    @Mock
    private OkHttpClient okHttpClient;
    @Spy
    private AiMusicProperties aiProperties = new AiMusicProperties();
    @Mock
    private MediaProperties mediaProperties;
    @Mock
    private AiMusicHistoryMapper historyMapper;
    @Mock
    private AiChatSessionMapper chatSessionMapper;
    @Mock
    private AppUserMapper appUserMapper;
    @Mock
    private AiChatConversationMapper conversationMapper;

    @InjectMocks
    private AiMusicServiceImpl service;

    @Test
    void migratesLegacySnapshotOnce() {
        // 首次查询 count=0 触发迁移；第二次已有会话，不得重复迁移
        when(conversationMapper.selectCount(any())).thenReturn(0L, 1L);
        AiChatSession legacy = new AiChatSession();
        legacy.setUserId(7);
        legacy.setPayload("[{\"role\":\"user\",\"content\":\"写一首夏天的歌\"}]");
        when(chatSessionMapper.selectById(7)).thenReturn(legacy);
        when(conversationMapper.selectList(any())).thenReturn(Collections.emptyList());

        service.listConversations(7);
        assertThat(service.listConversations(7)).isEmpty();

        ArgumentCaptor<AiChatConversation> inserted = ArgumentCaptor.forClass(AiChatConversation.class);
        verify(conversationMapper, times(1)).insert(inserted.capture());
        assertThat(inserted.getValue().getUserId()).isEqualTo(7);
        assertThat(inserted.getValue().getTitle()).isEqualTo("写一首夏天的歌");
        verify(chatSessionMapper, times(1)).deleteById(7);
    }

    @Test
    void rejectsForeignConversation() {
        AiChatConversation row = new AiChatConversation();
        row.setId(3);
        row.setUserId(1);
        when(conversationMapper.selectById(3)).thenReturn(row);

        assertThatThrownBy(() -> service.getConversation(3, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("无权");
    }

    @Test
    void saveKeepsCustomTitle() {
        AiChatConversation row = new AiChatConversation();
        row.setId(3);
        row.setUserId(2);
        row.setTitle("我的歌");
        row.setPayload("[]");
        when(conversationMapper.selectById(3)).thenReturn(row);

        service.saveConversation(3, "[{\"role\":\"user\",\"content\":\"新内容\"}]", null, 2);

        assertThat(row.getTitle()).isEqualTo("我的歌");
        assertThat(row.getPayload()).contains("新内容");
        verify(conversationMapper).updateById(row);
    }

    @Test
    void createRejectsEmptyPayload() {
        assertThatThrownBy(() -> service.createConversation(null, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("对话内容为空");
        assertThatThrownBy(() -> service.createConversation("", 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("对话内容为空");
        assertThatThrownBy(() -> service.createConversation("   ", 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("对话内容为空");
        verify(conversationMapper, never()).insert(any(AiChatConversation.class));
    }

    @Test
    void createRejectsOversizedPayload() {
        char[] chars = new char[1_000_001];
        Arrays.fill(chars, 'a');
        String oversized = new String(chars);

        assertThatThrownBy(() -> service.createConversation(oversized, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("过长");
        verify(conversationMapper, never()).insert(any(AiChatConversation.class));
    }

    @Test
    void createInsertsRowAndReturnsId() {
        when(conversationMapper.insert(any(AiChatConversation.class))).thenAnswer(invocation -> {
            AiChatConversation row = invocation.getArgument(0);
            row.setId(9);
            return 1;
        });

        Integer id = service.createConversation("[{\"role\":\"user\",\"content\":\"写一首夏天的歌\"}]", 2);

        assertThat(id).isEqualTo(9);
        ArgumentCaptor<AiChatConversation> inserted = ArgumentCaptor.forClass(AiChatConversation.class);
        verify(conversationMapper).insert(inserted.capture());
        assertThat(inserted.getValue().getUserId()).isEqualTo(2);
        assertThat(inserted.getValue().getTitle()).isEqualTo("写一首夏天的歌");
        assertThat(inserted.getValue().getPayload())
                .isEqualTo("[{\"role\":\"user\",\"content\":\"写一首夏天的歌\"}]");
    }

    @Test
    void deleteRemovesOwnConversation() {
        AiChatConversation row = new AiChatConversation();
        row.setId(4);
        row.setUserId(2);
        when(conversationMapper.selectById(4)).thenReturn(row);
        when(conversationMapper.deleteById(4)).thenReturn(1);

        assertThat(service.deleteConversation(4, 2)).isTrue();
        verify(conversationMapper).deleteById(4);
    }

    @Test
    void deleteRejectsForeignConversation() {
        AiChatConversation row = new AiChatConversation();
        row.setId(4);
        row.setUserId(1);
        when(conversationMapper.selectById(4)).thenReturn(row);

        assertThat(service.deleteConversation(4, 2)).isFalse();
        verify(conversationMapper, never()).deleteById(any(Integer.class));
    }

    @Test
    void listMapsSummaryFields() {
        when(conversationMapper.selectCount(any())).thenReturn(1L);
        AiChatConversation row = new AiChatConversation();
        row.setId(5);
        row.setUserId(2);
        row.setTitle("夏天的歌");
        row.setUpdateTime(new Date(1_700_000_000_000L));
        when(conversationMapper.selectList(any())).thenReturn(Collections.singletonList(row));

        List<AiConversationSummaryResponse> summaries = service.listConversations(2);

        assertThat(summaries).hasSize(1);
        AiConversationSummaryResponse summary = summaries.get(0);
        assertThat(summary.getId()).isEqualTo(5);
        assertThat(summary.getTitle()).isEqualTo("夏天的歌");
        assertThat(summary.getUpdateTime()).isEqualTo(new Date(1_700_000_000_000L));
    }
}
