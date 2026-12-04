jest.mock("@/utils/message", () => ({
  message: { error: jest.fn() },
  notifyResult: jest.fn(),
}));

import {
  formatBirthForBackend,
  getBirth,
  parseLyric,
  toDateTimestamp,
} from "@/utils";

describe("getBirth", () => {
  const date = new Date(2020, 4, 3, 9, 5, 7);

  it("输出 yyyy-MM-dd", () => {
    expect(getBirth(date)).toBe("2020-05-03");
  });

  it("空值与非法日期返回空串", () => {
    expect(getBirth(null)).toBe("");
    expect(getBirth("")).toBe("");
    expect(getBirth("not-a-date")).toBe("");
  });
});

describe("formatBirthForBackend", () => {
  it("补全时间部分以对齐后端格式", () => {
    expect(formatBirthForBackend(new Date(2020, 4, 3))).toBe("2020-05-03 00:00:00");
  });

  it("非法值返回空串", () => {
    expect(formatBirthForBackend(null)).toBe("");
    expect(formatBirthForBackend("bad")).toBe("");
  });
});

describe("toDateTimestamp", () => {
  it("数字原样返回", () => {
    expect(toDateTimestamp(123456)).toBe(123456);
  });

  it("日期与字符串转为时间戳", () => {
    const date = new Date(2020, 4, 3);

    expect(toDateTimestamp(date)).toBe(date.getTime());
    expect(toDateTimestamp("2020-05-03T12:00:00")).toBeGreaterThan(0);
  });

  it("空值与非法值返回 null", () => {
    expect(toDateTimestamp(null)).toBeNull();
    expect(toDateTimestamp("")).toBeNull();
    expect(toDateTimestamp("bad")).toBeNull();
  });
});

describe("parseLyric", () => {
  it("无时间戳时整段返回", () => {
    expect(parseLyric("这是一段纯文本歌词")).toEqual(["这是一段纯文本歌词"]);
  });

  it("按 LRC 时间戳逐行提取歌词", () => {
    expect(parseLyric("[00:01.000]第一行\n[00:02.000]第二行")).toEqual([
      "第一行",
      "第二行",
    ]);
  });

  it("无时间戳的行会被忽略", () => {
    expect(parseLyric("[00:01.000]第一行\n纯文本第二行")).toEqual(["第一行"]);
  });
});
