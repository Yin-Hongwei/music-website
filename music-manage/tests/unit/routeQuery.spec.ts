import { routeQueryValue } from "@/utils/routeQuery";

describe("routeQueryValue", () => {
  it("空值返回空串", () => {
    expect(routeQueryValue(null)).toBe("");
    expect(routeQueryValue(undefined)).toBe("");
  });

  it("数组取第一个值", () => {
    expect(routeQueryValue(["a", "b"])).toBe("a");
    expect(routeQueryValue([])).toBe("");
  });

  it("其他类型转字符串", () => {
    expect(routeQueryValue(3)).toBe("3");
    expect(routeQueryValue("abc")).toBe("abc");
  });
});
