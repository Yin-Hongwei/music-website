package com.yin.music.model.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.yin.music.model.domain.Song;

class SongResponseTest {

    private Song song(String name) {
        Song song = new Song();
        song.setId(1);
        song.setSingerId(10);
        song.setName(name);
        return song;
    }

    @Test
    void fromCopiesFieldsAndStripsLegacyPrefix() {
        Song song = song("周杰伦 - 七里香");
        song.setUrl("/song/demo.mp3");
        song.setDuration(299);

        SongResponse response = SongResponse.from(song, "周杰伦");

        assertThat(response.getId()).isEqualTo(1);
        assertThat(response.getSingerId()).isEqualTo(10);
        assertThat(response.getSingerName()).isEqualTo("周杰伦");
        assertThat(response.getName()).isEqualTo("七里香");
        assertThat(response.getUrl()).isEqualTo("/song/demo.mp3");
        assertThat(response.getDuration()).isEqualTo(299);
    }

    @Test
    void fromWithoutSingerKeepsTrimmedTitle() {
        SongResponse response = SongResponse.from(song("  七里香  "), null);

        assertThat(response.getName()).isEqualTo("七里香");
        assertThat(response.getSingerName()).isEmpty();
    }

    @Test
    void fromNullSongReturnsNull() {
        assertThat(SongResponse.from(null)).isNull();
    }

    @Test
    void stripLegacySingerPrefixHandlesFormats() {
        assertThat(SongResponse.stripLegacySingerPrefix("周杰伦 - 七里香", "周杰伦")).isEqualTo("七里香");
        assertThat(SongResponse.stripLegacySingerPrefix("周杰伦-七里香", "周杰伦")).isEqualTo("七里香");
        assertThat(SongResponse.stripLegacySingerPrefix("七里香", "周杰伦")).isEqualTo("七里香");
        assertThat(SongResponse.stripLegacySingerPrefix("  七里香", " ")).isEqualTo("七里香");
        assertThat(SongResponse.stripLegacySingerPrefix(null, "周杰伦")).isEmpty();
    }

    @Test
    void fromListResolvesSingerNames() {
        Song first = song("七里香");
        Song second = song("晴天");
        second.setId(2);
        second.setSingerId(20);

        Map<Integer, String> names = new HashMap<>();
        names.put(10, "周杰伦");
        names.put(20, "其他");

        java.util.List<SongResponse> responses = SongResponse.fromList(Arrays.asList(first, second), names);

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getSingerName()).isEqualTo("周杰伦");
        assertThat(responses.get(1).getSingerName()).isEqualTo("其他");
    }

    @Test
    void fromListHandlesEmptyInput() {
        assertThat(SongResponse.fromList(null)).isEmpty();
        assertThat(SongResponse.fromList(Collections.emptyList())).isEmpty();
        assertThat(SongResponse.fromList(null, null)).isEmpty();
    }
}
