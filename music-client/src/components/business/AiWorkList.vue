<template>
  <div class="ai-works">
    <ul v-if="rows.length" class="ai-works__list">
      <li v-for="row in rows" :key="row.item.id" class="ai-works__item">
        <span class="ai-works__index">{{ String(row.index + 1).padStart(2, "0") }}</span>
        <span class="ai-works__cover" aria-hidden="true">
          <Music2 :size="20" :stroke-width="1.6" />
        </span>
        <div class="ai-works__info">
          <p class="ai-works__name">{{ aiWorkTitle(row.item) }}</p>
          <div class="ai-works__meta">
            <span v-if="typeLabel(row.item)">{{ typeLabel(row.item) }}</span>
            <span v-if="aiGenreLabel(row.item.genre)">{{ aiGenreLabel(row.item.genre) }}</span>
            <span v-if="row.item.durationSeconds">{{ row.item.durationSeconds }} 秒</span>
            <span v-if="!row.item.instrumental && aiGenderLabel(row.item.vocalGender)">
              {{ aiGenderLabel(row.item.vocalGender) }}
            </span>
            <span v-if="!row.item.instrumental && aiTimbreLabel(row.item.vocalTimbre)">
              {{ aiTimbreLabel(row.item.vocalTimbre) }}
            </span>
            <span>{{ aiFormatDate(row.item.createTime) }}</span>
          </div>
        </div>
        <span v-if="row.status" class="ai-works__status" :class="'is-' + row.status.tone">
          {{ row.status.text }}
        </span>
        <div class="ai-works__actions">
          <el-button circle size="small" :icon="playingId === row.item.id ? Pause : Play"
            :disabled="!row.item.audioUrl" aria-label="播放" @click="toggle(row.item)" />
          <el-button circle size="small" :icon="Download" :disabled="!row.item.audioUrl" aria-label="下载"
            @click="download(row.item)" />
          <el-button v-if="canPublish(row.item)" circle size="small" :icon="Upload" :disabled="publishing"
            aria-label="发布到广场" @click="publish(row.item)" />
          <el-button circle size="small" :icon="RotateCcw" aria-label="复用参数" @click="reuse(row.item)" />
          <el-button circle size="small" :icon="Trash2" aria-label="删除" @click="remove(row.item)" />
        </div>
      </li>
    </ul>

    <audio ref="audioRef" class="ai-works__audio" preload="none" @ended="playingId = 0" />
  </div>
</template>

<script lang="ts" setup>
import { computed, onUnmounted, ref, watch } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Download, Music2, Pause, Play, RotateCcw, Trash2, Upload } from "@lucide/vue";

import { useSongStore } from "@/store/song";

import {
  deleteAiHistory,
  downloadAiAudio,
  publishAiMusic,
  resolveAiAudioUrl,
  type AiHistoryItem,
} from "@/api/aiMusic";
import {
  aiFormatDate,
  aiGenderLabel,
  aiGenreLabel,
  aiTimbreLabel,
  aiTypeLabel,
  aiWorkStatus,
  aiWorkTitle,
} from "@/utils/aiMusic";

const props = defineProps<{ items: AiHistoryItem[] }>();
const emit = defineEmits<{
  (e: "changed"): void;
  (e: "reuse", item: AiHistoryItem): void;
}>();

const playingId = ref(0);
const audioRef = ref<HTMLAudioElement | null>(null);
const publishing = ref(false);
const songStore = useSongStore();

const rows = computed(() =>
  props.items.map((item, index) => ({ item, index, status: aiWorkStatus(item) })),
);

function typeLabel(item: AiHistoryItem) {
  return item.instrumental ? "纯音乐" : aiTypeLabel(item.vocalLanguage);
}

function canPublish(item: AiHistoryItem) {
  return (
    item.status === "succeeded" &&
    !!item.audioUrl &&
    (!item.reviewStatus || item.reviewStatus === "none" || item.reviewStatus === "rejected")
  );
}

async function toggle(item: AiHistoryItem) {
  if (!item.audioUrl) return;
  const audio = audioRef.value;
  if (!audio) return;
  if (playingId.value === item.id) {
    audio.pause();
    playingId.value = 0;
    return;
  }
  // 与全局播放器互斥，避免两路声音叠在一起
  if (songStore.isPlay) songStore.setIsPlay(false);
  audio.src = resolveAiAudioUrl(item.audioUrl);
  playingId.value = item.id;
  try {
    await audio.play();
  } catch (error) {
    playingId.value = 0;
    ElMessage.error("播放失败，请稍后重试");
  }
}

async function download(item: AiHistoryItem) {
  if (!item.audioUrl) return;
  try {
    const blob = await downloadAiAudio(item.audioUrl);
    const objectUrl = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = objectUrl;
    link.download = `yin-ai-${item.taskId.slice(0, 8)}.wav`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    // 部分浏览器在 click 后会延迟读取 blob，立即 revoke 会中断下载
    window.setTimeout(() => URL.revokeObjectURL(objectUrl), 1000);
  } catch (error) {
    ElMessage.error("下载失败，请重试");
  }
}

async function publish(item: AiHistoryItem) {
  if (publishing.value) return;
  publishing.value = true;
  try {
    const response = await publishAiMusic(item.taskId);
    if (!response.success) {
      ElMessage.error(response.message || "提交失败");
      return;
    }
    ElMessage.success("已提交审核，通过后会展示在 AI 广场");
    emit("changed");
  } catch (error) {
    ElMessage.error("提交失败，请重试");
  } finally {
    publishing.value = false;
  }
}

function reuse(item: AiHistoryItem) {
  emit("reuse", item);
}

async function remove(item: AiHistoryItem) {
  try {
    await ElMessageBox.confirm("删除后对应音频文件也会清理，确定删除这首作品？", "删除作品", {
      type: "warning",
      confirmButtonText: "删除",
      cancelButtonText: "取消",
    });
  } catch (error) {
    return;
  }
  if (playingId.value === item.id) {
    audioRef.value?.pause();
    playingId.value = 0;
  }
  try {
    const response = await deleteAiHistory(item.id);
    if (!response.success) {
      ElMessage.error(response.message || "删除失败");
      return;
    }
    ElMessage.success("已删除");
    emit("changed");
  } catch (error) {
    ElMessage.error("删除失败，请重试");
  }
}

onUnmounted(() => {
  audioRef.value?.pause();
});

// 全局播放器开始播放时让出声音
watch(
  () => songStore.isPlay,
  (playing) => {
    if (playing && playingId.value) {
      audioRef.value?.pause();
      playingId.value = 0;
    }
  },
);
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.ai-works__list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.ai-works__item {
  display: flex;
  align-items: center;
  gap: 14px;
  min-height: 72px;
  padding: 12px 16px;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: var(--surface);
  transition: box-shadow 0.2s ease;

  &:hover {
    box-shadow: $box-shadow;
  }
}

.ai-works__index {
  width: 24px;
  flex-shrink: 0;
  text-align: center;
  color: var(--muted);
  font-size: 0.8125rem;
  font-variant-numeric: tabular-nums;
}

.ai-works__cover {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  border-radius: 8px;
  background: var(--surface-tertiary);
  color: var(--muted);
}

.ai-works__info {
  flex: 1;
  min-width: 0;
}

.ai-works__name {
  margin: 0 0 4px;
  font-size: 0.9375rem;
  font-weight: 600;
  line-height: 1.3;
  color: var(--foreground);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ai-works__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 12px;
  color: var(--muted);
  font-size: 0.8125rem;
}

.ai-works__status {
  flex-shrink: 0;
  padding: 4px 10px;
  border-radius: 999px;
  background: var(--surface-secondary);
  color: var(--muted);
  font-size: 0.75rem;
  font-weight: 500;
  line-height: 1.4;
  white-space: nowrap;

  &.is-warning {
    background: #fff4e0;
    color: #b26a00;
  }

  &.is-success {
    background: #e8f6ec;
    color: #1a7f37;
  }

  &.is-danger {
    background: #fdeaea;
    color: #d14343;
  }
}

.ai-works__actions {
  display: flex;
  flex-shrink: 0;
  justify-content: flex-end;
  gap: 6px;

  .el-button + .el-button {
    margin-left: 0;
  }

  :deep(.el-button) {
    color: var(--muted);
  }

  :deep(.el-button:not(.is-disabled):hover) {
    color: var(--accent);
    border-color: var(--accent);
  }
}

.ai-works__audio {
  display: none;
}

@media screen and (max-width: $sm) {
  .ai-works__item {
    flex-wrap: wrap;
    gap: 10px;
    padding: 12px;
  }

  .ai-works__index {
    display: none;
  }

  .ai-works__info {
    flex: 1 1 calc(100% - 62px);
  }

  .ai-works__status {
    margin-left: 58px;
  }

  .ai-works__actions {
    margin-left: auto;
  }
}

@media (prefers-reduced-motion: reduce) {
  .ai-works__item {
    transition: none;
  }
}
</style>
