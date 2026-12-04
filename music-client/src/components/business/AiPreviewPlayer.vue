<template>
  <div class="ai-preview-player" :class="{ 'is-playing': playing }">
    <!-- 只作为音频内核，不显示浏览器原生控件 -->
    <audio
      ref="audioRef"
      class="ai-preview-player__audio"
      :src="src"
      preload="metadata"
      @loadedmetadata="syncDuration"
      @durationchange="syncDuration"
      @timeupdate="syncTime"
      @progress="syncBuffered"
      @play="playing = true"
      @pause="playing = false"
      @ended="playing = false"
      @waiting="loading = true"
      @playing="loading = false"
      @error="loadFailed = true"
    />

    <template v-if="loadFailed">
      <span class="ai-preview-player__failed">音频加载失败</span>
      <button type="button" class="ai-preview-player__retry" @click="retry">
        重试
      </button>
    </template>

    <template v-else>
      <button
        type="button"
        class="ai-preview-player__toggle"
        :aria-label="playing ? '暂停' : '播放'"
        @click="togglePlay"
      >
        <span v-if="loading" class="ai-preview-player__spinner" aria-hidden="true" />
        <Pause v-else-if="playing" :size="17" :stroke-width="2.2" fill="currentColor" />
        <Play v-else :size="17" :stroke-width="2.2" fill="currentColor" />
      </button>

      <div class="ai-preview-player__time" aria-hidden="true">
        <span class="ai-preview-player__time-current">{{ formatTime(currentTime) }}</span>
        <span class="ai-preview-player__time-sep">/</span>
        <span>{{ formatTime(duration) }}</span>
      </div>

      <div
        ref="trackRef"
        class="ai-preview-player__track"
        :class="{ 'is-dragging': dragging }"
        role="slider"
        tabindex="0"
        aria-label="播放进度"
        :aria-valuemin="0"
        :aria-valuemax="durationSeconds"
        :aria-valuenow="currentSeconds"
        :aria-valuetext="`${formatTime(currentTime)} / ${formatTime(duration)}`"
        @pointerdown="onTrackDown"
        @pointermove="onTrackMove"
        @pointerup="onTrackUp"
        @pointercancel="onTrackUp"
        @pointerleave="onTrackLeave"
        @keydown="onTrackKeydown"
      >
        <div class="ai-preview-player__rail">
          <div class="ai-preview-player__buffer" :style="{ width: `${bufferedPercent}%` }" />
          <div class="ai-preview-player__fill" :style="{ width: `${progressPercent}%` }" />
          <span class="ai-preview-player__thumb" :style="{ left: `${progressPercent}%` }" />
        </div>
        <span
          v-if="hoverRatio !== null && duration"
          class="ai-preview-player__tooltip"
          :style="{ left: `${hoverRatio * 100}%` }"
        >
          {{ formatTime(hoverRatio * duration) }}
        </span>
      </div>
    </template>
  </div>
</template>

<script lang="ts">
/** 模块级共享：同一时刻只允许一个预览播放器出声 */
let activePause: (() => void) | null = null;
</script>

<script lang="ts" setup>
import { computed, nextTick, onUnmounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { Pause, Play } from "@lucide/vue";
import { useSongStore } from "@/store/song";

const props = defineProps<{ src: string }>();

const songStore = useSongStore();

const audioRef = ref<HTMLAudioElement | null>(null);
const trackRef = ref<HTMLElement | null>(null);

const playing = ref(false);
const loading = ref(false);
const loadFailed = ref(false);
const currentTime = ref(0);
const duration = ref(0);
const buffered = ref(0);
const dragging = ref(false);
const hoverRatio = ref<number | null>(null);

const durationSeconds = computed(() => Math.round(duration.value));
const currentSeconds = computed(() => Math.round(currentTime.value));
const progressPercent = computed(() =>
  duration.value ? Math.min(100, (currentTime.value / duration.value) * 100) : 0,
);
const bufferedPercent = computed(() =>
  duration.value ? Math.min(100, (buffered.value / duration.value) * 100) : 0,
);

function formatTime(value: number) {
  if (!Number.isFinite(value) || value < 0) return "--:--";
  const total = Math.floor(value);
  const hours = Math.floor(total / 3600);
  const minutes = Math.floor((total % 3600) / 60);
  const seconds = total % 60;
  const pad = (num: number) => String(num).padStart(2, "0");
  return hours
    ? `${hours}:${pad(minutes)}:${pad(seconds)}`
    : `${minutes}:${pad(seconds)}`;
}

function pause() {
  audioRef.value?.pause();
}

function syncDuration() {
  const audio = audioRef.value;
  duration.value =
    audio && Number.isFinite(audio.duration) && audio.duration > 0
      ? audio.duration
      : 0;
}

function syncTime() {
  if (dragging.value || !audioRef.value) return;
  currentTime.value = audioRef.value.currentTime;
}

function syncBuffered() {
  const audio = audioRef.value;
  if (!audio || !audio.buffered.length) {
    buffered.value = 0;
    return;
  }
  buffered.value = audio.buffered.end(audio.buffered.length - 1);
}

async function togglePlay() {
  const audio = audioRef.value;
  if (!audio) return;
  if (!audio.paused) {
    pause();
    return;
  }
  // 播放新卡片时先停掉另一个预览和全局播放器，避免多路音频叠在一起
  if (activePause && activePause !== pause) activePause();
  activePause = pause;
  if (songStore.isPlay) songStore.setIsPlay(false);
  loading.value = true;
  try {
    await audio.play();
  } catch {
    ElMessage.error("音频加载失败，请稍后重试");
  } finally {
    loading.value = false;
  }
}

function retry() {
  loadFailed.value = false;
  audioRef.value?.load();
}

function ratioOf(event: PointerEvent, el: HTMLElement | null) {
  if (!el) return 0;
  const rect = el.getBoundingClientRect();
  if (!rect.width) return 0;
  return Math.min(1, Math.max(0, (event.clientX - rect.left) / rect.width));
}

function seekRatio(ratio: number) {
  const audio = audioRef.value;
  if (!audio || !duration.value) return;
  const target = Math.min(duration.value, Math.max(0, ratio * duration.value));
  audio.currentTime = target;
  currentTime.value = target;
}

function onTrackDown(event: PointerEvent) {
  if (event.button !== 0 || !duration.value) return;
  dragging.value = true;
  const el = event.currentTarget as HTMLElement;
  el.setPointerCapture(event.pointerId);
  const ratio = ratioOf(event, trackRef.value);
  hoverRatio.value = ratio;
  currentTime.value = ratio * duration.value;
}

function onTrackMove(event: PointerEvent) {
  if (!duration.value) return;
  const ratio = ratioOf(event, trackRef.value);
  hoverRatio.value = ratio;
  if (dragging.value) currentTime.value = ratio * duration.value;
}

function onTrackUp(event: PointerEvent) {
  if (!dragging.value) return;
  const ratio = ratioOf(event, trackRef.value);
  dragging.value = false;
  seekRatio(ratio);
  const el = event.currentTarget as HTMLElement;
  if (el.hasPointerCapture(event.pointerId)) {
    el.releasePointerCapture(event.pointerId);
  }
}

function onTrackLeave() {
  if (!dragging.value) hoverRatio.value = null;
}

function onTrackKeydown(event: KeyboardEvent) {
  const audio = audioRef.value;
  if (!audio || !duration.value) return;
  const step = event.shiftKey ? 10 : 5;
  let target: number;
  switch (event.key) {
    case "ArrowRight":
    case "ArrowUp":
      target = audio.currentTime + step;
      break;
    case "ArrowLeft":
    case "ArrowDown":
      target = audio.currentTime - step;
      break;
    case "Home":
      target = 0;
      break;
    case "End":
      target = duration.value;
      break;
    default:
      return;
  }
  event.preventDefault();
  const clamped = Math.min(duration.value, Math.max(0, target));
  audio.currentTime = clamped;
  currentTime.value = clamped;
}

watch(
  () => props.src,
  async () => {
    pause();
    currentTime.value = 0;
    duration.value = 0;
    buffered.value = 0;
    loadFailed.value = false;
    await nextTick();
    audioRef.value?.load();
  },
);

onUnmounted(() => {
  pause();
  if (activePause === pause) activePause = null;
});

// 全局播放器开始播放时让出声音
watch(
  () => songStore.isPlay,
  (playing) => {
    if (playing) pause();
  },
);

defineExpose({ pause });
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.ai-preview-player {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  box-sizing: border-box;
  width: 100%;
  min-height: 68px;
  padding: 10px 14px;
  border: 1px solid transparent;
  border-radius: 999px;
  background: var(--surface-secondary);
}

.ai-preview-player__audio {
  display: none;
}

.ai-preview-player__toggle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  flex-shrink: 0;
  padding: 0;
  border: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, #5cbcff, #2a91f0);
  box-shadow: 0 4px 12px rgba(48, 164, 252, 0.32);
  color: #fff;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;

  &:hover {
    transform: scale(1.06);
    box-shadow: 0 6px 16px rgba(48, 164, 252, 0.4);
  }

  &:active {
    transform: scale(0.95);
  }

  &:focus-visible {
    outline: 2px solid var(--accent);
    outline-offset: 3px;
  }

  :deep(svg) {
    margin-left: 2px;
  }
}

.is-playing .ai-preview-player__toggle :deep(svg) {
  margin-left: 0;
}

.ai-preview-player__spinner {
  width: 17px;
  height: 17px;
  box-sizing: border-box;
  border: 2px solid rgba(255, 255, 255, 0.4);
  border-top-color: #fff;
  border-radius: 50%;
  animation: ai-preview-spin 0.7s linear infinite;
}

@keyframes ai-preview-spin {
  to {
    transform: rotate(360deg);
  }
}

.ai-preview-player__time {
  display: flex;
  flex-shrink: 0;
  gap: 4px;
  color: var(--muted);
  font-size: 0.8125rem;
  font-variant-numeric: tabular-nums;
  letter-spacing: 0.01em;
  white-space: nowrap;
}

.ai-preview-player__time-current {
  color: var(--foreground);
  font-weight: 600;
}

.ai-preview-player__time-sep {
  opacity: 0.55;
}

.ai-preview-player__track {
  position: relative;
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 48px;
  height: 26px;
  cursor: pointer;
  touch-action: none;

  &:focus-visible {
    outline: 2px solid var(--accent);
    outline-offset: 2px;
    border-radius: 8px;
  }
}

.ai-preview-player__rail {
  position: relative;
  width: 100%;
  height: 5px;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.1);
  transition: height 0.15s ease;
}

.ai-preview-player__track:hover .ai-preview-player__rail,
.ai-preview-player__track.is-dragging .ai-preview-player__rail {
  height: 7px;
}

.ai-preview-player__buffer,
.ai-preview-player__fill {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  border-radius: 999px;
  pointer-events: none;
}

.ai-preview-player__buffer {
  background: rgba(0, 0, 0, 0.08);
}

.ai-preview-player__fill {
  background: linear-gradient(90deg, #69c6ff, var(--accent));
}

.ai-preview-player__thumb {
  position: absolute;
  top: 50%;
  width: 12px;
  height: 12px;
  box-sizing: border-box;
  border: 2px solid var(--accent);
  border-radius: 50%;
  background: #fff;
  box-shadow: 0 1px 5px rgba(0, 0, 0, 0.18);
  opacity: 0;
  pointer-events: none;
  transform: translate(-50%, -50%);
  transition: opacity 0.15s ease;
}

.ai-preview-player__track:hover .ai-preview-player__thumb,
.ai-preview-player__track:focus-visible .ai-preview-player__thumb,
.ai-preview-player__track.is-dragging .ai-preview-player__thumb {
  opacity: 1;
}

.ai-preview-player__tooltip {
  position: absolute;
  bottom: calc(100% + 8px);
  padding: 3px 7px;
  border-radius: 6px;
  background: var(--foreground);
  color: #fff;
  font-size: 0.6875rem;
  font-variant-numeric: tabular-nums;
  line-height: 1.4;
  white-space: nowrap;
  pointer-events: none;
  transform: translateX(-50%);
}

.ai-preview-player__failed {
  flex: 1;
  color: var(--muted);
  font-size: 0.8125rem;
}

.ai-preview-player__retry {
  padding: 5px 12px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: var(--surface);
  color: var(--accent);
  font-size: 0.8125rem;
  cursor: pointer;

  &:hover {
    border-color: var(--accent);
  }
}

@media screen and (max-width: $sm) {
  .ai-preview-player {
    gap: 8px;
    padding: 8px 10px;
  }

  .ai-preview-player__time {
    font-size: 0.75rem;
  }
}

@media (prefers-reduced-motion: reduce) {
  .ai-preview-player__toggle,
  .ai-preview-player__rail,
  .ai-preview-player__thumb {
    transition: none;
  }

  .ai-preview-player__spinner {
    animation-duration: 1.6s;
  }
}
</style>
