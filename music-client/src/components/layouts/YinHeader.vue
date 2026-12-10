<template>
  <header class="yin-header glass-chrome">
    <div ref="headerInnerRef" class="yin-header__inner">
      <div class="header-left">
        <svg class="header-logo" aria-hidden="true" @click="goHome">
          <use xlink:href="#icon-erji"></use>
        </svg>
        <div class="header-title" @click="goHome">{{ musicName }}</div>
        <el-menu
          ref="navMenuRef"
          class="header-menu"
          mode="horizontal"
          :ellipsis="false"
          :default-active="activeNavName"
          @select="handleHeaderSelect"
        >
          <el-menu-item
            v-for="item in headerNavList"
            :key="item.path"
            :index="item.name"
            :data-nav="item.name"
          >
            {{ item.name }}
          </el-menu-item>
        </el-menu>
        <el-input
          class="header-search"
          v-model="keywords"
          placeholder="搜索歌曲、歌手、歌单"
          @keyup.enter="goSearch"
        >
          <template #prefix>
            <Search class="header-search-icon" />
          </template>
        </el-input>
      </div>

      <div class="header-right">
        <div class="header-extra">
          <router-link
            class="header-ai-tab"
            :class="{ 'is-active': activeNavName === AI_WORKSHOP_NAME }"
            :data-nav="AI_WORKSHOP_NAME"
            :data-indicator-inset="14"
            to="/ai-music"
          >
            <Sparkles class="header-ai-tab__icon" />
            <span class="header-ai-tab__label">AI 工坊</span>
          </router-link>

          <el-menu
            v-if="!token"
            class="yin-sign-menu"
            mode="horizontal"
            :ellipsis="false"
            :default-active="activeNavName"
            @select="handleSignSelect"
          >
            <el-menu-item
              v-for="item in signList"
              :key="item.path"
              :index="item.name"
              :data-nav="item.name"
            >
              {{ item.name }}
            </el-menu-item>
          </el-menu>

          <el-dropdown v-else class="user-wrap" trigger="click">
            <el-image class="user" fit="contain" :src="attachImageUrl(userPic)" />
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="(item, index) in menuList"
                  :key="index"
                  @click.stop="goMenuList(item.path)"
                >
                  {{ item.name }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <span
        class="header-nav-indicator"
        :class="{ 'is-ready': indicator.ready }"
        :style="indicatorStyle"
      />
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from "vue";
import { ElMessage } from "element-plus";
import { Search, Sparkles } from "@lucide/vue";
import { useRoute, useRouter } from "vue-router";

import { useConfigureStore } from "../../store/configure";
import { useSearchStore } from "../../store/search";
import { useUserStore } from "../../store/user";
import { fetchUserLogout } from "../../api/user";
import { attachImageUrl } from "../../utils";

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();
const configureStore = useConfigureStore();
const searchStore = useSearchStore();

const musicName = "Yin-music";
const HOME_PATH = "/";
const AI_WORKSHOP_NAME = "AI 工坊";
const SIGN_OUT = "0";
const headerNavList = [
  { name: "首页", path: "/" },
  { name: "歌单", path: "/song-sheet" },
  { name: "歌手", path: "/singer" },
  { name: "AI 广场", path: "/ai-square" },
];
const signList = [{ name: "登录", path: "/sign-in" }];
const menuList = [
  { name: "个人主页", path: "/personal" },
  { name: "设置", path: "/setting" },
  { name: "退出", path: SIGN_OUT },
];
const navRoutes: Array<[prefix: string, name: string]> = [
  ["/song-sheet", "歌单"],
  ["/singer", "歌手"],
  ["/ai-square", "AI 广场"],
  ["/ai-music", AI_WORKSHOP_NAME],
  ["/sign-in", "登录"],
];

const keywords = ref("");
const activeNavName = computed(() => {
  if (route.path === "/") return "首页";
  return navRoutes.find(([prefix]) => route.path.startsWith(prefix))?.[1] ?? "";
});
const userPic = computed(() => userStore.userPic);
const token = computed(() => configureStore.token);

const headerInnerRef = ref<HTMLElement | null>(null);
const indicator = ref({ left: 0, width: 0, ready: false });

const indicatorStyle = computed(() => ({
  left: `${indicator.value.left}px`,
  width: `${indicator.value.width}px`,
  opacity: indicator.value.ready ? 1 : 0,
}));

function syncIndicator() {
  const root = headerInnerRef.value;
  const item = activeNavName.value
    ? root?.querySelector<HTMLElement>(`[data-nav="${activeNavName.value}"]`)
    : null;
  if (!root || !item) {
    indicator.value = { ...indicator.value, ready: false };
    return;
  }
  const rootRect = root.getBoundingClientRect();
  const itemRect = item.getBoundingClientRect();
  const inset = Math.min(
    Number(item.dataset.indicatorInset ?? 20),
    itemRect.width / 4
  );
  const next = {
    left: itemRect.left - rootRect.left + inset,
    width: itemRect.width - inset * 2,
  };
  if (!indicator.value.ready) {
    indicator.value = { ...next, ready: false };
    requestAnimationFrame(() => {
      indicator.value = { ...indicator.value, ready: true };
    });
    return;
  }
  indicator.value = { ...next, ready: true };
}

watch(activeNavName, () => nextTick(syncIndicator), { flush: "post" });
watch(token, () => nextTick(syncIndicator), { flush: "post" });
onMounted(() => {
  nextTick(syncIndicator);
  window.addEventListener("resize", syncIndicator);
});
onBeforeUnmount(() => window.removeEventListener("resize", syncIndicator));

function goHome() {
  router.push({ path: HOME_PATH });
}

function goMenuList(path: string) {
  if (path === SIGN_OUT) {
    // 作废服务端会话，避免路由守卫探测到会话后自动恢复登录态
    fetchUserLogout().catch(() => {
      // 会话已失效或服务不可达时忽略，本地状态照常清理
    });
    configureStore.setToken(false);
    userStore.setUserId("");
    userStore.setUsername("");
    userStore.setUserPic("");
    router.push({ path: "/sign-in" });
  } else {
    router.push({ path });
  }
}

function goSearch() {
  if (keywords.value !== "") {
    searchStore.setKeyword(keywords.value);
    router.push({
      path: "/search",
      query: { keywords: keywords.value },
    });
  } else {
    ElMessage({
      message: "搜索内容不能为空",
      type: "error",
    });
  }
}

function handleHeaderSelect(selectedName: string) {
  const target = headerNavList.find((item) => item.name === selectedName);
  if (target) {
    router.push({ path: target.path });
  }
}

function handleSignSelect(selectedName: string) {
  const target = signList.find((item) => item.name === selectedName);
  if (target) {
    router.push({ path: target.path });
  }
}
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";
@import "@/assets/css/global.scss";

.glass-chrome {
  position: fixed;
  top: 0;
  left: 0;
  z-index: 100;
  width: 100%;
  border-bottom: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}

.yin-header__inner {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1.5rem;
  height: var(--header-height);
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 0 28px;
  box-sizing: border-box;
  white-space: nowrap;
}

.header-left {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;
  gap: 0.75rem;
}

.header-right {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  min-width: 0;
}

.header-extra {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-ai-tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 14px;
  border-radius: 999px;
  background: var(--surface-secondary);
  color: var(--foreground);
  font-size: 0.85rem;
  font-weight: 500;
  text-decoration: none;
  white-space: nowrap;
  transition: background 0.2s ease, color 0.2s ease;

  &:hover {
    background: var(--surface-tertiary);
  }

  &.is-active {
    background: var(--accent);
    color: #fff;
  }
}

.header-ai-tab__icon {
  width: 16px;
  height: 16px;
}

@media (prefers-reduced-motion: reduce) {
  .header-ai-tab {
    transition: none;
  }
}

.header-logo {
  font-size: $font-size-logo;
  font-weight: bold;
  cursor: pointer;
  @include icon(1.9rem, var(--foreground));
  vertical-align: middle;
}

.header-title {
  font-size: $font-size-logo;
  font-weight: 600;
  flex-shrink: 0;
  cursor: pointer;
  color: var(--foreground);
  letter-spacing: -0.02em;
}

.header-search {
  width: min(220px, 100%);
  flex: 0 1 220px;
  min-width: 0;

  :deep(.el-input__wrapper) {
    border-radius: 999px;
    background: var(--surface-secondary);
    box-shadow: none;
  }
}

.header-search-icon {
  width: 16px;
  height: 16px;
  color: var(--muted);
}

.header-menu {
  flex: 1;
  border-bottom: none !important;
  min-width: 0;
  height: var(--header-height);
  background: transparent !important;
  overflow-x: auto;
  overflow-y: hidden;
}

.header-nav-indicator {
  position: absolute;
  bottom: 0;
  z-index: 2;
  height: 2px;
  border-radius: 1px;
  background: var(--accent);
  pointer-events: none;
}

.header-nav-indicator.is-ready {
  transition:
    left 0.28s cubic-bezier(0.4, 0, 0.2, 1),
    width 0.28s cubic-bezier(0.4, 0, 0.2, 1),
    opacity 0.2s ease;
}

@media (prefers-reduced-motion: reduce) {
  .header-nav-indicator.is-ready {
    transition: none;
  }
}

.header-menu::-webkit-scrollbar {
  display: none;
}

.yin-sign-menu {
  border-bottom: none !important;
  height: var(--header-height);
  background: transparent !important;
}

:deep(.header-menu .el-menu-item),
:deep(.yin-sign-menu .el-menu-item) {
  background-color: transparent !important;
  height: var(--header-height);
  line-height: var(--header-height);
  border-bottom: none !important;
  color: var(--muted);
  font-weight: 500;

  &.is-active {
    color: var(--foreground) !important;
    font-weight: 600;
    border-bottom: none !important;
  }

  &:hover:not(.is-active) {
    color: color-mix(in srgb, var(--foreground) 70%, transparent) !important;
  }
}

.user-wrap {
  position: relative;
  display: flex;
  align-items: center;

  .user {
    width: $header-user-width;
    height: $header-user-width;
    border-radius: $header-user-radius;
    margin-right: 0;
    cursor: pointer;
  }
}

@media screen and (max-width: $sm) {
  .header-logo {
    display: none;
  }

  .header-title {
    margin-left: 0;
    font-size: 12px !important;
    max-width: 76px;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .header-search {
    display: none;
  }

  .yin-header__inner {
    gap: 4px;
    padding: 0 12px;
  }

  .header-left {
    flex: 1;
    min-width: 0;
    overflow: hidden;
  }

  .header-menu {
    flex: 1;
    min-width: 0;
  }

  :deep(.header-menu .el-menu-item),
  :deep(.yin-sign-menu .el-menu-item) {
    padding: 0 7px;
    font-size: 14px;
  }

  .header-extra {
    gap: 6px;
    flex: 0 0 auto;
    position: relative;
    z-index: 3;
  }

  .header-ai-tab {
    height: 30px;
    padding: 0 10px;
  }

  .header-ai-tab__label {
    display: none;
  }

  .header-right {
    flex: 0 0 auto;
  }

  .yin-sign-menu {
    min-width: 0;
  }

  .user-wrap .user {
    width: 28px;
    height: 28px;
  }
}
</style>
