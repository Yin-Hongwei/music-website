import { api } from "@/utils/request";

export type AiReviewStatus = "pending" | "approved" | "rejected" | "offline";

export interface AiReviewItem {
  id: number;
  taskId?: string;
  prompt?: string;
  lyrics?: string;
  durationSeconds?: number;
  vocalLanguage?: string;
  instrumental?: boolean;
  genre?: string;
  vocalGender?: string;
  vocalTimbre?: string;
  audioUrl?: string;
  status?: string;
  reviewStatus?: AiReviewStatus;
  reviewNote?: string;
  reviewTime?: string;
  authorName?: string;
  createTime?: string;
}

export function getAiMusicReviews(status?: string) {
  const config =
    status && status !== "all" ? { params: { status } } : undefined;
  return api<AiReviewItem[]>({ url: "admin/ai-music/reviews", config });
}

export function reviewAiMusic(id: number, approved: boolean, note?: string) {
  return api<boolean>({
    method: "post",
    url: `admin/ai-music/${id}/review`,
    data: { approved, note },
  });
}

export function offlineAiMusic(id: number) {
  return api<boolean>({
    method: "post",
    url: `admin/ai-music/${id}/offline`,
  });
}
