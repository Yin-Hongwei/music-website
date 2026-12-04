import type { AiHistoryItem, AiVocalGender } from "@/api/aiMusic";

/** 作品列表状态文案（供 AI 工坊与个人主页共用，便于单测覆盖） */
export interface AiWorkStatus {
  text: string;
  tone: "muted" | "warning" | "success" | "danger";
}

export function aiWorkStatus(
  item: Pick<AiHistoryItem, "status" | "reviewStatus">,
): AiWorkStatus | null {
  if (item.status === "failed") return { text: "生成失败", tone: "danger" };
  if (item.status === "cancelled") return { text: "已取消", tone: "muted" };
  if (item.status === "queued" || item.status === "running") {
    return { text: "生成中…", tone: "muted" };
  }
  if (item.reviewStatus === "pending") return { text: "审核中", tone: "warning" };
  if (item.reviewStatus === "approved") return { text: "已发布", tone: "success" };
  if (item.reviewStatus === "rejected") return { text: "已拒绝", tone: "danger" };
  if (item.reviewStatus === "offline") return { text: "已下架", tone: "muted" };
  return null;
}

/** 发送对话时锁定的生成参数，避免流式期间左侧参数变化影响卡片文案 */
export interface AiGenCardParams {
  durationSeconds: number;
  type: AiTypeValue;
  genre: string;
  vocalGender: AiVocalGender;
  vocalTimbre: string;
}

export interface AiParsedGenCard extends AiGenCardParams {
  lyrics: string;
  stylePrompt: string;
}

/** 从 AI 回复中解析歌词与风格提示，生成卡片的可测试纯函数 */
export function parseAiChatCard(
  content: string,
  params: AiGenCardParams,
): AiParsedGenCard | undefined {
  const lyricMatch = content.match(/【歌词】\s*([\s\S]*?)(?=【风格提示】|$)/);
  const styleMatch = content.match(/【风格提示】\s*([\s\S]*)/);
  const lyrics = lyricMatch?.[1].trim() ?? "";
  if (params.type !== "instrumental" && !lyrics) return undefined;
  return {
    lyrics,
    stylePrompt: styleMatch?.[1].trim().split("\n")[0]?.trim() ?? "",
    ...params,
  };
}

export type AiTypeValue = "zh" | "en" | "yue" | "ko" | "ja" | "instrumental";

export const aiTypeOptions: { value: AiTypeValue; label: string }[] = [
  { value: "zh", label: "中文" },
  { value: "en", label: "英文" },
  { value: "yue", label: "粤语" },
  { value: "ko", label: "韩语" },
  { value: "ja", label: "日语" },
  { value: "instrumental", label: "纯音乐" },
];

export const aiGenreOptions = [
  { label: "流行", tag: "pop" },
  { label: "民谣", tag: "folk" },
  { label: "摇滚", tag: "rock" },
  { label: "电子", tag: "electronic" },
  { label: "说唱", tag: "rap" },
  { label: "爵士", tag: "jazz" },
  { label: "中国风", tag: "chinese style" },
];

export interface AiTimbrePreset {
  label: string;
  /** 传给 ACE-Step 的英文 caption 标签；空串表示不指定音色 */
  tag: string;
  /** 给用户的白话解释，避免"清亮 / 空灵"这类词只有形容词没有信息量 */
  desc: string;
}

export const aiTimbrePresets: Record<AiVocalGender, AiTimbrePreset[]> = {
  female: [
    { label: "清亮", tag: "clear", desc: "通透明亮，咬字干净" },
    { label: "温柔", tag: "breathy", desc: "气声轻柔，像贴近耳语" },
    { label: "空灵", tag: "falsetto", desc: "假声轻盈，尾音飘渺" },
  ],
  male: [
    { label: "低沉", tag: "deep", desc: "厚实沉稳，低频更足" },
    { label: "磁性", tag: "raspy", desc: "略带沙哑，颗粒感明显" },
    { label: "少年感", tag: "young", desc: "清透年轻，语气更轻快" },
  ],
};

/** "自动"不写入 caption，让模型按曲风自由决定音色 */
export const aiTimbreAuto: AiTimbrePreset = {
  label: "自动",
  tag: "",
  desc: "不指定音色，由 AI 按曲风自由发挥",
};

export function aiTimbreOptions(gender: AiVocalGender): AiTimbrePreset[] {
  return [aiTimbreAuto, ...aiTimbrePresets[gender]];
}

export function aiTypeLabel(value?: string) {
  return aiTypeOptions.find((option) => option.value === value)?.label ?? "";
}

export function aiGenreLabel(tag?: string) {
  return tag ? aiGenreOptions.find((option) => option.tag === tag)?.label ?? "" : "";
}

export function aiGenderLabel(gender?: string) {
  if (gender === "female") return "女声";
  if (gender === "male") return "男声";
  return "";
}

export function aiTimbreLabel(tag?: string) {
  if (!tag) return "";
  const all = [...aiTimbrePresets.female, ...aiTimbrePresets.male];
  return all.find((preset) => preset.tag === tag)?.label ?? tag;
}

/** 作品标题：首行非段落标记歌词，回退到风格提示 */
export function aiWorkTitle(item: Pick<AiHistoryItem, "lyrics" | "prompt">) {
  const line = (item.lyrics || "")
    .split("\n")
    .map((text) => text.trim())
    .find((text) => text && !text.startsWith("["));
  return line || item.prompt || "未命名作品";
}

export function aiFormatDate(value?: string) {
  if (!value) return "";
  // 后端 Jackson 输出 "yyyy-MM-dd HH:mm:ss"，Safari 需要 ISO 的 "T" 分隔
  const date = new Date(value.includes("T") ? value : value.replace(" ", "T"));
  if (Number.isNaN(date.getTime())) return "";
  const pad = (n: number) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(
    date.getHours(),
  )}:${pad(date.getMinutes())}`;
}
