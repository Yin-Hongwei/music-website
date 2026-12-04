jest.mock("@/utils/message", () => ({
  message: { error: jest.fn() },
}));

import { message } from "@/utils/message";
import {
  beforeImgUpload,
  beforeSongUpload,
  parseCreatedId,
  parseUploadUrl,
} from "@/utils/upload";

const file = (name: string, type: string, size: number) =>
  ({ name, type, size }) as File;

describe("beforeImgUpload", () => {
  beforeEach(() => {
    (message.error as jest.Mock).mockClear();
  });

  it("合法图片通过", () => {
    expect(beforeImgUpload(file("a.png", "image/png", 1024))).toBe(true);
    expect(message.error).not.toHaveBeenCalled();
  });

  it("非图片类型被拒绝并提示", () => {
    expect(beforeImgUpload(file("a.pdf", "application/pdf", 1024))).toBe(false);
    expect(message.error).toHaveBeenCalled();
  });

  it("超过 2MB 被拒绝", () => {
    expect(beforeImgUpload(file("a.png", "image/png", 3 * 1024 * 1024))).toBe(false);
    expect(message.error).toHaveBeenCalled();
  });
});

describe("beforeSongUpload", () => {
  beforeEach(() => {
    (message.error as jest.Mock).mockClear();
  });

  it("mp3 且不超过 10MB 通过", () => {
    expect(beforeSongUpload(file("a.MP3", "audio/mpeg", 1024))).toBe(true);
    expect(message.error).not.toHaveBeenCalled();
  });

  it("非 mp3 被拒绝", () => {
    expect(beforeSongUpload(file("a.wav", "audio/wav", 1024))).toBe(false);
    expect(message.error).toHaveBeenCalled();
  });

  it("超过 10MB 被拒绝", () => {
    expect(beforeSongUpload(file("a.mp3", "audio/mpeg", 11 * 1024 * 1024))).toBe(false);
  });
});

describe("parseUploadUrl", () => {
  it("字符串原样返回", () => {
    expect(parseUploadUrl("/img/a.png")).toBe("/img/a.png");
  });

  it("对象取 url 字段", () => {
    expect(parseUploadUrl({ url: "/img/a.png" })).toBe("/img/a.png");
    expect(parseUploadUrl({ url: 1 })).toBe("");
    expect(parseUploadUrl({})).toBe("");
  });

  it("非法载荷返回空串", () => {
    expect(parseUploadUrl(null)).toBe("");
    expect(parseUploadUrl(123)).toBe("");
  });
});

describe("parseCreatedId", () => {
  it("解析正数 id", () => {
    expect(parseCreatedId({ id: "12" })).toBe(12);
    expect(parseCreatedId({ id: 7 })).toBe(7);
  });

  it("非法 id 返回 null", () => {
    expect(parseCreatedId({ id: 0 })).toBeNull();
    expect(parseCreatedId({ id: "abc" })).toBeNull();
    expect(parseCreatedId({})).toBeNull();
    expect(parseCreatedId(null)).toBeNull();
  });
});
