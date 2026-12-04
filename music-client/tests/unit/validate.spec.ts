import { validatePassword } from "@/utils/validate";

describe("validatePassword", () => {
  it("空密码报错", () => {
    const callback = jest.fn();

    validatePassword({}, "", callback);

    expect(callback).toHaveBeenCalledTimes(1);
    expect((callback.mock.calls[0][0] as Error).message).toBe("密码不能为空");
  });

  it("纯空格视为空", () => {
    const callback = jest.fn();

    validatePassword({}, "   ", callback);

    expect((callback.mock.calls[0][0] as Error).message).toBe("密码不能为空");
  });

  it("少于 6 位报错", () => {
    const callback = jest.fn();

    validatePassword({}, "12345", callback);

    expect((callback.mock.calls[0][0] as Error).message).toBe("密码至少 6 位");
  });

  it("合法密码不报错", () => {
    const callback = jest.fn();

    validatePassword({}, "123456", callback);

    expect(callback).toHaveBeenCalledWith();
  });
});
