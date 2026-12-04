<template>
  <div class="page-shell ai-square">
    <header class="ai-square__hero">
      <h1 class="ai-square__slogan">每个人的灵感，都值得被听见</h1>
      <el-button round :icon="Sparkles" @click="goWorkshop">去 AI 工坊创作</el-button>
    </header>

    <div v-if="loading" class="ai-square__list">
      <div v-for="n in 6" :key="n" class="ai-square__row is-skeleton">
        <el-skeleton :rows="1" animated />
      </div>
    </div>

    <template v-else>
      <div v-if="items.length" class="ai-square__filters" role="tablist" aria-label="按类型筛选">
        <button
          v-for="tab in typeTabs"
          :key="tab.tag"
          type="button"
          role="tab"
          class="ai-square__chip"
          :class="{ 'is-active': activeType === tab.tag }"
          :aria-selected="activeType === tab.tag"
          @click="activeType = tab.tag"
        >
          {{ tab.label }}
        </button>
      </div>

      <el-empty
        v-if="!items.length"
        description="还没有公开的 AI 作品，去创作第一首吧"
      >
        <el-button type="primary" round :icon="Sparkles" @click="goWorkshop">去 AI 工坊</el-button>
      </el-empty>

      <el-empty v-else-if="!visibleItems.length" :description="`${activeTypeLabel}暂无作品`" />

      <ul v-else class="ai-square__list">
        <li
          v-for="item in visibleItems"
          :key="item.id"
          class="ai-square__row"
          :class="{ 'is-playing': currentTrackId === trackId(item) }"
        >
          <el-button
            class="ai-square__play"
            circle
            :icon="isItemPlaying(item) ? Pause : Play"
            :disabled="!item.audioUrl"
            :aria-label="isItemPlaying(item) ? '暂停' : '播放'"
            @click="toggle(item)"
          />
          <div class="ai-square__info">
            <p class="ai-square__title">{{ title(item) }}</p>
            <div class="ai-square__meta">
              <span>由 {{ item.authorName || "匿名用户" }} 创作</span>
              <span v-if="typeLabel(item)">{{ typeLabel(item) }}</span>
              <span v-if="genreLabel(item.genre)">{{ genreLabel(item.genre) }}</span>
              <span v-if="item.durationSeconds">{{ item.durationSeconds }} 秒</span>
              <span v-if="item.reviewTime">{{ formatDate(item.reviewTime) }}</span>
            </div>
          </div>
        </li>
      </ul>
    </template>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { Pause, Play, Sparkles } from "@lucide/vue";

import { fetchAiSquare, type AiSquareItem } from "@/api/aiMusic";
import { useAppActions } from "@/composables/useAppActions";
import { useSongStore } from "@/store/song";

const AI_COVER = "/img/songPic/tubiao.jpg";

const typeOptions = [
  { label: "中文", tag: "zh" },
  { label: "英文", tag: "en" },
  { label: "粤语", tag: "yue" },
  { label: "韩语", tag: "ko" },
  { label: "日语", tag: "ja" },
  { label: "纯音乐", tag: "instrumental" },
];

const genreOptions = [
  { label: "流行", tag: "pop" },
  { label: "民谣", tag: "folk" },
  { label: "摇滚", tag: "rock" },
  { label: "电子", tag: "electronic" },
  { label: "说唱", tag: "rap" },
  { label: "爵士", tag: "jazz" },
  { label: "中国风", tag: "chinese style" },
];

const languageLabels: Record<string, string> = {
  zh: "中文",
  en: "英文",
  yue: "粤语",
  ko: "韩语",
  ja: "日语",
};

const router = useRouter();
const songStore = useSongStore();
const { playMusic } = useAppActions();
const items = ref<AiSquareItem[]>([]);
const loading = ref(true);
const activeType = ref("");

const typeTabs = [{ label: "全部", tag: "" }, ...typeOptions];

const activeTypeLabel = computed(
  () => typeTabs.find((tab) => tab.tag === activeType.value)?.label ?? "该类型",
);

const visibleItems = computed(() =>
  items.value.filter(
    (item) => !activeType.value || typeTag(item) === activeType.value,
  ),
);

const currentTrackId = computed(() => songStore.songId);

onMounted(async () => {
  items.value = await fetchAiSquare();
  loading.value = false;
});

function goWorkshop() {
  router.push("/ai-music");
}

function title(item: AiSquareItem) {
  const line = (item.lyrics || "")
    .split("\n")
    .map((text) => text.trim())
    .find((text) => text && !text.startsWith("["));
  return line || item.prompt || "未命名作品";
}

function typeLabel(item: AiSquareItem) {
  return item.instrumental ? "纯音乐" : languageLabels[item.vocalLanguage || ""] || "";
}

function typeTag(item: AiSquareItem) {
  return item.instrumental ? "instrumental" : item.vocalLanguage || "";
}

function genreLabel(tag?: string) {
  return tag ? genreOptions.find((option) => option.tag === tag)?.label ?? "" : "";
}

function formatDate(value?: string) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function trackId(item: AiSquareItem) {
  return `ai-${item.id}`;
}

function isItemPlaying(item: AiSquareItem) {
  return currentTrackId.value === trackId(item) && songStore.isPlay;
}

function buildTrack(item: AiSquareItem) {
  return {
    id: trackId(item),
    url: item.audioUrl,
    pic: AI_COVER,
    lyric: item.lyrics || "",
    name: title(item),
    songName: title(item),
    singerName: item.authorName || "匿名用户",
    duration: item.durationSeconds,
    source: "ai" as const,
  };
}

function toggle(item: AiSquareItem) {
  if (!item.audioUrl) return;
  if (currentTrackId.value === trackId(item)) {
    songStore.setIsPlay(!songStore.isPlay);
    return;
  }
  const list = visibleItems.value.map(buildTrack);
  const index = list.findIndex((track) => track.id === trackId(item));
  if (index === -1) return;
  playMusic({ ...list[index], index, currentSongList: list });
}
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.ai-square__hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
}

.ai-square__slogan {
  margin: 0;
  font-family: $font-display;
  font-size: clamp(1.05rem, 1.4vw, 1.2rem);
  font-weight: 600;
  letter-spacing: 0;
  line-height: 1.25;
  color: var(--foreground);
}

.ai-square__filters {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.ai-square__chip {
  height: 32px;
  padding: 0 16px;
  border: 0;
  border-radius: 999px;
  background: var(--surface);
  color: var(--muted);
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease;

  &:hover {
    background: var(--surface-secondary);
  }

  &.is-active {
    background: var(--foreground);
    color: #fff;
  }

  &:focus-visible {
    outline: 2px solid var(--accent);
    outline-offset: 2px;
  }
}

.ai-square__list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.ai-square__row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 16px;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: var(--surface);
  transition: box-shadow 0.2s ease, background 0.2s ease;

  &:hover {
    box-shadow: $box-shadow;
  }

  &.is-playing {
    background: var(--surface-secondary);
  }

  &.is-skeleton {
    display: block;
    padding: 18px 16px;
  }
}

.ai-square__play {
  flex: 0 0 auto;
  width: 42px;
  height: 42px;
  border: none;
  background: var(--accent);
  color: #fff;

  &:hover,
  &:focus {
    background: var(--accent-hover);
    color: #fff;
  }

  &:disabled {
    background: var(--surface-tertiary);
    color: var(--muted);
  }
}

.ai-square__info {
  min-width: 0;
}

.ai-square__title {
  margin: 0 0 4px;
  font-size: 0.95rem;
  font-weight: 600;
  color: var(--foreground);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ai-square__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 14px;
  color: var(--muted);
  font-size: 0.78rem;
}

@media screen and (max-width: 768px) {
  .ai-square__hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .ai-square__row {
    padding: 10px 12px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .ai-square__row,
  .ai-square__chip {
    transition: none;
  }
}
</style>
