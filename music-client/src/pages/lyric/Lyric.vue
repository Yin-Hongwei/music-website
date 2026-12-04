<template>
  <main class="lyric-page">
    <section class="lyric-content">
      <section class="lyric-track">
        <div class="lyric-panel" :class="{ 'is-static': !hasTiming }">
          <transition-group name="lyric-fade">
            <ul
              :style="{ top: lrcTop }"
              class="has-lyric"
              :class="{ 'is-static': !hasTiming }"
              v-if="lyricArr.length"
              key="has-lyric"
            >
              <li
                v-for="(item, index) in lyricArr"
                :key="index"
                :class="{ 'is-active': index === activeLyricIndex }"
                @click="seekToLyric(item[0])"
              >
                {{ item[1] }}
              </li>
            </ul>
            <div v-else class="no-lyric" key="no-lyric">
              <span>暂无歌词</span>
            </div>
          </transition-group>
        </div>
      </section>
      <aside class="lyric-art">
        <div class="vinyl-disc">
          <div class="vinyl-inner-ring"></div>
          <el-image class="song-pic" fit="cover" :src="attachImageUrl(songPic)" />
        </div>
        <header class="song-meta song-meta--right">
          <h1 class="song-title">{{ songTitle || "未知歌曲" }}</h1>
          <p class="song-singer">{{ singerName || "未知歌手" }}</p>
        </header>
      </aside>
    </section>
  </main>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from "vue";

import { useSongStore } from "../../store/song";
import { attachImageUrl, parseLyric } from "../../utils";

const songStore = useSongStore();

type LyricLine = [number, string];

const lyricArr = ref<LyricLine[]>([]); // 当前歌曲的歌词（每行一句）
const hasTiming = ref(false); // 是否带时间戳（AI 歌词为纯文本，静态展示）
const activeLyricIndex = ref(-1);
const lyricLineHeight = ref(54);
const lyricScrollOffset = 50;
const songId = computed(() => songStore.songId); // 歌曲ID
const lyric = computed(() => songStore.lyric); // 歌词
const currentPlayList = computed(() => songStore.currentPlayList); // 存放的音乐
const currentPlayIndex = computed(() => songStore.currentPlayIndex); // 当前歌曲在歌曲列表的位置
const curTime = computed(() => songStore.curTime);
const songTitle = computed(() => songStore.songTitle); // 歌名
const singerName = computed(() => songStore.singerName); // 歌手名
const songPic = computed(() => songStore.songPic); // 歌曲图片

const lrcTop = computed(() =>
  hasTiming.value
    ? `${-Math.max(activeLyricIndex.value, 0) * lyricLineHeight.value + lyricScrollOffset}px`
    : "0px",
);

/** 将一行歌词拆成「一句一行」，并在本行与下一行时间之间插值 */
function expandLyricOneSentencePerLine(lines: LyricLine[]): LyricLine[] {
  const out: LyricLine[] = [];

  const resolveNextTime = (start: number, currentTime: number) => {
    for (let k = start + 1; k < lines.length; k++) {
      if (lines[k][0] > currentTime) return lines[k][0];
    }
    return currentTime + 3;
  };

  for (let i = 0; i < lines.length; i++) {
    const [t, raw] = lines[i];
    const text = String(raw || "").trim();
    if (!text) continue;
    const nextT = resolveNextTime(i, t);
    const chunks = splitIntoSingleSentences(text);
    if (chunks.length <= 1) {
      out.push([t, text]);
      continue;
    }
    const span = Math.max(0.6, nextT - t);
    chunks.forEach((chunk, j) => {
      out.push([t + (span * j) / chunks.length, chunk]);
    });
  }
  return out.sort((a, b) => a[0] - b[0]);
}

function splitIntoSingleSentences(text: string): string[] {
  const trimmed = text.trim();
  if (!trimmed) return [];
  const byEnd = trimmed
    .split(/(?<=[。！？；])/u)
    .map((s) => s.trim())
    .filter(Boolean);
  if (byEnd.length > 1) return byEnd;
  if (/[,，]/.test(trimmed)) {
    return trimmed
      .split(/[,，]/)
      .map((s) => s.trim())
      .filter(Boolean);
  }
  // 有些歌词没有标点，会用多个空格分隔成两句
  const bySpaces = trimmed
    .split(/[\s\u3000]{2,}/)
    .map((s) => s.trim())
    .filter(Boolean);
  if (bySpaces.length > 1) return bySpaces;
  return [trimmed];
}

function resolveLyricText(): string {
  if (typeof lyric.value === "string" && lyric.value.trim()) {
    return lyric.value;
  }
  const currentSong = currentPlayList.value[currentPlayIndex.value];
  if (currentSong?.lyric && typeof currentSong.lyric === "string") {
    return currentSong.lyric;
  }
  return "";
}

function syncActiveLyricIndex(time: number) {
  if (!hasTiming.value || !lyricArr.value.length) {
    activeLyricIndex.value = -1;
    return;
  }

  let index = -1;
  for (let i = lyricArr.value.length - 1; i >= 0; i--) {
    if (time >= lyricArr.value[i][0]) {
      index = i;
      break;
    }
  }
  activeLyricIndex.value = index;
}

function resolveCurrentLyric() {
  if (typeof window !== "undefined") {
    lyricLineHeight.value = window.matchMedia("(max-width: 668px)").matches
      ? 46
      : 54;
  }
  const lyricText = resolveLyricText();
  const parsed = lyricText ? parseLyric(lyricText) : [];
  hasTiming.value = parsed.some(([time]) => time >= 0);
  lyricArr.value = hasTiming.value ? expandLyricOneSentencePerLine(parsed) : parsed;
  syncActiveLyricIndex(curTime.value);
}

watch([songId, lyric], resolveCurrentLyric, { immediate: true });

watch(curTime, syncActiveLyricIndex, { immediate: true });

function seekToLyric(seconds: number) {
  if (!hasTiming.value || Number.isNaN(seconds) || seconds < 0) return;
  songStore.setChangeTime(seconds);
}
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";
@import "@/assets/css/global.scss";

.lyric-page {
  height: calc(100vh - var(--header-height) - var(--player-height));
  padding: 36px 56px calc(var(--player-height) + 24px);
  background: linear-gradient(180deg, #f5f5f7 0%, #e8f0fb 100%);
  overflow: hidden;
  box-sizing: border-box;
}

.lyric-content {
  max-width: 1280px;
  height: 100%;
  margin: 0 auto;
  display: grid;
  grid-template-columns: minmax(460px, 1fr) minmax(360px, 520px);
  gap: 24px;
  align-items: center;
}

.lyric-track {
  font-family: $font-family;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.song-meta {
  margin-bottom: 18px;
}

.song-title {
  margin: 0;
  font-size: 30px;
  line-height: 1.25;
  color: var(--foreground);
  font-weight: 700;
}

.song-singer {
  margin: 8px 0 0;
  font-size: 18px;
  color: var(--muted);
}

.lyric-panel {
  position: relative;
  height: 520px;
  overflow-y: auto;
  overflow-x: hidden;
  mask-image: linear-gradient(
    to bottom,
    transparent 0,
    #000 56px,
    #000 calc(100% - 56px),
    transparent 100%
  );
  -webkit-mask-image: linear-gradient(
    to bottom,
    transparent 0,
    #000 56px,
    #000 calc(100% - 56px),
    transparent 100%
  );

  &.is-static {
    mask-image: none;
    -webkit-mask-image: none;
  }
}

.has-lyric {
  position: relative;
  display: flex;
  flex-direction: column;
  left: 0;
  width: 100%;
  transition: top 0.2s linear;

  li {
    height: 54px;
    line-height: 54px;
    font-size: 24px;
    color: rgba(29, 29, 31, 0.32);
    font-weight: 500;
    letter-spacing: 0.01em;
    transition:
      color 0.25s ease,
      font-size 0.25s ease,
      font-weight 0.25s ease,
      opacity 0.25s ease;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    text-align: left;
    cursor: pointer;

    &.is-active {
      font-size: 34px;
      color: var(--foreground);
      font-weight: 700;
    }
  }

  &.is-static li {
    color: rgba(29, 29, 31, 0.55);
    cursor: default;
  }
}

.no-lyric {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  @include layout(flex-start, center);
  padding-top: 30px;

  span {
    font-size: 28px;
    color: rgba(31, 35, 40, 0.5);
  }
}

.lyric-art {
  @include layout(center, flex-start, column);
  gap: 20px;
}

.vinyl-disc {
  width: 500px;
  height: 500px;
  border-radius: 50%;
  background:
    radial-gradient(circle at center, rgba(31, 31, 31, 0.12) 0, rgba(31, 31, 31, 0.12) 24%, transparent 25%),
    radial-gradient(circle at center, #6f9bd8 0, #6f9bd8 56%, #9ec0ea 66%, #5f8ecc 82%, #527fba 100%);
  position: relative;
  @include layout(center, center);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.35);
}

.vinyl-inner-ring {
  width: 290px;
  height: 290px;
  border-radius: 50%;
  border: 10px solid rgba(178, 209, 241, 0.55);
  position: absolute;
}

.song-pic {
  width: 260px;
  height: 260px;
  border-radius: 50%;
  border: 6px solid rgba(255, 255, 255, 0.25);
  overflow: hidden;
}

.song-meta--right {
  width: 100%;
  @include layout(center, center, column);
  text-align: center;
}

.lyric-fade-enter,
.lyric-fade-leave-to {
  transform: translateY(18px);
  opacity: 0;
}

.lyric-fade-enter-active,
.lyric-fade-leave-active {
  transition: all 0.3s ease;
}

@media screen and (min-width: $sm) {
  .lyric-page {
    overflow: hidden;
  }
}

@media screen and (max-width: $sm) {
  .lyric-page {
    padding: 18px 16px 26px;
    overflow: hidden;
  }

  .lyric-content {
    grid-template-columns: 1fr;
  }

  .song-title {
    font-size: 24px;
  }

  .song-singer {
    font-size: 16px;
  }

  .has-lyric li {
    height: 46px;
    line-height: 46px;
    font-size: 20px;

    &.is-active {
      font-size: 28px;
    }
  }

  .lyric-panel {
    height: 420px;
    mask-image: linear-gradient(
      to bottom,
      transparent 0,
      #000 40px,
      #000 calc(100% - 40px),
      transparent 100%
    );
    -webkit-mask-image: linear-gradient(
      to bottom,
      transparent 0,
      #000 40px,
      #000 calc(100% - 40px),
      transparent 100%
    );
  }

  .lyric-art {
    display: none;
  }
}
</style>
