import { api, getBaseURL, getBlob } from "@/utils/request";
import { jsonRequestConfig } from "./types";

export interface AiChatMessage {
  /** system 由服务端生成，客户端不允许注入 */
  role: "user" | "assistant";
  content: string;
}

export type AiVocalGender = "female" | "male";
export type AiVocalLanguage = "zh" | "en" | "yue" | "ko" | "ja";

export interface AiGeneratePayload {
  prompt: string;
  lyrics: string;
  durationSeconds: number;
  vocalLanguage?: AiVocalLanguage;
  instrumental?: boolean;
  /** 曲风标签，如 folk / rock */
  genre?: string;
  vocalGender?: AiVocalGender;
  /** 英文音色标签，如 breathy / raspy */
  vocalTimbre?: string;
}

export type AiTaskState = "queued" | "running" | "succeeded" | "failed" | "cancelled";
export type AiReviewStatus = "none" | "pending" | "approved" | "rejected" | "offline";

export interface AiTaskStatus {
  taskId: string;
  status: AiTaskState;
  progress: number;
  stage?: string;
  audioUrl?: string;
  error?: string;
}

/**
 * 流式对话。axios 实例有 5s 超时且会拦截 JSON 响应，
 * 这里直接用 fetch 读取纯文本分片。
 * vocalLanguage/genre 会注入 system prompt，让歌词按所选类型和曲风创作。
 */
export async function streamAiChat(
  messages: AiChatMessage[],
  options: { vocalLanguage?: AiVocalLanguage | "instrumental"; genre?: string },
  onChunk: (text: string) => void,
  signal?: AbortSignal,
): Promise<void> {
  const response = await fetch(`${getBaseURL()}/ai/music/chat`, {
    method: "POST",
    headers: { "Content-Type": "application/json;charset=UTF-8" },
    credentials: "include",
    body: JSON.stringify({
      messages,
      vocalLanguage: options.vocalLanguage,
      genre: options.genre || undefined,
    }),
    signal,
  });
  if (!response.ok || !response.body) {
    const detail = await response.text().catch(() => "");
    throw new Error(detail || `对话服务异常（HTTP ${response.status}）`);
  }
  const reader = response.body.getReader();
  const decoder = new TextDecoder("utf-8");
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    const text = decoder.decode(value, { stream: true });
    if (text) onChunk(text);
  }
}

export function createAiTask(payload: AiGeneratePayload) {
  return api<{ taskId: string }>({
    method: "post",
    url: "/ai/music/tasks",
    data: payload,
    config: jsonRequestConfig,
  });
}

/** 任务在服务端已不存在 / 已过期：调用方应停止轮询，而不是像网络错误那样继续重试 */
export class AiTaskExpiredError extends Error {
  constructor(message: string) {
    super(message);
    this.name = "AiTaskExpiredError";
  }
}

/** 轮询任务状态：401 只让本次请求失败，由调用方决定是否停止轮询，不清登录态 */
export async function fetchAiTask(taskId: string): Promise<AiTaskStatus | null> {
  const response = await api<AiTaskStatus>({
    url: `/ai/music/tasks/${taskId}`,
    config: { skipAuthReset: true },
  });
  if (!response.success) {
    throw new AiTaskExpiredError(response.message || "任务不存在或已过期");
  }
  return response.data ?? null;
}

/** 停止生成：ACE-Step 不会真正中断，只是放弃这次结果 */
export function cancelAiTask(taskId: string) {
  return api<boolean>({
    method: "post",
    url: `/ai/music/tasks/${taskId}/cancel`,
    config: jsonRequestConfig,
  });
}

export interface AiHistoryItem {
  id: number;
  taskId: string;
  prompt?: string;
  lyrics?: string;
  durationSeconds?: number;
  vocalLanguage?: AiVocalLanguage;
  instrumental?: boolean;
  genre?: string;
  vocalGender?: AiVocalGender;
  vocalTimbre?: string;
  status: AiTaskState;
  error?: string;
  audioUrl?: string;
  reviewStatus?: AiReviewStatus;
  createTime?: string;
}

/** 不吞掉 HTTP 错误：调用方需要区分「加载失败」和「确实没有记录」 */
export async function fetchAiHistory(): Promise<AiHistoryItem[]> {
  const response = await api<AiHistoryItem[]>({ url: "/ai/music/history" });
  return response.success ? response.data ?? [] : [];
}

export interface AiConversationSummary {
  id: number;
  title?: string;
  updateTime?: string;
}

export interface AiConversationDetail {
  title?: string;
  payload: string;
}

/** 当前用户的会话列表（按更新时间倒序，最多 100 条） */
export async function fetchAiConversations(): Promise<AiConversationSummary[]> {
  // 不吞掉 HTTP 错误：接口不存在/服务未更新时，调用方要能区分"加载失败"和"确实没有记录"。
  const response = await api<AiConversationSummary[]>({ url: "/ai/music/conversations" });
  return response.success ? response.data ?? [] : [];
}

/** 新建会话，返回会话 id */
export function createAiConversation(payload: string) {
  return api<{ id: number }>({
    method: "post",
    url: "/ai/music/conversations",
    data: { payload },
    config: jsonRequestConfig,
  });
}

export async function fetchAiConversation(id: number): Promise<AiConversationDetail | null> {
  const response = await api<AiConversationDetail>({ url: `/ai/music/conversations/${id}` });
  return response.success ? response.data ?? null : null;
}

/** 保存会话 payload，或只传 title 进行重命名 */
export function saveAiConversation(id: number, data: { payload?: string; title?: string }) {
  return api<boolean>({
    method: "put",
    url: `/ai/music/conversations/${id}`,
    data,
    config: jsonRequestConfig,
  });
}

export function deleteAiConversation(id: number) {
  return api<boolean>({ method: "delete", url: `/ai/music/conversations/${id}` });
}

/** 提交作品到 AI 广场审核（需登录且为本人生成成功的作品） */
export function publishAiMusic(taskId: string) {
  return api<boolean>({
    method: "post",
    url: `/ai/music/tasks/${taskId}/publish`,
    config: jsonRequestConfig,
  });
}

/** 广场作品（审核通过，公开可见） */
export interface AiSquareItem {
  id: number;
  prompt?: string;
  lyrics?: string;
  durationSeconds?: number;
  vocalLanguage?: AiVocalLanguage;
  instrumental?: boolean;
  genre?: string;
  vocalGender?: AiVocalGender;
  vocalTimbre?: string;
  audioUrl?: string;
  authorName?: string;
  reviewTime?: string;
}

export async function fetchAiSquare(): Promise<AiSquareItem[]> {
  try {
    const response = await api<AiSquareItem[]>({ url: "/ai/music/square" });
    return response.success ? response.data ?? [] : [];
  } catch {
    return [];
  }
}

export function deleteAiHistory(id: number) {
  return api<boolean>({ method: "delete", url: `/ai/music/history/${id}` });
}

/** 生成音频的完整地址（相对路径 -> 后端绝对地址） */
export function resolveAiAudioUrl(audioUrl?: string) {
  return audioUrl ? `${getBaseURL()}${audioUrl}` : "";
}

export function downloadAiAudio(audioUrl: string) {
  return getBlob(audioUrl);
}
