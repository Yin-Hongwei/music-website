import {
  emptyPagedResult,
  ensureArray,
  normalizePagedResult,
} from "@/utils/api-response-data";

describe("ensureArray", () => {
  it("数组原样返回", () => {
    expect(ensureArray([1, 2])).toEqual([1, 2]);
  });

  it("非数组返回空数组", () => {
    expect(ensureArray(null)).toEqual([]);
    expect(ensureArray("abc")).toEqual([]);
    expect(ensureArray({ records: [] })).toEqual([]);
  });
});

describe("normalizePagedResult", () => {
  it("规范化后端分页对象", () => {
    const result = normalizePagedResult({ records: [1, 2], total: 10, page: 1, size: 2 }, 1, 10);

    expect(result).toEqual({
      records: [1, 2],
      page: 1,
      size: 2,
      total: 10,
      hasMore: true,
    });
  });

  it("缺省字段回退到入参", () => {
    const result = normalizePagedResult({ records: [1] }, 3, 20);

    expect(result.page).toBe(3);
    expect(result.size).toBe(20);
    expect(result.total).toBe(0);
    expect(result.hasMore).toBe(false);
  });

  it("末页 hasMore 为 false", () => {
    const result = normalizePagedResult({ records: [1, 2], total: 4, page: 2, size: 2 }, 1, 10);

    expect(result.hasMore).toBe(false);
  });

  it("数组载荷缺少 records 字段时返回空列表", () => {
    const result = normalizePagedResult([1, 2, 3], 2, 3);

    expect(result.records).toEqual([]);
    expect(result.total).toBe(0);
    expect(result.page).toBe(2);
    expect(result.size).toBe(3);
    expect(result.hasMore).toBe(false);
  });
});

describe("emptyPagedResult", () => {
  it("返回空页", () => {
    expect(emptyPagedResult(1, 20)).toEqual({
      records: [],
      page: 1,
      size: 20,
      total: 0,
      hasMore: false,
    });
  });
});
