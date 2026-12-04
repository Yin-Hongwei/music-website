<template>
  <div class="page-shell personal">
    <header class="profile-card">
      <el-image
        class="profile-card__avatar"
        fit="cover"
        :src="attachImageUrl(userPic)"
        @click="dialogTableVisible = true"
      />
      <div class="profile-card__meta">
        <h1 class="profile-card__name">{{ personalInfo.username || "用户" }}</h1>
        <p class="profile-card__intro">{{ personalInfo.introduction || "这个人很懒，什么都没写" }}</p>
      </div>
      <el-button class="profile-card__edit" round @click="goPage">
        <Pencil class="btn-icon" />
        修改个人信息
      </el-button>
    </header>

    <el-tabs v-model="activeTab" class="segment-tabs">
      <el-tab-pane :label="`收藏歌曲 (${collectSongList.length})`" name="songs">
        <TabPanel
          title="收藏的歌曲"
          :count="collectSongList.length"
          unit="首"
          icon="music"
          action-text="去发现音乐"
          :empty="!collectSongList.length"
          empty-title="还没有收藏歌曲"
          empty-description="听到喜欢的歌点一下收藏，就会保存在这里"
          @action="goDiscover"
        >
          <SongList v-if="collectSongList.length" :songList="collectSongList" :show="true" @changeData="changeData" />
        </TabPanel>
      </el-tab-pane>
      <el-tab-pane :label="`收藏歌单 (${collectSongSheetList.length})`" name="songSheets">
        <TabPanel
          title="收藏的歌单"
          :count="collectSongSheetList.length"
          unit="张"
          icon="playlist"
          action-text="去逛歌单"
          :empty="!collectSongSheetList.length"
          empty-title="还没有收藏歌单"
          empty-description="在歌单广场收藏喜欢的歌单，随时回来继续听"
          @action="goSongSheets"
        >
          <CoverCardGrid v-if="collectSongSheetList.length" :playList="collectSongSheetList" path="song-sheet-detail" />
        </TabPanel>
      </el-tab-pane>
      <el-tab-pane :label="`AI 创作 (${aiWorks.length})`" name="aiWorks">
        <TabPanel
          title="我的 AI 作品"
          :count="aiWorks.length"
          unit="首"
          icon="sparkles"
          action-text="去 AI 工坊"
          :empty="!aiWorks.length"
          empty-title="还没有 AI 作品"
          empty-description="在 AI 工坊生成的第一首作品，会自动保存在这里"
          @action="goWorkshop"
        >
          <AiWorkList v-if="aiWorks.length" :items="aiWorks" @changed="loadAiWorks" @reuse="reuseWork" />
        </TabPanel>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="dialogTableVisible" title="修改头像">
      <upload></upload>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { Pencil } from "@lucide/vue";

import SongList from "@/components/business/SongList.vue";
import CoverCardGrid from "@/components/business/CoverCardGrid.vue";
import AiWorkList from "@/components/business/AiWorkList.vue";
import TabPanel from "@/components/business/TabPanel.vue";
import Upload from "@/pages/user/Upload.vue";
import { useUserStore } from "@/store/user";
import { fetchAiHistory, type AiHistoryItem } from "@/api/aiMusic";
import { fetchCollectionByUserId, fetchUserById } from "@/api/user";
import { RouterName } from "@/enums";
import { attachImageUrl } from "@/utils";
import { ensureArray } from "@/utils/api-response-data";
import { useAppActions } from "@/composables/useAppActions";

type UserCollectionDetail = {
  songs?: any[];
  songSheets?: any[];
};

const userStore = useUserStore();
const { routerManager } = useAppActions();
const router = useRouter();

const dialogTableVisible = ref(false);
const activeTab = ref("songs");
const collectSongList = ref<any[]>([]);
const collectSongSheetList = ref<any[]>([]);
const aiWorks = ref<AiHistoryItem[]>([]);
const personalInfo = reactive({
  username: "",
  userSex: "",
  birth: "",
  location: "",
  introduction: "",
});

const userId = computed(() => userStore.userId);
const userPic = computed(() => userStore.userPic);

watch(userPic, () => {
  dialogTableVisible.value = false;
});

function goPage() {
  routerManager(RouterName.Setting, { path: RouterName.Setting });
}

/** 三个 tab 头部统一的跳转入口 */
function goDiscover() {
  router.push("/");
}

function goSongSheets() {
  router.push("/song-sheet");
}

function goWorkshop() {
  router.push("/ai-music");
}

async function getUserInfo(id: string | number) {
  if (id === "" || id == null) return;
  try {
    const result = await fetchUserById(id);
    const user = result && result.data ? result.data : null;
    if (!user) return;

    personalInfo.username = user.username || "";
    personalInfo.userSex = user.sex || "";
    personalInfo.birth = user.birth || "";
    personalInfo.introduction = user.introduction || "";
    personalInfo.location = user.location || "";
  } catch {
    // 未登录或接口异常时保持默认展示
  }
}

/** 用户收藏：后端一次返回歌曲与歌单实体列表（按收藏时间排序） */
async function getCollection(id: string | number) {
  if (id === "" || id == null) return;
  collectSongList.value = [];
  collectSongSheetList.value = [];
  try {
    const result = await fetchCollectionByUserId(id);
    const raw = result != null ? result.data : undefined;
    if (!raw || typeof raw !== "object" || Array.isArray(raw)) return;
    const data = raw as UserCollectionDetail;
    collectSongList.value = ensureArray(data.songs);
    collectSongSheetList.value = ensureArray(data.songSheets);
  } catch {
    // 未登录或接口异常时保持空列表
  }
}

function changeData() {
  getCollection(userId.value);
}

async function loadAiWorks() {
  try {
    aiWorks.value = await fetchAiHistory();
  } catch {
    // 加载失败时保留已有作品，不把页面清空
  }
}

function reuseWork(item: AiHistoryItem) {
  router.push({ path: "/ai-music", query: { reuse: item.taskId } });
}

onMounted(() => {
  getUserInfo(userId.value);
  getCollection(userId.value);
  loadAiWorks();
});
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.personal {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  border-radius: 28px;
  background: var(--surface);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
  flex-wrap: wrap;
}

.profile-card__avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  flex-shrink: 0;
  cursor: pointer;
  background: var(--surface-tertiary);
  overflow: hidden;
}

.profile-card__meta {
  flex: 1;
  min-width: 0;
}

.profile-card__name {
  margin: 0;
  font-family: $font-display;
  font-size: clamp(1.5rem, 2.2vw, 1.875rem);
  font-weight: 600;
  letter-spacing: -0.02em;
  color: var(--foreground);
  line-height: 1.2;
}

.profile-card__intro {
  margin: 6px 0 0;
  font-size: 0.875rem;
  line-height: 1.45;
  color: var(--muted);
}

.profile-card__edit {
  flex-shrink: 0;
  background: var(--surface-secondary);
  border-color: transparent;
  color: var(--foreground);

  &:hover {
    background: var(--surface-tertiary);
    border-color: transparent;
    color: var(--foreground);
  }
}

.btn-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
}

/* 内容统一放进 TabPanel 后，去掉子组件自带的独立卡片外壳 */
.personal :deep(.tab-panel .song-list) {
  padding: 0;
  border-radius: 0;
  background: transparent;
}

/* 歌单改用等宽栅格，与另外两个 tab 的行/留白节奏一致 */
.personal :deep(.tab-panel .cover-grid__body) {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.personal :deep(.tab-panel .cover-tile) {
  width: auto;
  margin: 0;
}

@media screen and (max-width: $sm) {
  .profile-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 20px;
  }

  .profile-card__edit {
    width: 100%;
  }

  .personal :deep(.tab-panel .cover-grid__body) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px;
  }
}
</style>
