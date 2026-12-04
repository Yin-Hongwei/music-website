#!/usr/bin/env bash
# 启动本地 ACE-Step 音乐生成服务（Apple Silicon / MPS）。
# 前台运行：scripts/start-ace-step.sh
# 后台常驻：nohup scripts/start-ace-step.sh > /tmp/acestep-api.log 2>&1 &
set -euo pipefail

ACE_STEP_DIR="${ACESTEP_DIR:-$HOME/Documents/workspace/ACE-Step-1.5}"
PORT="${ACESTEP_PORT:-8001}"

if [ ! -x "$ACE_STEP_DIR/.venv/bin/acestep-api" ]; then
  echo "未找到 ACE-Step：$ACE_STEP_DIR/.venv/bin/acestep-api" >&2
  echo "可通过 ACESTEP_DIR 指定安装目录" >&2
  exit 1
fi

cd "$ACE_STEP_DIR"
# MPS 需要放开显存水位限制；LM 走 MLX，与 DiT 共享统一内存
export PYTORCH_MPS_HIGH_WATERMARK_RATIO=0.0
export ACESTEP_LM_BACKEND="${ACESTEP_LM_BACKEND:-mlx}"

exec .venv/bin/acestep-api --host 127.0.0.1 --port "$PORT" --download-source modelscope
