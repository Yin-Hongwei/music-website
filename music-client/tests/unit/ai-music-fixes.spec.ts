const mockApi = jest.fn();

jest.mock("@/utils/request", () => ({
  api: (...args: unknown[]) => mockApi(...args),
  getBaseURL: () => "http://api.test/",
  getBlob: jest.fn(),
}));

import {
  AiTaskExpiredError,
  fetchAiHistory,
  fetchAiTask,
  type AiHistoryItem,
} from "@/api/aiMusic";
import { aiWorkStatus, parseAiChatCard } from "@/utils/aiMusic";

describe("fetchAiHistory", () => {
  beforeEach(() => mockApi.mockReset());

  it("HTTP 失败时把错误抛给调用方，而不是当作空历史", async () => {
    mockApi.mockRejectedValueOnce({ status: 401 });
    await expect(fetchAiHistory()).rejects.toMatchObject({ status: 401 });
  });

  it("成功时返回历史数据", async () => {
    const rows: AiHistoryItem[] = [
      { id: 1, taskId: "t1", status: "running" },
    ];
    mockApi.mockResolvedValueOnce({ success: true, data: rows });
    await expect(fetchAiHistory()).resolves.toEqual(rows);
  });
});

describe("fetchAiTask", () => {
  beforeEach(() => mockApi.mockReset());

  it("轮询请求带 skipAuthReset，且不吞掉 401", async () => {
    mockApi.mockRejectedValueOnce({ status: 401 });
    await expect(fetchAiTask("t1")).rejects.toMatchObject({ status: 401 });
    expect(mockApi).toHaveBeenCalledWith({
      url: "/ai/music/tasks/t1",
      config: { skipAuthReset: true },
    });
  });

  it("任务不存在或过期时抛出 AiTaskExpiredError", async () => {
    mockApi.mockResolvedValueOnce({ success: false, message: "任务不存在或已过期" });
    await expect(fetchAiTask("t1")).rejects.toBeInstanceOf(AiTaskExpiredError);
  });
});

describe("aiWorkStatus", () => {
  it("下架作品显示已下架，而不是无状态", () => {
    expect(aiWorkStatus({ status: "succeeded", reviewStatus: "offline" })).toEqual({
      text: "已下架",
      tone: "muted",
    });
  });

  it("生成中优先于审核状态显示", () => {
    expect(aiWorkStatus({ status: "running", reviewStatus: "approved" })).toEqual({
      text: "生成中…",
      tone: "muted",
    });
  });
});

describe("parseAiChatCard", () => {
  const params = {
    durationSeconds: 90,
    type: "zh" as const,
    genre: "folk",
    vocalGender: "female" as const,
    vocalTimbre: "clear",
  };

  it("解析歌词与风格提示，并使用发送时锁定的参数", () => {
    const card = parseAiChatCard(
      "【歌词】\n[verse]\n夏天的风\n【风格提示】\nwarm acoustic folk",
      params,
    );
    expect(card).toMatchObject({
      ...params,
      lyrics: "[verse]\n夏天的风",
      stylePrompt: "warm acoustic folk",
    });
  });

  it("写歌词但没有歌词正文时不生成卡片", () => {
    expect(parseAiChatCard("只是闲聊", params)).toBeUndefined();
  });

  it("纯音乐允许空歌词，只保留风格提示", () => {
    const card = parseAiChatCard("【风格提示】\nlo-fi beat", {
      ...params,
      type: "instrumental",
    });
    expect(card).toMatchObject({
      lyrics: "",
      stylePrompt: "lo-fi beat",
      type: "instrumental",
      durationSeconds: 90,
    });
  });
});
