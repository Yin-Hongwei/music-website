package com.yin.music.service.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.yin.music.mapper.SingerMapper;
import com.yin.music.model.domain.Singer;
import com.yin.music.model.domain.Song;
import com.yin.music.model.response.SongDetailResponse;
import com.yin.music.model.response.SongResponse;

class SongAssemblerTest {

    private SingerMapper singerMapper;
    private SongAssembler assembler;

    @BeforeEach
    void setUp() {
        singerMapper = mock(SingerMapper.class);
        assembler = new SongAssembler(singerMapper);
    }

    private Singer singer(int id, String name) {
        Singer singer = new Singer();
        singer.setId(id);
        singer.setName(name);
        return singer;
    }

    private Song song(int id, int singerId, String name) {
        Song song = new Song();
        song.setId(id);
        song.setSingerId(singerId);
        song.setName(name);
        return song;
    }

    @Test
    void singerNameByIdsReturnsEmptyForBlankInput() {
        assertThat(assembler.singerNameByIds(null)).isEmpty();
        assertThat(assembler.singerNameByIds(Collections.emptyList())).isEmpty();
        assertThat(assembler.singerNameByIds(Arrays.asList((Integer) null))).isEmpty();

        verify(singerMapper, never()).selectBatchIds(anyCollection());
    }

    @Test
    void singerNameByIdsQueriesDistinctNonNullIds() {
        when(singerMapper.selectBatchIds(anyCollection()))
                .thenReturn(Arrays.asList(singer(1, "A"), singer(2, "B")));

        Map<Integer, String> names = assembler.singerNameByIds(Arrays.asList(1, 2, 1, null));

        assertThat(names).containsEntry(1, "A").containsEntry(2, "B").hasSize(2);
        verify(singerMapper, times(1)).selectBatchIds(anyCollection());
    }

    @Test
    void toResponseResolvesSingerNameAndStripsPrefix() {
        when(singerMapper.selectById(10)).thenReturn(singer(10, "周杰伦"));

        SongResponse response = assembler.toResponse(song(1, 10, "周杰伦-七里香"));

        assertThat(response.getSingerName()).isEqualTo("周杰伦");
        assertThat(response.getName()).isEqualTo("七里香");
    }

    @Test
    void toResponseToleratesMissingSinger() {
        when(singerMapper.selectById(99)).thenReturn(null);

        SongResponse response = assembler.toResponse(song(1, 99, "未知"));

        assertThat(response.getSingerName()).isEmpty();
        assertThat(response.getName()).isEqualTo("未知");
    }

    @Test
    void toResponseReturnsNullForNullSong() {
        assertThat(assembler.toResponse(null)).isNull();
        assertThat(assembler.toDetail(null)).isNull();
    }

    @Test
    void toResponseListHandlesEmptyInput() {
        assertThat(assembler.toResponseList(null)).isEmpty();
        assertThat(assembler.toResponseList(Collections.emptyList())).isEmpty();
        assertThat(assembler.toDetailList(null)).isEmpty();
        assertThat(assembler.toDetailList(Collections.emptyList())).isEmpty();

        verify(singerMapper, never()).selectBatchIds(anyCollection());
    }

    @Test
    void toResponseListBatchesSingerLookup() {
        when(singerMapper.selectBatchIds(anyCollection()))
                .thenReturn(Arrays.asList(singer(10, "A"), singer(20, "B")));

        List<Song> songs = Arrays.asList(song(1, 10, "S1"), song(2, 20, "S2"), song(3, 10, "S3"));

        List<SongResponse> responses = assembler.toResponseList(songs);

        assertThat(responses).hasSize(3);
        assertThat(responses.get(0).getSingerName()).isEqualTo("A");
        assertThat(responses.get(1).getSingerName()).isEqualTo("B");
        assertThat(responses.get(2).getSingerName()).isEqualTo("A");
        verify(singerMapper, times(1)).selectBatchIds(anyCollection());
    }

    @Test
    void toDetailUsesSingerLookup() {
        when(singerMapper.selectBatchIds(anyCollection()))
                .thenReturn(Collections.singletonList(singer(10, "A")));

        SongDetailResponse detail = assembler.toDetail(song(1, 10, "S1"));

        assertThat(detail.getSingerName()).isEqualTo("A");
        assertThat(detail.getName()).isEqualTo("S1");

        verify(singerMapper, never()).selectById(org.mockito.ArgumentMatchers.anyInt());
    }
}
