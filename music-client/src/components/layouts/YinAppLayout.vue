<template>
  <div class="yin-layout">
    <header class="yin-layout-header">
      <YinHeader />
    </header>
    <div class="yin-layout-content">
      <div class="main-content">
        <router-view />
      </div>
      <YinPlayQueue />
      <YinPlayerBar />
      <SongCommentDialog
        :model-value="showSongCommentDialog"
        :song-id="songId"
        @update:modelValue="configureStore.setShowSongCommentDialog"
      />
      <el-backtop :right="28" :bottom="176" />
      <router-link
        v-if="!isAiWorkshop"
        class="ai-fab"
        to="/ai-music"
        aria-label="打开 AI 音乐工坊"
        title="AI 工坊 · 把灵感变成一首歌"
      >
        <svg class="ai-fab__ring" viewBox="0 0 100 100" aria-hidden="true">
          <circle class="ai-fab__ring-track" cx="50" cy="50" r="46" />
          <circle class="ai-fab__ring-arc" cx="50" cy="50" r="46" />
          <circle class="ai-fab__ring-arc ai-fab__ring-arc--dot" cx="50" cy="50" r="46" />
          <circle class="ai-fab__ring-satellite" cx="50" cy="4" r="2.4" />
        </svg>
        <span class="ai-fab__core" aria-hidden="true">
          <Sparkles class="ai-fab__icon" />
          <span class="ai-fab__label">AI 工坊</span>
        </span>
      </router-link>
    </div>
    <YinFooter v-if="!isLyricPage && !isAiWorkshop && !isAuthPage" />
  </div>
</template>

<script lang="ts" setup>
import { computed } from "vue";
import { useRoute } from "vue-router";
import { Sparkles } from "@lucide/vue";
import YinHeader from "./YinHeader.vue";
import YinPlayQueue from "./YinPlayQueue.vue";
import YinPlayerBar from "./YinPlayerBar.vue";
import YinFooter from "./YinFooter.vue";
import SongCommentDialog from "../business/SongCommentDialog.vue";

import { useConfigureStore } from "../../store/configure";
import { useUserStore } from "../../store/user";
import { useSongStore } from "../../store/song";
import { usePlayerStore } from "../../store/player";
import { RouterName } from "../../enums";

const configureStore = useConfigureStore();
const userStore = useUserStore();
const songStore = useSongStore();
const playerStore = usePlayerStore();
const route = useRoute();
const STORE_CACHE_KEY = "dataStore";
const songId = computed(() => songStore.songId);
const showSongCommentDialog = computed(() => configureStore.showSongCommentDialog);
const isLyricPage = computed(() => route.path.startsWith(`${RouterName.Lyric}`));
const isAiWorkshop = computed(() => route.path.startsWith("/ai-music"));
const AUTH_PATHS = [RouterName.SignIn, RouterName.SignUp, RouterName.ForgotPassword];
const isAuthPage = computed(() => AUTH_PATHS.includes(route.path as RouterName));

if (sessionStorage.getItem(STORE_CACHE_KEY)) {
  const cacheStore = JSON.parse(sessionStorage.getItem(STORE_CACHE_KEY) as string);
  if (cacheStore.configure) {
    configureStore.$patch(cacheStore.configure);
  }
  if (cacheStore.user) {
    userStore.$patch(cacheStore.user);
  }
  if (cacheStore.song) {
    songStore.$patch(cacheStore.song);
  }
  if (cacheStore.player) {
    playerStore.$patch(cacheStore.player);
  }
}

const saveStoreToSession = () => {
  sessionStorage.setItem(
    STORE_CACHE_KEY,
    JSON.stringify({
      configure: configureStore.$state,
      user: userStore.$state,
      song: songStore.$state,
      player: playerStore.$state,
    })
  );
};

window.addEventListener("beforeunload", saveStoreToSession);
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";
@import "@/assets/css/global.scss";

.yin-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--background);
  color: var(--foreground);
}
.yin-layout-header {
  padding: 0;
}
.yin-layout-content {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  padding: 0;
  margin: 0;
  background: var(--background);
}

.main-content {
  flex: 1;
  min-height: 0;
  padding-top: var(--header-height);
  background: var(--background);
}

/* AI 工坊悬浮入口：同心圆球体 + 旋转星环。
   主色 #2aa3ef 取自站点蓝色区块，等同 var.scss 的 $color-blue-light；
   深一档的 #1689d0 只用于弧线与内阴影，保持同一色相。
   el-backtop 的 :right="28" :bottom="176" 与本入口同列并置于其上方
   （--player-height 64 + 入口 72 + 间距 40），避免滚动后两个控件重叠。 */
.ai-fab {
  --ai-fab-blue: #2aa3ef;
  --ai-fab-blue-deep: #1689d0;

  position: fixed;
  right: 28px;
  bottom: calc(var(--player-height) + 24px);
  z-index: 90;
  display: grid;
  place-items: center;
  width: 72px;
  height: 72px;
  border-radius: 50%;
  text-decoration: none;
  -webkit-tap-highlight-color: transparent;
  transition: transform 0.28s cubic-bezier(0.2, 0.8, 0.25, 1);

  &:hover {
    transform: translateY(-3px) scale(1.05);

    .ai-fab__core {
      box-shadow:
        inset 0 1px 1px rgba(255, 255, 255, 0.5),
        inset 0 0 0 1px rgba(255, 255, 255, 0.3),
        inset 0 -12px 20px rgba(22, 137, 208, 0.2),
        0 0 0 9px rgba(42, 163, 239, 0.16),
        0 16px 32px rgba(42, 163, 239, 0.42),
        0 4px 10px rgba(20, 100, 160, 0.18);
    }

    .ai-fab__ring {
      animation-duration: 3.2s;
    }

    .ai-fab__icon {
      transform: rotate(-14deg) scale(1.1);
    }
  }

  &:active {
    transform: translateY(-1px) scale(0.97);
  }

  &:focus-visible {
    outline: none;

    .ai-fab__core {
      outline: 3px solid rgba(29, 29, 31, 0.55);
      outline-offset: 5px;
    }
  }
}

.ai-fab__core {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  color: #fff;
  background: var(--ai-fab-blue);
  box-shadow:
    inset 0 1px 1px rgba(255, 255, 255, 0.46),
    inset 0 0 0 1px rgba(255, 255, 255, 0.26),
    inset 0 -12px 20px rgba(22, 137, 208, 0.16),
    0 0 0 6px rgba(42, 163, 239, 0.12),
    0 10px 24px rgba(42, 163, 239, 0.34),
    0 3px 8px rgba(20, 100, 160, 0.14);
  transition: box-shadow 0.28s ease;

  &::before {
    content: "";
    position: absolute;
    inset: 0;
    border-radius: 50%;
    background: radial-gradient(
      115% 78% at 28% -6%,
      rgba(255, 255, 255, 0.26),
      transparent 62%
    );
    pointer-events: none;
  }
}

.ai-fab__icon {
  position: relative;
  width: 20px;
  height: 20px;
  stroke-width: 2.1;
  transition: transform 0.28s ease;
}

.ai-fab__label {
  position: relative;
  font-size: 10px;
  font-weight: 600;
  line-height: 1;
  letter-spacing: 0.03em;
  text-shadow: 0 1px 2px rgba(9, 90, 150, 0.32);
}

.ai-fab__ring {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
  pointer-events: none;
  animation: ai-fab-spin 9s linear infinite;
}

.ai-fab__ring-track,
.ai-fab__ring-arc {
  fill: none;
}

.ai-fab__ring-track {
  stroke: rgba(42, 163, 239, 0.24);
  stroke-width: 1.4;
}

.ai-fab__ring-arc {
  stroke: var(--ai-fab-blue);
  stroke-width: 2.6;
  stroke-linecap: round;
  stroke-dasharray: 58 231;
}

.ai-fab__ring-arc--dot {
  stroke: var(--ai-fab-blue-deep);
  stroke-width: 3;
  stroke-dasharray: 6 283;
  stroke-dashoffset: -70;
}

.ai-fab__ring-satellite {
  fill: var(--ai-fab-blue-deep);
}

@keyframes ai-fab-spin {
  to {
    transform: rotate(360deg);
  }
}

@media screen and (max-width: 768px) {
  /* 窄屏收成纯图标圆钮，文字交给 aria-label / title */
  .ai-fab {
    right: 16px;
    bottom: calc(var(--player-height) + 14px);
    width: 62px;
    height: 62px;
  }

  .ai-fab__core {
    width: 52px;
    height: 52px;
    gap: 0;
  }

  .ai-fab__icon {
    width: 22px;
    height: 22px;
  }

  .ai-fab__label {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .ai-fab,
  .ai-fab__core,
  .ai-fab__icon {
    transition: none;
  }

  .ai-fab__ring,
  .ai-fab:hover .ai-fab__ring {
    animation: none;
  }

  .ai-fab:hover,
  .ai-fab:active,
  .ai-fab:hover .ai-fab__icon {
    transform: none;
  }
}
</style>
