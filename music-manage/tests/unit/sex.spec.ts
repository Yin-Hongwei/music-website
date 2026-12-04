import {
  changeSingerKind,
  changeSingerSex,
  changeUserSex,
  singerKindTagType,
  singerSexTagType,
} from "@/utils/sex";

describe("changeSingerSex", () => {
  it("0 女 / 1 男 / 2 保密", () => {
    expect(changeSingerSex(0)).toBe("女");
    expect(changeSingerSex("1")).toBe("男");
    expect(changeSingerSex(2)).toBe("保密");
  });

  it("空值显示占位符，非法值显示未知", () => {
    expect(changeSingerSex(null)).toBe("—");
    expect(changeSingerSex(undefined)).toBe("—");
    expect(changeSingerSex("")).toBe("—");
    expect(changeSingerSex(9)).toBe("未知");
  });
});

describe("changeSingerKind", () => {
  it("0 个人 / 1 组合 / 2 其他", () => {
    expect(changeSingerKind(0)).toBe("个人");
    expect(changeSingerKind("1")).toBe("组合");
    expect(changeSingerKind(2)).toBe("其他");
  });

  it("非法值显示未知", () => {
    expect(changeSingerKind(undefined)).toBe("未知");
    expect(changeSingerKind(5)).toBe("未知");
  });
});

describe("changeUserSex", () => {
  it("数字与中文都支持", () => {
    expect(changeUserSex(0)).toBe("女");
    expect(changeUserSex("1")).toBe("男");
    expect(changeUserSex(2)).toBe("保密");
    expect(changeUserSex("男")).toBe("男");
  });

  it("非法值显示未知", () => {
    expect(changeUserSex(undefined)).toBe("未知");
    expect(changeUserSex("其他")).toBe("未知");
  });
});

describe("标签类型", () => {
  it("歌手性别标签", () => {
    expect(singerSexTagType(0)).toBe("error");
    expect(singerSexTagType(1)).toBe("primary");
    expect(singerSexTagType(2)).toBe("default");
    expect(singerSexTagType(null)).toBe("default");
  });

  it("歌手类型标签", () => {
    expect(singerKindTagType(0)).toBe("info");
    expect(singerKindTagType("1")).toBe("success");
    expect(singerKindTagType(2)).toBe("warning");
    expect(singerKindTagType(9)).toBe("default");
  });
});
