jest.mock("@/utils/request", () => ({
  getBaseURL: () => "http://api.test/",
}));

import {
  attachImageUrl,
  formatDate,
  formatSeconds,
  getBirth,
  getSingerKindLabel,
  getSingerSexLabel,
  getUserSex,
  parseLyric,
  resolveSingerName,
  resolveSongTitle,
} from "@/utils";

describe("attachImageUrl", () => {
  it("拼接基础地址", () => {
    expect(attachImageUrl("/img/a.png")).toBe("http://api.test//img/a.png");
  });

  it("空值返回默认封面", () => {
    expect(attachImageUrl("")).toContain("https://cube.elemecdn.com/");
    expect(attachImageUrl(null)).toContain("https://cube.elemecdn.com/");
  });
});

describe("resolveSongTitle / resolveSingerName", () => {
  it("字符串直接 trim", () => {
    expect(resolveSongTitle("  七里香  ")).toBe("七里香");
    expect(resolveSingerName(" 周杰伦 ")).toBe("周杰伦");
  });

  it("对象优先 songName，其次 songTitle，最后 name", () => {
    expect(resolveSongTitle({ songName: "A", songTitle: "B", name: "C" })).toBe("A");
    expect(resolveSongTitle({ songTitle: "B", name: "C" })).toBe("B");
    expect(resolveSongTitle({ name: "C" })).toBe("C");
  });

  it("空值返回空串", () => {
    expect(resolveSongTitle(null)).toBe("");
    expect(resolveSongTitle(undefined)).toBe("");
    expect(resolveSingerName(null)).toBe("");
    expect(resolveSingerName({})).toBe("");
  });
});

describe("性别 / 类型文案", () => {
  it("用户性别仅区分 0 女 1 男", () => {
    expect(getUserSex(0)).toBe("女");
    expect(getUserSex(1)).toBe("男");
    expect(getUserSex(2)).toBe("");
  });

  it("歌手性别支持数字与字符串，2 表示保密", () => {
    expect(getSingerSexLabel(0)).toBe("女");
    expect(getSingerSexLabel("1")).toBe("男");
    expect(getSingerSexLabel(2)).toBe("保密");
    expect(getSingerSexLabel(null)).toBe("");
    expect(getSingerSexLabel("")).toBe("");
    expect(getSingerSexLabel(9)).toBe("");
  });

  it("歌手类型映射", () => {
    expect(getSingerKindLabel(0)).toBe("个人");
    expect(getSingerKindLabel("1")).toBe("组合");
    expect(getSingerKindLabel(2)).toBe("其他");
    expect(getSingerKindLabel(undefined)).toBe("");
  });
});

describe("日期格式化", () => {
  const date = new Date(2020, 4, 3, 9, 5, 7);

  it("getBirth 输出 yyyy-MM-dd", () => {
    expect(getBirth(date)).toBe("2020-05-03");
  });

  it("formatDate 输出 yyyy-MM-dd HH:mm:ss 并补零", () => {
    expect(formatDate(date)).toBe("2020-05-03 09:05:07");
  });

  it("空值返回空串", () => {
    expect(getBirth(null)).toBe("");
    expect(getBirth("")).toBe("");
    expect(formatDate(null)).toBe("");
  });
});

describe("parseLyric", () => {
  it("解析带时间戳的 LRC 并按时间排序", () => {
    const result = parseLyric("[00:05.00]第二句\n[00:01.00]第一句");

    expect(result).toEqual([
      [1, "第一句"],
      [5, "第二句"],
    ]);
  });

  it("同一行多个时间戳会展开", () => {
    expect(parseLyric("[00:01.00][00:02.50]副歌")).toEqual([
      [1, "副歌"],
      [2.5, "副歌"],
    ]);
  });

  it("无时间戳时按行返回，时间记为 -1 并过滤结构标签", () => {
    expect(parseLyric("第一行\n[verse1]\n第二行\n[chorus]")).toEqual([
      [-1, "第一行"],
      [-1, "第二行"],
    ]);
  });

  it("空文本返回空数组", () => {
    expect(parseLyric("")).toEqual([]);
    expect(parseLyric(null as unknown as string)).toEqual([]);
  });
});

describe("formatSeconds", () => {
  it("不足一分钟补零", () => {
    expect(formatSeconds(0)).toBe("0:00");
    expect(formatSeconds(5)).toBe("0:05");
    expect(formatSeconds("59")).toBe("0:59");
  });

  it("分钟级别格式化", () => {
    expect(formatSeconds(65)).toBe("1:05");
    expect(formatSeconds(600)).toBe("10:00");
  });
});
