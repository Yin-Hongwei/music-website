<template>
  <div class="page-root">
    <div class="page-panel">
      <div class="page-toolbar">
        <div class="page-toolbar__left">
          <n-select
            v-model:value="statusFilter"
            style="width: 130px"
            :options="statusOptions"
            @update:value="load"
          />
          <span class="review-count">共 {{ rows.length }} 条</span>
        </div>
        <n-button :loading="loading" @click="load">刷新</n-button>
      </div>

      <div class="table-wrap">
        <n-data-table
          :columns="columns"
          :data="rows"
          :row-key="(row: AiReviewItem) => row.id"
          :loading="loading"
          scroll-x="1200"
          flex-height
          style="height: 100%"
        />
      </div>
    </div>

    <n-modal
      v-model:show="rejectVisible"
      preset="card"
      title="驳回作品"
      style="width: 440px"
    >
      <n-input
        v-model:value="rejectNote"
        type="textarea"
        :rows="3"
        maxlength="200"
        show-count
        placeholder="填写驳回原因（仅记录在后台，作者只会看到「已拒绝」）"
      />
      <template #footer>
        <n-space justify="end">
          <n-button @click="rejectVisible = false">取 消</n-button>
          <n-button type="error" :loading="saving" @click="confirmReject">
            确认驳回
          </n-button>
        </n-space>
      </template>
    </n-modal>

    <n-modal
      v-model:show="offlineVisible"
      preset="card"
      title="下架作品"
      style="width: 400px"
    >
      <div class="offline-tip">
        下架后该作品将从音乐广场移除，确定下架？
      </div>
      <template #footer>
        <n-space justify="end">
          <n-button @click="offlineVisible = false">取 消</n-button>
          <n-button type="warning" :loading="saving" @click="confirmOffline">
            确认下架
          </n-button>
        </n-space>
      </template>
    </n-modal>

    <n-modal
      v-model:show="lyricsVisible"
      preset="card"
      title="歌词"
      style="width: 560px"
    >
      <div class="lyrics-title">{{ lyricsTitle }}</div>
      <pre class="lyrics-body">{{ lyricsText }}</pre>
    </n-modal>

    <audio ref="audioRef" preload="none" @ended="playingId = 0" />
  </div>
</template>

<script setup lang="ts">
import { h, onBeforeUnmount, ref } from "vue";
import type { DataTableColumns } from "naive-ui";
import { NButton, NTag } from "naive-ui";
import {
  getAiMusicReviews,
  getBaseURL,
  offlineAiMusic,
  reviewAiMusic,
  type AiReviewItem,
} from "@/api";
import { message, notifyResult } from "@/utils";

const languageLabels: Record<string, string> = {
  zh: "中文",
  en: "英文",
  yue: "粤语",
  ko: "韩语",
  ja: "日语",
};

const genreLabels: Record<string, string> = {
  pop: "流行",
  folk: "民谣",
  rock: "摇滚",
  electronic: "电子",
  rap: "说唱",
  jazz: "爵士",
  "chinese style": "中国风",
};

const reviewLabels: Record<string, string> = {
  pending: "待审核",
  approved: "已通过",
  rejected: "已驳回",
  offline: "已下架",
};

const reviewTagTypes: Record<
  string,
  "warning" | "success" | "error" | "default"
> = {
  pending: "warning",
  approved: "success",
  rejected: "error",
  offline: "default",
};

const statusOptions = [
  { label: "全部", value: "all" },
  { label: "待审核", value: "pending" },
  { label: "已通过", value: "approved" },
  { label: "已驳回", value: "rejected" },
  { label: "已下架", value: "offline" },
];

const rows = ref<AiReviewItem[]>([]);
const loading = ref(false);
const saving = ref(false);
const statusFilter = ref("all");
const playingId = ref(0);
const audioRef = ref<HTMLAudioElement | null>(null);
const rejectVisible = ref(false);
const rejectNote = ref("");
const rejectingId = ref(0);
const offlineVisible = ref(false);
const offlineId = ref(0);
const lyricsVisible = ref(false);
const lyricsText = ref("");
const lyricsTitle = ref("");

function title(row: AiReviewItem) {
  const line = (row.lyrics || "")
    .split("\n")
    .map((text) => text.trim())
    .find((text) => text && !text.startsWith("["));
  return line || row.prompt || "未命名作品";
}

function typeText(row: AiReviewItem) {
  const type = row.instrumental
    ? "纯音乐"
    : languageLabels[row.vocalLanguage || ""] || "";
  const genre = genreLabels[row.genre || ""] || "";
  return [type, genre].filter(Boolean).join(" / ") || "--";
}

function formatDate(value?: string) {
  if (!value) return "--";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "--";
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(
    date.getDate(),
  )} ${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

async function load() {
  loading.value = true;
  try {
    const result = await getAiMusicReviews(statusFilter.value);
    if (!result.success) {
      rows.value = [];
      message.error(result.message || "加载审核列表失败");
      return;
    }
    rows.value = Array.isArray(result.data) ? result.data : [];
  } catch {
    message.error("加载审核列表失败");
  } finally {
    loading.value = false;
  }
}

function togglePlay(row: AiReviewItem) {
  const audio = audioRef.value;
  if (!audio || !row.audioUrl) return;
  if (playingId.value === row.id) {
    audio.pause();
    playingId.value = 0;
    return;
  }
  audio.src = `${getBaseURL()}${row.audioUrl}`;
  playingId.value = row.id;
  audio.play().catch(() => {
    playingId.value = 0;
    message.error("播放失败");
  });
}

async function approve(row: AiReviewItem) {
  saving.value = true;
  try {
    const result = await reviewAiMusic(row.id, true);
    notifyResult(result);
    if (result.success) await load();
  } finally {
    saving.value = false;
  }
}

function openReject(row: AiReviewItem) {
  rejectingId.value = row.id;
  rejectNote.value = "";
  rejectVisible.value = true;
}

async function confirmReject() {
  saving.value = true;
  try {
    const result = await reviewAiMusic(
      rejectingId.value,
      false,
      rejectNote.value.trim() || undefined,
    );
    notifyResult(result);
    if (result.success) {
      rejectVisible.value = false;
      await load();
    }
  } finally {
    saving.value = false;
  }
}

function openOffline(row: AiReviewItem) {
  offlineId.value = row.id;
  offlineVisible.value = true;
}

function openLyrics(row: AiReviewItem) {
  lyricsText.value = (row.lyrics || "").trim();
  lyricsTitle.value = title(row);
  lyricsVisible.value = true;
}

async function confirmOffline() {
  saving.value = true;
  try {
    const result = await offlineAiMusic(offlineId.value);
    notifyResult(result);
    if (result.success) {
      offlineVisible.value = false;
      await load();
    }
  } finally {
    saving.value = false;
  }
}

const columns: DataTableColumns<AiReviewItem> = [
  {
    title: "作品",
    key: "title",
    minWidth: 220,
    render: (row) =>
      h("div", { class: "review-title" }, [
        h("div", { class: "review-title__name", title: title(row) }, title(row)),
        h(
          "div",
          { class: "review-title__author" },
          `由 ${row.authorName || "未知用户"} 创作`,
        ),
      ]),
  },
  {
    title: "类型",
    key: "type",
    width: 150,
    render: (row) => typeText(row),
  },
  {
    title: "歌词",
    key: "lyrics",
    width: 110,
    render: (row) => {
      if (!row.lyrics?.trim()) return row.instrumental ? "纯音乐" : "--";
      return h(
        NButton,
        {
          text: true,
          size: "small",
          type: "primary",
          onClick: () => openLyrics(row),
        },
        { default: () => "查看歌词" },
      );
    },
  },
  {
    title: "时长",
    key: "duration",
    width: 80,
    render: (row) =>
      row.durationSeconds ? `${row.durationSeconds} 秒` : "--",
  },
  {
    title: "状态",
    key: "reviewStatus",
    width: 100,
    render: (row) =>
      h(
        NTag,
        {
          size: "small",
          bordered: false,
          type: reviewTagTypes[row.reviewStatus || ""] || "default",
        },
        { default: () => reviewLabels[row.reviewStatus || ""] || "未知" },
      ),
  },
  {
    title: "提交时间",
    key: "createTime",
    width: 160,
    render: (row) => formatDate(row.createTime),
  },
  {
    title: "驳回原因",
    key: "reviewNote",
    width: 160,
    ellipsis: { tooltip: true },
    render: (row) => row.reviewNote || "--",
  },
  {
    title: "操作",
    key: "actions",
    width: 220,
    fixed: "right",
    render: (row) =>
      h("div", { class: "ops-cell" }, [
        h(
          NButton,
          {
            secondary: true,
            size: "small",
            disabled: !row.audioUrl,
            onClick: () => togglePlay(row),
          },
          { default: () => (playingId.value === row.id ? "暂停" : "试听") },
        ),
        ...(row.reviewStatus === "pending"
          ? [
              h(
                NButton,
                {
                  secondary: true,
                  size: "small",
                  type: "primary",
                  onClick: () => approve(row),
                },
                { default: () => "通过" },
              ),
              h(
                NButton,
                {
                  secondary: true,
                  size: "small",
                  type: "error",
                  onClick: () => openReject(row),
                },
                { default: () => "驳回" },
              ),
            ]
          : row.reviewStatus === "approved"
            ? [
                h(
                  NButton,
                  {
                    secondary: true,
                    size: "small",
                    type: "warning",
                    onClick: () => openOffline(row),
                  },
                  { default: () => "下架" },
                ),
              ]
            : [h("span", { class: "review-done" }, "已处理")]),
      ]),
  },
];

onBeforeUnmount(() => {
  audioRef.value?.pause();
});

void load();
</script>

<style scoped>
.review-count {
  color: #909399;
  font-size: 13px;
}

:deep(.review-title__name) {
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.review-title__author) {
  margin-top: 2px;
  color: #909399;
  font-size: 12px;
}

.review-done {
  color: #b1b3b8;
  font-size: 12px;
}

.offline-tip {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

.lyrics-title {
  margin-bottom: 10px;
  color: #909399;
  font-size: 13px;
}

.lyrics-body {
  max-height: 52vh;
  margin: 0;
  padding: 12px 16px;
  overflow: auto;
  border-radius: 8px;
  background: #f7f8fa;
  color: #303133;
  font-family: inherit;
  font-size: 14px;
  line-height: 1.9;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
