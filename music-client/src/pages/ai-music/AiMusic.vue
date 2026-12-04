<template>
  <div class="page-shell ai-page">
    <header class="ai-hero">
      <h1 class="ai-hero__slogan">
        描述你的音乐灵感，AI 为你创作歌词与旋律
      </h1>
    </header>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="10">
        <section class="ai-result">
          <div class="ai-result__head">
            <h2 class="ai-result__title">风格设定</h2>
          </div>

          <div class="ai-voice">
            <div class="ai-voice__row">
              <span class="ai-voice__label">时长</span>
              <div class="ai-voice__options">
                <button v-for="option in durationOptions" :key="option" type="button" class="pill-chip ai-chip"
                  :class="{ 'is-active': durationSeconds === option }" :aria-pressed="durationSeconds === option"
                  @click="durationSeconds = option">
                  <Check v-if="durationSeconds === option" class="ai-chip__check" :size="12" />
                  {{ option }} 秒
                </button>
              </div>
            </div>
            <div class="ai-voice__row">
              <span class="ai-voice__label">类型</span>
              <div class="ai-voice__options">
                <button v-for="option in typeOptions" :key="option.value" type="button" class="pill-chip ai-chip"
                  :class="{ 'is-active': selectedType === option.value }" :aria-pressed="selectedType === option.value"
                  @click="selectedType = option.value">
                  <Check v-if="selectedType === option.value" class="ai-chip__check" :size="12" />
                  {{ option.label }}
                </button>
              </div>
            </div>
            <div class="ai-voice__row">
              <span class="ai-voice__label">曲风</span>
              <div class="ai-voice__options">
                <button v-for="option in genreOptions" :key="option.tag" type="button" class="pill-chip ai-chip"
                  :class="{ 'is-active': genre === option.tag }" :aria-pressed="genre === option.tag"
                  @click="genre = genre === option.tag ? '' : option.tag">
                  <Check v-if="genre === option.tag" class="ai-chip__check" :size="12" />
                  {{ option.label }}
                </button>
              </div>
            </div>
            <div class="ai-voice__row">
              <span class="ai-voice__label">人声</span>
              <div class="ai-voice__options">
                <button v-for="option in vocalGenderOptions" :key="option.value" type="button"
                  class="pill-chip ai-chip" :class="{ 'is-active': vocalGender === option.value }"
                  :aria-pressed="vocalGender === option.value" :disabled="instrumental"
                  @click="vocalGender = option.value">
                  <Check v-if="vocalGender === option.value" class="ai-chip__check" :size="12" />
                  {{ option.label }}
                </button>
              </div>
            </div>
            <div class="ai-voice__row">
              <span class="ai-voice__label">音色</span>
              <div class="ai-voice__options">
                <button v-for="preset in timbreOptions" :key="preset.tag || 'auto'" type="button"
                  class="pill-chip ai-chip" :class="{ 'is-active': vocalTimbre === preset.tag }"
                  :aria-pressed="vocalTimbre === preset.tag" :title="preset.desc" :disabled="instrumental"
                  @click="vocalTimbre = preset.tag">
                  <Check v-if="vocalTimbre === preset.tag" class="ai-chip__check" :size="12" />
                  {{ preset.label }}
                </button>
              </div>
            </div>
            <p class="ai-voice__hint">
              <span class="ai-voice__dot" />
              <template v-if="instrumental">纯音乐无需设置人声与音色</template>
              <template v-else>
                <strong>{{ currentTimbre.label }}</strong>
                <span v-if="currentTimbre.desc">· {{ currentTimbre.desc }}</span>
              </template>
            </p>
          </div>
        </section>
      </el-col>

      <el-col :xs="24" :lg="14">
        <section class="ai-chat">
          <div class="ai-chat__head">
            <div class="ai-chat__head-meta">
              <p class="ai-chat__head-title">
                <span class="ai-chat__status-dot" />
                {{ activeConversationTitle }}
              </p>
              <p class="ai-chat__settings" :title="`本次生成按这些设定：${currentSettingsText}`">
                <SlidersHorizontal :size="12" />
                <span class="ai-chat__settings-label">本次设定</span>
                <span class="ai-chat__settings-value">{{ currentSettingsText }}</span>
              </p>
            </div>
            <div class="ai-chat__head-actions">
              <el-button v-if="messages.length" round size="small" :icon="SquarePen" @click="newConversation">
                新建对话
              </el-button>
              <el-button round size="small" :icon="History" @click="openConversations">
                对话历史<template v-if="conversations.length">（{{ conversations.length }}）</template>
              </el-button>
            </div>
          </div>

          <div ref="messageListRef" class="ai-chat__messages">
            <div v-if="!messages.length" class="ai-chat__empty">
              <div class="ai-empty__badge">
                <AudioLines :size="26" :stroke-width="1.8" />
              </div>
              <h3 class="ai-empty__title">把你脑子里的画面，写成一首歌</h3>
              <p class="ai-empty__desc">
                说说情绪、场景或故事，AI 先写歌词，你过目之后再生成音乐。
              </p>

              <div class="ai-empty__steps" aria-label="创作流程">
                <span class="ai-empty__step"><i>1</i>描述灵感</span>
                <ArrowRight class="ai-empty__step-arrow" :size="12" />
                <span class="ai-empty__step"><i>2</i>确认歌词</span>
                <ArrowRight class="ai-empty__step-arrow" :size="12" />
                <span class="ai-empty__step"><i>3</i>生成音乐</span>
              </div>

              <p class="ai-empty__label">没想好？从一段灵感开始</p>
              <div class="ai-empty__prompts">
                <button v-for="idea in promptIdeas" :key="idea.title" type="button" class="ai-idea"
                  :aria-label="`填入灵感：${idea.title}`" @click="useIdea(idea)">
                  <span class="ai-idea__icon">
                    <component :is="idea.icon" :size="16" :stroke-width="1.8" />
                  </span>
                  <span class="ai-idea__title">{{ idea.title }}</span>
                  <span class="ai-idea__text">{{ idea.prompt }}</span>
                  <ArrowUpRight class="ai-idea__arrow" :size="14" />
                </button>
              </div>
            </div>

            <div v-for="(message, index) in messages" :key="index" class="ai-msg" :class="`is-${message.role}`">
              <span class="ai-msg__avatar" :aria-label="message.role === 'user' ? '你' : 'AI 创作助手'">
                <User v-if="message.role === 'user'" :size="14" />
                <Sparkles v-else :size="14" />
              </span>
              <div class="ai-msg__stack">
                <div v-if="bubbleText(message)" class="ai-msg__bubble">
                  {{ bubbleText(message) }}
                </div>

                <div v-if="message.card" class="ai-card" :class="`is-${cardState(message.card)}`">
                  <div class="ai-card__head">
                    <span class="ai-card__icon" aria-hidden="true">
                      <component :is="cardIcon(message.card)" :size="16" :stroke-width="1.9" />
                    </span>
                    <div class="ai-card__heading">
                      <p class="ai-card__title">{{ cardTitle(message.card) }}</p>
                      <div class="ai-card__tags">
                        <span v-for="tag in cardTagList(message.card)" :key="tag" class="ai-card__tag">{{ tag }}</span>
                      </div>
                    </div>
                    <span class="ai-card__status" :class="`is-${cardState(message.card)}`">
                      <span class="ai-card__status-dot" />{{ cardStateLabel(message.card) }}
                    </span>
                  </div>

                  <template v-if="isIdle(message.card)">
                    <el-input v-if="message.card.editing" v-model="message.card.lyrics" type="textarea" :rows="6"
                      resize="none" />
                    <div v-else-if="!isInstrumentalCard(message.card)" class="ai-card__lyrics">
                      <template v-for="(line, lineIndex) in lyricLines(message.card.lyrics)" :key="lineIndex">
                        <span v-if="line.isSection" class="ai-card__section">{{ line.text }}</span>
                        <span v-else class="ai-card__line">{{ line.text || "\u00a0" }}</span>
                      </template>
                    </div>
                    <p v-else class="ai-card__hint">纯音乐无需歌词，AI 会按上面的设定写一段风格描述。</p>
                    <p v-if="message.card.editing" class="ai-card__tip">改完点「完成编辑」，生成时会用这版歌词。</p>
                    <div class="ai-card__actions">
                      <div class="ai-card__actions-secondary">
                        <el-button v-if="!isInstrumentalCard(message.card)" round size="small" :icon="Pencil"
                          @click="toggleCardEditing(message.card)">
                          {{ message.card.editing ? "完成编辑" : "编辑歌词" }}
                        </el-button>
                        <el-button v-if="!isInstrumentalCard(message.card)" round size="small" :icon="WandSparkles"
                          :disabled="streaming" :title="`按${typeLabel(message.card.type)}重写一版歌词`"
                          @click="rewriteCard(message.card)">
                          换一版歌词
                        </el-button>
                      </div>
                      <el-button class="ai-card__primary" type="primary" round size="small" :icon="Sparkles"
                        :disabled="generating || !canGenerateCard(message.card)" @click="generate(message.card)">
                        生成音乐
                      </el-button>
                    </div>
                  </template>

                  <template v-else-if="isRunning(message.card)">
                    <div class="ai-card__progress">
                      <el-progress :percentage="message.card.progress" :stroke-width="6" :show-text="false" />
                      <div class="ai-card__progress-meta">
                        <span class="ai-card__stage">
                          <span class="ai-card__pulse" />{{ message.card.stage || "排队中…" }}
                        </span>
                        <span class="ai-card__percent">{{ Math.round(message.card.progress) }}%</span>
                      </div>
                    </div>
                    <div class="ai-card__actions">
                      <div class="ai-card__actions-secondary">
                        <el-button round size="small" :icon="CircleStop" :loading="cancelling"
                          :disabled="!message.card.taskId" @click="cancelGeneration(message.card)">
                          停止生成
                        </el-button>
                      </div>
                      <span class="ai-card__note">生成通常要一两分钟，可以先留在这里</span>
                    </div>
                  </template>

                  <template v-else-if="message.card.status === 'succeeded'">
                    <AiPreviewPlayer :src="resolveAiAudioUrl(message.card.audioUrl)" />
                    <div class="ai-card__actions">
                      <div class="ai-card__actions-secondary">
                        <el-button round size="small" :icon="Download" @click="downloadCard(message.card)">
                          下载
                        </el-button>
                        <el-button v-if="isLoggedIn" round size="small" :icon="Upload"
                          :disabled="!canPublishCard(message.card)" :loading="publishing"
                          @click="publish(message.card.taskId)">
                          {{ publishLabel(message.card.taskId) }}
                        </el-button>
                        <el-button round size="small" :icon="RotateCcw" :disabled="generating"
                          @click="generate(message.card)">
                          重新生成
                        </el-button>
                      </div>
                    </div>
                  </template>

                  <template v-else>
                    <div class="ai-card__error">
                      <CircleAlert :size="16" />
                      <span>{{
                        message.card.error ||
                        (cardState(message.card) === "cancelled"
                          ? "已停止生成"
                          : "生成失败，可以再试一次")
                      }}</span>
                    </div>
                    <div class="ai-card__actions">
                      <div class="ai-card__actions-secondary">
                        <el-button round size="small" :icon="RotateCcw" :disabled="generating"
                          @click="generate(message.card)">
                          重试
                        </el-button>
                      </div>
                    </div>
                  </template>
                </div>
              </div>
            </div>

            <div v-if="streaming" class="ai-msg is-assistant">
              <span class="ai-msg__avatar" aria-label="AI 创作助手"><Sparkles :size="14" /></span>
              <div class="ai-msg__stack">
                <div class="ai-msg__bubble is-streaming">
                  <span v-if="!streamDisplayText" class="ai-msg__typing">
                    <i /><i /><i /> 正在写歌词…
                  </span>
                  <template v-else>{{ streamDisplayText }}<span class="ai-msg__caret" /></template>
                </div>
              </div>
            </div>
          </div>

          <div class="ai-chat__composer">
            <div class="ai-composer__wrap">
              <div class="ai-composer" :class="{ 'is-disabled': streaming || !isLoggedIn }">
                <el-input ref="composerInputRef" v-model="draft" class="ai-composer__input" type="textarea"
                  :autosize="{ minRows: 1, maxRows: 5 }" resize="none"
                  :placeholder="isLoggedIn ? '比如：夏夜骑车经过海边，副歌轻快一点…' : '登录后就能开始创作…'"
                  :disabled="streaming || !isLoggedIn" @keydown.enter.exact="onComposerEnter" />
                <el-button class="ai-composer__send" type="primary" circle :icon="Send" :loading="streaming"
                  :disabled="!isLoggedIn || !draft.trim()" aria-label="发送" @click="sendMessage" />
              </div>
              <div v-if="!isLoggedIn" class="ai-composer__gate" role="button" tabindex="0"
                aria-label="登录后开始创作" @click="requireLogin()" @keydown.enter.prevent="requireLogin()">
                <span class="ai-composer__gate-pill">
                  <LogIn :size="13" /> 登录后开始创作 <ArrowRight :size="13" />
                </span>
              </div>
            </div>
          </div>
        </section>
      </el-col>
    </el-row>

    <el-drawer v-model="conversationsVisible" direction="rtl" size="min(420px, 92vw)" append-to-body>
      <template #header>
        <div class="ai-history__head">
          <span class="ai-history__title">对话历史</span>
          <el-tag v-if="conversations.length" size="small" effect="plain" round>
            {{ conversations.length }}
          </el-tag>
        </div>
      </template>

      <el-empty v-if="!conversations.length" description="还没有对话记录" :image-size="80" />

      <ul v-else class="ai-history__list">
        <li v-for="item in conversations" :key="item.id" class="ai-history__item ai-conv"
          :class="{ 'is-active': item.id === conversationId }" @click="openConversation(item)">
          <div class="ai-conv__info">
            <p class="ai-conv__name">{{ item.title || "新对话" }}</p>
            <p class="ai-conv__time">{{ formatDate(item.updateTime) }}</p>
          </div>
          <div class="ai-conv__actions" @click.stop>
            <el-button circle size="small" :icon="Pencil" aria-label="重命名"
              @click="renameConversation(item)" />
            <el-button circle size="small" :icon="Trash2" aria-label="删除"
              @click="removeConversation(item)" />
          </div>
        </li>
      </ul>
    </el-drawer>
  </div>
</template>

<script lang="ts" setup>
import { computed, nextTick, onUnmounted, ref, watch, type Component } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox, type InputInstance } from "element-plus";
import {
  ArrowRight,
  ArrowUpRight,
  AudioLines,
  Check,
  CircleAlert,
  CircleCheck,
  CircleStop,
  Download,
  History,
  Loader2,
  LogIn,
  Moon,
  Music2,
  Pencil,
  RotateCcw,
  Send,
  SlidersHorizontal,
  Sparkles,
  SquarePen,
  Sunrise,
  Trash2,
  Upload,
  User,
  WandSparkles,
  Waves,
} from "@lucide/vue";

import { useUserStore } from "@/store/user";
import {
  AiTaskExpiredError,
  cancelAiTask,
  createAiConversation,
  createAiTask,
  deleteAiConversation,
  downloadAiAudio,
  fetchAiConversation,
  fetchAiConversations,
  fetchAiHistory,
  fetchAiTask,
  publishAiMusic,
  resolveAiAudioUrl,
  saveAiConversation,
  streamAiChat,
  type AiChatMessage,
  type AiConversationDetail,
  type AiConversationSummary,
  type AiHistoryItem,
  type AiReviewStatus,
  type AiTaskState,
  type AiTaskStatus,
  type AiVocalGender,
  type AiVocalLanguage,
} from "@/api/aiMusic";
import {
  parseAiChatCard,
  type AiGenCardParams,
  type AiTypeValue,
} from "@/utils/aiMusic";
import {
  aiFormatDate as formatDate,
  aiGenreLabel as genreLabel,
  aiGenreOptions as genreOptions,
  aiGenderLabel as genderLabel,
  aiTimbreAuto,
  aiTimbreLabel as timbreLabel,
  aiTimbreOptions,
  aiTimbrePresets as timbrePresets,
  aiTypeLabel as typeLabel,
  aiTypeOptions as typeOptions,
} from "@/utils/aiMusic";
import AiPreviewPlayer from "@/components/business/AiPreviewPlayer.vue";
import { RouterName } from "@/enums";

const durationOptions = [30, 60, 90, 120];
const POLL_INTERVAL_MS = 2000;
const POLL_TIMEOUT_MS = 15 * 60 * 1000;

/** 空状态灵感卡：点击只填入输入框，由用户改完再发送，避免误触直接生成 */
interface PromptIdea {
  title: string;
  prompt: string;
  icon: Component;
}

const promptIdeas: PromptIdea[] = [
  {
    title: "夏夜 · 海边",
    prompt: "写夏夜骑车经过海边的感觉，风是咸的，副歌轻快一点，别太甜",
    icon: Waves,
  },
  {
    title: "晚安 · 异地",
    prompt: "写给异地恋人的晚安，克制一点，像一条没敢发出去的消息",
    icon: Moon,
  },
  {
    title: "清晨 · 出发",
    prompt: "毕业那天走出校门，回头看了一眼，把那个画面写成副歌",
    icon: Sunrise,
  },
];

const vocalGenderOptions: { value: AiVocalGender; label: string }[] = [
  { value: "female", label: "女声" },
  { value: "male", label: "男声" },
];

type TypeOptionValue = AiTypeValue;

/** 对话内生成卡片：确认 → 进度（可停止）→ 结果，均在卡片原地变化 */
interface GenCard {
  lyrics: string;
  stylePrompt: string;
  durationSeconds: number;
  type: TypeOptionValue;
  genre: string;
  vocalGender: AiVocalGender;
  vocalTimbre: string;
  taskId: string;
  status: "idle" | AiTaskState;
  progress: number;
  stage: string;
  error: string;
  audioUrl: string;
  editing: boolean;
}

type ChatMessage = AiChatMessage & { card?: GenCard };

const messages = ref<ChatMessage[]>([]);
const draft = ref("");
const streaming = ref(false);
const streamText = ref("");
const messageListRef = ref<HTMLElement | null>(null);
const composerInputRef = ref<InputInstance | null>(null);

const durationSeconds = ref(30);
const selectedType = ref<TypeOptionValue>("zh");
const genre = ref("");
const instrumental = computed(() => selectedType.value === "instrumental");
const voiceLanguage = computed<AiVocalLanguage>(() =>
  selectedType.value === "instrumental" ? "zh" : selectedType.value,
);
const vocalGender = ref<AiVocalGender>("female");
const vocalTimbre = ref(timbrePresets.female[0].tag);
/** 音色随人声联动，"自动"作为额外一档；说明文案用于解释抽象形容词 */
const timbreOptions = computed(() => aiTimbreOptions(vocalGender.value));
const currentTimbre = computed(
  () =>
    timbreOptions.value.find((preset) => preset.tag === vocalTimbre.value) ??
    aiTimbreAuto,
);
const task = ref<AiTaskStatus | null>(null);

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const isLoggedIn = computed(() => !!userStore.userId);
const works = ref<AiHistoryItem[]>([]);
const conversations = ref<AiConversationSummary[]>([]);
const conversationId = ref<number | null>(null);
const conversationsVisible = ref(false);
const publishing = ref(false);
const cancelling = ref(false);

/** 会话栏：草稿态显示"新的创作"，已保存的会话显示后端标题 */
const activeConversationTitle = computed(() => {
  if (!conversationId.value) return "新的创作";
  return (
    conversations.value.find((item) => item.id === conversationId.value)
      ?.title || "新的创作"
  );
});

/** 把左侧参数回显到对话区，避免用户忘记这次会按什么设定生成 */
const currentSettingsText = computed(() => {
  const parts: string[] = [
    `${durationSeconds.value} 秒`,
    typeLabel(selectedType.value),
    genreLabel(genre.value) || "曲风不限",
  ];
  if (!instrumental.value) {
    parts.push(genderLabel(vocalGender.value), currentTimbre.value.label);
  }
  return parts.filter(Boolean).join(" · ");
});

let saveChain: Promise<unknown> = Promise.resolve();
let saveErrorShown = false;
let conversationLoadErrorShown = false;

/** 登录门禁：AI 工坊的对话能力仅登录可用，未登录统一提示并带用户去登录页 */
function requireLogin(): boolean {
  if (isLoggedIn.value) return true;
  ElMessage({ message: "请先登录", type: "warning" });
  router.push({ path: RouterName.SignIn });
  return false;
}

function openConversations() {
  if (!requireLogin()) return;
  conversationsVisible.value = true;
  loadConversations();
}

/** 新建对话：只清空本地进入草稿态，第一条消息落库时再创建会话 */
async function newConversation() {
  if (!requireLogin()) return;
  if (generating.value || streaming.value) {
    ElMessage.warning("请等待当前任务或回复完成");
    return;
  }
  stopPolling();
  persistSession();
  await flushSaves();
  messages.value = [];
  streamText.value = "";
  conversationId.value = null;
  await scrollToBottom();
  ElMessage.success("已新建对话");
}

let pollTimer = 0;
let pollStartedAt = 0;
let abortController: AbortController | null = null;
let sessionRestoring = false;

watch(vocalGender, (gender) => {
  // 空 tag 是"自动"，切人声时保留；具体音色落到新性别的默认档
  if (
    vocalTimbre.value &&
    !timbrePresets[gender].some((preset) => preset.tag === vocalTimbre.value)
  ) {
    vocalTimbre.value = timbrePresets[gender][0]?.tag ?? "";
  }
});

watch(
  () => userStore.userId,
  async () => {
    stopPolling();
    abortController?.abort();
    works.value = [];
    conversations.value = [];
    conversationId.value = null;
    messages.value = [];
    if (!isLoggedIn.value) return;
    await loadWorks();
    await loadConversations();
    if (route.query.reuse) {
      await applyReuse(String(route.query.reuse));
      return;
    }
    if (conversations.value.length) {
      await loadConversation(conversations.value[0].id);
      return;
    }
    syncCardsWithHistory();
    resumeActiveTask();
    await scrollToBottom();
  },
  { immediate: true },
);

watch(
  () => route.query.reuse,
  (value) => {
    if (value) applyReuse(String(value));
  },
);

const isRunning = (card: GenCard) =>
  card.status === "queued" || card.status === "running";
const isIdle = (card: GenCard) => card.status === "idle";
const isInstrumentalCard = (card: GenCard) => card.type === "instrumental";
const canGenerateCard = (card: GenCard) =>
  isInstrumentalCard(card) || !!card.lyrics.trim();
const generating = computed(() =>
  messages.value.some((message) => message.card && isRunning(message.card)),
);

/** 灵感卡：填入草稿并聚焦，不自动发送 */
function useIdea(idea: PromptIdea) {
  if (!requireLogin()) return;
  draft.value = idea.prompt;
  nextTick(() => composerInputRef.value?.focus());
}

/** AI 回复按后端协议带【歌词】【风格提示】标记，气泡只留自然语言部分，正文交给卡片 */
function stripAiMarkers(text: string) {
  return text.split("【风格提示】")[0].replace(/【歌词】/g, "").trim();
}

function bubbleText(message: ChatMessage) {
  if (message.role === "user") return message.content;
  if (!message.card) return stripAiMarkers(message.content);
  // 带卡片时只保留开场白，避免歌词在气泡和卡片里重复出现
  return stripAiMarkers(message.content.split("【歌词】")[0]);
}

const streamDisplayText = computed(() => stripAiMarkers(streamText.value));

/** 歌词按行渲染，[verse] / [chorus] 等段落标记转成小标签 */
function lyricLines(lyrics: string) {
  return lyrics.split("\n").map((raw) => {
    const section = raw.trim().match(/^\[(.+)\]$/);
    return { text: section ? section[1] : raw, isSection: !!section };
  });
}

type CardState = "idle" | "running" | "succeeded" | "cancelled" | "failed";

function cardState(card: GenCard): CardState {
  if (isIdle(card)) return "idle";
  if (isRunning(card)) return "running";
  if (card.status === "succeeded") return "succeeded";
  if (card.status === "cancelled") return "cancelled";
  return "failed";
}

const cardStateLabels: Record<CardState, string> = {
  idle: "待确认",
  running: "生成中",
  succeeded: "已完成",
  cancelled: "已停止",
  failed: "失败",
};

function cardStateLabel(card: GenCard) {
  return cardStateLabels[cardState(card)];
}

function cardTitle(card: GenCard) {
  switch (cardState(card)) {
    case "idle":
      return isInstrumentalCard(card)
        ? "风格已就绪，确认后生成"
        : "歌词写好了，先过目一下";
    case "running":
      return "正在生成音乐";
    case "succeeded":
      return "生成完成，听听看";
    case "cancelled":
      return "这次生成已停止";
    default:
      return "这次生成没成功";
  }
}

function cardIcon(card: GenCard): Component {
  switch (cardState(card)) {
    case "running":
      return Loader2;
    case "succeeded":
      return CircleCheck;
    case "cancelled":
    case "failed":
      return CircleAlert;
    default:
      return Music2;
  }
}

function cardTagList(card: GenCard) {
  const parts = [`${card.durationSeconds} 秒`, typeLabel(card.type)];
  const genreText = genreLabel(card.genre);
  if (genreText) parts.push(genreText);
  if (!isInstrumentalCard(card)) {
    parts.push(genderLabel(card.vocalGender), timbreLabel(card.vocalTimbre));
  }
  return parts.filter(Boolean);
}

function cardByTask(taskId: string) {
  return messages.value.find((message) => message.card?.taskId === taskId)
    ?.card;
}

function reviewOf(taskId: string): AiReviewStatus {
  return (
    works.value.find((row) => row.taskId === taskId)?.reviewStatus ?? "none"
  );
}

function canPublishCard(card: GenCard) {
  const status = reviewOf(card.taskId);
  return (
    card.status === "succeeded" &&
    !!card.audioUrl &&
    (status === "none" || status === "rejected") &&
    !publishing.value
  );
}

function publishLabel(taskId: string) {
  const status = reviewOf(taskId);
  if (status === "pending") return "审核中";
  if (status === "approved") return "已发布";
  return "发布到广场";
}

async function scrollToBottom() {
  await nextTick();
  const el = messageListRef.value;
  if (el) el.scrollTop = el.scrollHeight;
}

/** 用发送时锁定的参数生成卡片，流式期间改左侧选项不会影响这张卡片 */
function buildCard(content: string, params: AiGenCardParams): GenCard | undefined {
  const parsed = parseAiChatCard(content, params);
  if (!parsed) return undefined;
  return {
    ...parsed,
    taskId: "",
    status: "idle",
    progress: 0,
    stage: "",
    error: "",
    audioUrl: "",
    editing: false,
  };
}

/** 卡片内改写：把卡片的歌词发回对话，让 AI 用目标语言重写 */
function rewriteCard(card: GenCard) {
  if (streaming.value || isInstrumentalCard(card) || !card.lyrics.trim())
    return;
  draft.value = `请保留以下歌词的结构与意境，用${typeLabel(
    card.type,
  )}重写一版：\n${card.lyrics}`;
  sendMessage();
}

/** 结束编辑时立即落库，避免改完歌词切会话或刷新后丢失 */
function toggleCardEditing(card: GenCard) {
  card.editing = !card.editing;
  if (!card.editing) persistSession();
}

function lastUserMessage() {
  for (let i = messages.value.length - 1; i >= 0; i--) {
    if (messages.value[i].role === "user") return messages.value[i].content;
  }
  return "";
}

/** 输入法组合中按回车是确认候选词，不能直接发送 */
function onComposerEnter(event: KeyboardEvent) {
  if (event.isComposing || event.keyCode === 229) return;
  event.preventDefault();
  sendMessage();
}

async function sendMessage() {
  if (!requireLogin()) return;
  const text = draft.value.trim();
  if (!text || streaming.value) return;

  draft.value = "";
  // 发送瞬间锁定参数，流式期间用户改左侧选项不会篡改这张卡片的生成条件
  const cardParams: AiGenCardParams = {
    durationSeconds: durationSeconds.value,
    type: selectedType.value,
    genre: genre.value,
    vocalGender: vocalGender.value,
    vocalTimbre: vocalTimbre.value,
  };
  messages.value.push({ role: "user", content: text });
  persistSession();
  streaming.value = true;
  streamText.value = "";
  abortController = new AbortController();
  await scrollToBottom();

  try {
    await streamAiChat(
      messages.value
        .filter(
          (message) =>
            message.content &&
            (message.role === "user" || message.role === "assistant"),
        )
        .map(({ role, content }) => ({ role, content })),
      {
        vocalLanguage: instrumental.value
          ? "instrumental"
          : voiceLanguage.value,
        genre: genre.value,
      },
      (chunk) => {
        streamText.value += chunk;
        scrollToBottom();
      },
      abortController.signal,
    );
    if (streamText.value.trim()) {
      const content = streamText.value;
      messages.value.push({
        role: "assistant",
        content,
        card: buildCard(content, cardParams),
      });
    }
  } catch (error) {
    if ((error as Error)?.name !== "AbortError") {
      messages.value.push({
        role: "assistant",
        content: "对话失败，请稍后重试。",
      });
    }
  } finally {
    streaming.value = false;
    streamText.value = "";
    abortController = null;
    persistSession();
    await scrollToBottom();
  }
}

function stopPolling() {
  if (pollTimer) {
    window.clearInterval(pollTimer);
    pollTimer = 0;
  }
}

async function loadConversations() {
  if (!isLoggedIn.value) {
    conversations.value = [];
    return;
  }
  try {
    conversations.value = await fetchAiConversations();
    conversationLoadErrorShown = false;
  } catch {
    // 请求失败时保留原列表，避免把"接口不可用"误显示成"还没有对话记录"
    if (!conversationLoadErrorShown) {
      conversationLoadErrorShown = true;
      ElMessage.error("对话历史加载失败，请确认后端已更新并重启");
    }
  }
}

function parseMessages(raw?: string | null): ChatMessage[] {
  if (!raw) return [];
  try {
    const parsed: unknown = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed.filter(
      (message): message is ChatMessage =>
        !!message &&
        (message.role === "user" || message.role === "assistant") &&
        typeof message.content === "string",
    );
  } catch {
    return [];
  }
}

async function loadConversation(id: number) {
  let detail: AiConversationDetail | null;
  try {
    detail = await fetchAiConversation(id);
  } catch {
    ElMessage.error("对话加载失败，请确认后端已更新并重启");
    return;
  }
  if (!detail) {
    ElMessage.error("对话不存在或已删除");
    conversationId.value = null;
    messages.value = [];
    return;
  }
  sessionRestoring = true;
  try {
    messages.value = parseMessages(detail.payload);
    conversationId.value = id;
  } finally {
    sessionRestoring = false;
  }
  syncCardsWithHistory();
  resumeActiveTask();
  await scrollToBottom();
}

async function openConversation(item: AiConversationSummary) {
  if (item.id === conversationId.value) {
    conversationsVisible.value = false;
    return;
  }
  if (generating.value || streaming.value) {
    ElMessage.warning("请等待当前任务或回复完成");
    return;
  }
  stopPolling();
  persistSession();
  await flushSaves();
  await loadConversation(item.id);
  conversationsVisible.value = false;
}

async function removeConversation(item: AiConversationSummary) {
  if (item.id === conversationId.value && (generating.value || streaming.value)) {
    ElMessage.warning("请等待当前任务或回复完成");
    return;
  }
  try {
    await ElMessageBox.confirm(
      `删除「${item.title || "新对话"}」后不可恢复，确定删除？`,
      "删除对话",
      {
        type: "warning",
        confirmButtonText: "删除",
        cancelButtonText: "取消",
      },
    );
  } catch (error) {
    return;
  }
  persistSession();
  await flushSaves();
  try {
    const response = await deleteAiConversation(item.id);
    if (!response.success) {
      ElMessage.error(response.message || "删除失败");
      return;
    }
    conversations.value = conversations.value.filter((row) => row.id !== item.id);
    if (conversationId.value === item.id) {
      stopPolling();
      abortController?.abort();
      conversationId.value = null;
      messages.value = [];
      streamText.value = "";
    }
    ElMessage.success("已删除");
  } catch (error) {
    ElMessage.error("删除失败，请重试");
  }
}

async function renameConversation(item: AiConversationSummary) {
  let title: string;
  try {
    const { value } = await ElMessageBox.prompt("输入新的对话标题", "重命名对话", {
      inputValue: item.title,
      inputValidator: (value) => (value && value.trim() ? true : "标题不能为空"),
      confirmButtonText: "保存",
      cancelButtonText: "取消",
    });
    title = value.trim();
  } catch {
    // 用户取消
    return;
  }
  try {
    const response = await saveAiConversation(item.id, { title });
    if (!response.success) {
      ElMessage.error(response.message || "重命名失败");
      return;
    }
    item.title = title;
    ElMessage.success("已重命名");
  } catch {
    ElMessage.error("重命名失败，请重试");
  }
}

function isTerminalStatus(status: AiTaskState) {
  return status === "succeeded" || status === "failed" || status === "cancelled";
}

/** 终态失败收口：停止轮询、同步卡片与任务状态，并把结果落库 */
function failCard(taskId: string, message: string) {
  stopPolling();
  const card = cardByTask(taskId);
  if (card) {
    card.status = "failed";
    card.error = message;
  }
  if (task.value?.taskId === taskId) {
    task.value = { ...task.value, status: "failed", error: message };
  }
  persistSession();
}

async function pollTask() {
  const current = task.value;
  if (!current?.taskId) return;
  let next: AiTaskStatus | null;
  try {
    next = await fetchAiTask(current.taskId);
  } catch (error) {
    if (error instanceof AiTaskExpiredError) {
      // 服务端任务已不存在（如后端重启）：立即失败，避免空等超时且刷新后重复进入
      failCard(current.taskId, error.message);
      return;
    }
    // 轮询 401 只停轮询并保留当前会话/消息，不清登录态、不跳首页
    if ((error as { status?: number } | null)?.status === 401) {
      failCard(current.taskId, "登录已失效，请重新登录后再查看进度");
    }
    // 其他网络错误留给下一次轮询重试
    return;
  }
  // 取消 / 终止后不再处理在途响应，避免把已停止的卡片改回「生成中」且不再轮询
  if (!task.value || isTerminalStatus(task.value.status)) return;
  const card = cardByTask(current.taskId);
  if (!next) {
    if (Date.now() - pollStartedAt > POLL_TIMEOUT_MS) {
      failCard(current.taskId, "任务状态查询超时，请重试");
    }
    return;
  }
  task.value = next;
  if (card) {
    card.status = next.status;
    card.progress = next.progress ?? 0;
    card.stage = next.stage ?? "";
    card.error = next.error ?? "";
    card.audioUrl = next.audioUrl ?? "";
  }
  if (!isTerminalStatus(next.status)) return;
  stopPolling();
  persistSession();
  if (next.status === "succeeded") {
    await loadWorks({ silent: true });
    ElMessage.success("音乐生成完成");
    nextTick(scrollToBottom);
  } else if (next.status === "failed") {
    ElMessage.error(next.error || "生成失败");
  }
}

async function generate(card: GenCard) {
  if (generating.value || !canGenerateCard(card)) return;
  stopPolling();
  card.status = "queued";
  card.progress = 0;
  card.stage = "排队中…";
  card.error = "";
  card.audioUrl = "";
  card.taskId = "";
  card.editing = false;

  try {
    const language = card.type === "instrumental" ? "zh" : card.type;
    const response = await createAiTask({
      prompt: card.stylePrompt || lastUserMessage() || "pop music",
      lyrics: isInstrumentalCard(card) ? "" : card.lyrics.trim(),
      durationSeconds: card.durationSeconds,
      vocalLanguage: isInstrumentalCard(card) ? undefined : language,
      instrumental: isInstrumentalCard(card),
      genre: card.genre || undefined,
      vocalGender: isInstrumentalCard(card) ? undefined : card.vocalGender,
      vocalTimbre: isInstrumentalCard(card) ? undefined : card.vocalTimbre,
    });
    if (!response.success || !response.data?.taskId) {
      card.status = "failed";
      card.error = response.message || "提交生成任务失败";
      return;
    }
    card.taskId = response.data.taskId;
    task.value = {
      taskId: card.taskId,
      status: "queued",
      progress: 0,
      stage: "排队中…",
    };
    pollStartedAt = Date.now();
    pollTimer = window.setInterval(pollTask, POLL_INTERVAL_MS);
    persistSession();
  } catch (error) {
    card.status = "failed";
    card.error = "音乐生成服务暂时不可用，请稍后再试";
  }
}

async function cancelGeneration(card: GenCard) {
  if (!card.taskId || !isRunning(card) || cancelling.value) return;
  cancelling.value = true;
  try {
    const response = await cancelAiTask(card.taskId);
    if (!response.success) {
      ElMessage.warning(response.message || "停止失败，请重试");
      return;
    }
    stopPolling();
    card.status = "cancelled";
    card.stage = "";
    card.error = "已停止生成";
    task.value = {
      taskId: card.taskId,
      status: "cancelled",
      progress: 0,
      error: "已停止生成",
    };
    ElMessage.info("已停止生成");
    persistSession();
  } catch {
    ElMessage.error("停止失败，请检查后端服务");
  } finally {
    cancelling.value = false;
  }
}

async function loadWorks(options: { silent?: boolean } = {}) {
  if (!isLoggedIn.value) {
    works.value = [];
    return;
  }
  try {
    works.value = await fetchAiHistory();
    syncCardsWithHistory();
  } catch {
    // 网络抖动 / 接口异常时保留已有作品与卡片状态，避免把进行中的任务误标为失效
    if (!options.silent && works.value.length === 0) {
      ElMessage.warning("作品列表加载失败，请稍后重试");
    }
  }
}

/** 用生成历史校正卡片状态：刷新后补回音频地址，进行中的任务交给 resumeActiveTask 续轮询 */
function syncCardsWithHistory() {
  for (const { card } of messages.value) {
    if (!card?.taskId || card.status === "idle") continue;
    const row = works.value.find((item) => item.taskId === card.taskId);
    if (!row) {
      if (isRunning(card)) {
        card.status = "failed";
        card.error = "任务记录已失效，请重新生成";
      }
      continue;
    }
    card.status = row.status;
    card.error = row.error ?? "";
    card.audioUrl = row.audioUrl ?? "";
    if (isRunning(card)) {
      card.stage = row.status === "queued" ? "排队中…" : "生成中…";
    }
  }
}

/**
 * 把保存失败的原因讲清楚：404 通常是后端还是旧构建、接口未注册，
 * 401 是登录态失效，业务错误则直接透出后端文案。
 */
function describeSaveError(error: unknown): string {
  const failure = error as { status?: number; data?: { message?: string } } | null;
  if (failure?.status === 404) return "会话接口不存在，请重新编译并重启后端";
  if (failure?.status === 401) return "登录已失效，请重新登录";
  const message = error instanceof Error ? error.message : failure?.data?.message;
  return message && message !== "对话保存失败" ? message : "";
}

/** 保存排队执行：首条消息落库时创建会话，之后按会话 id 覆盖保存 */
function persistSession() {
  if (!isLoggedIn.value || sessionRestoring || !messages.value.length) return;
  const payload = JSON.stringify(messages.value);
  saveChain = saveChain
    .then(() => writeConversation(payload))
    .catch((error: unknown) => {
      if (!saveErrorShown) {
        saveErrorShown = true;
        const detail = describeSaveError(error);
        ElMessage.error(detail ? `对话保存失败：${detail}` : "对话保存失败");
      }
    });
}

async function writeConversation(payload: string) {
  if (!isLoggedIn.value) return;
  if (conversationId.value == null) {
    const response = await createAiConversation(payload);
    if (!response.success || !response.data?.id) {
      throw new Error(response.message || "对话保存失败");
    }
    conversationId.value = response.data.id;
    await loadConversations();
  } else {
    const response = await saveAiConversation(conversationId.value, { payload });
    if (!response.success) {
      throw new Error(response.message || "对话保存失败");
    }
  }
  saveErrorShown = false;
}

async function flushSaves() {
  await saveChain;
}

/** 刷新/切换会话后继续轮询当前会话里仍未完成的卡片 */
function resumeActiveTask() {
  if (pollTimer) return;
  const active = messages.value.find(
    (message) => message.card && isRunning(message.card) && message.card.taskId,
  );
  if (!active?.card) return;
  startPolling(active.card.taskId, active.card.status as AiTaskState);
}

function startPolling(taskId: string, status: AiTaskState) {
  stopPolling();
  task.value = {
    taskId,
    status,
    progress: 0,
    stage: status === "queued" ? "排队中…" : "生成中…",
  };
  pollStartedAt = Date.now();
  pollTimer = window.setInterval(pollTask, POLL_INTERVAL_MS);
}

/** 历史时长可能不在预设内，复用参数时归一到最近的选项 */
function nearestDuration(value?: number) {
  if (!value) return durationOptions[0];
  return durationOptions.reduce(
    (best, option) =>
      Math.abs(option - value) < Math.abs(best - value) ? option : best,
    durationOptions[0],
  );
}

async function downloadAudioUrl(audioUrl: string, fileName: string) {
  try {
    const blob = await downloadAiAudio(audioUrl);
    const objectUrl = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = objectUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.setTimeout(() => URL.revokeObjectURL(objectUrl), 1000);
  } catch (error) {
    ElMessage.error("下载失败，请重试");
  }
}

function downloadCard(card: GenCard) {
  if (card.audioUrl)
    downloadAudioUrl(card.audioUrl, `yin-ai-${card.taskId.slice(0, 8)}.wav`);
}

async function publish(taskId: string) {
  if (publishing.value) return;
  publishing.value = true;
  try {
    const response = await publishAiMusic(taskId);
    if (!response.success) {
      ElMessage.error(response.message || "提交失败");
      return;
    }
    ElMessage.success("已提交审核，通过后会展示在 AI 广场");
    const item = works.value.find((row) => row.taskId === taskId);
    if (item) item.reviewStatus = "pending";
    else await loadWorks();
  } catch (error) {
    ElMessage.error("提交失败，请重试");
  } finally {
    publishing.value = false;
  }
}

/** 从个人主页复用参数：清掉 query，开一段新对话并载入可生成的卡片 */
async function applyReuse(taskId: string) {
  router.replace({ path: "/ai-music", query: {} });
  if (!isLoggedIn.value || !taskId) return;
  if (generating.value || streaming.value) {
    ElMessage.warning("请等待当前任务或回复完成");
    return;
  }
  stopPolling();
  persistSession();
  await flushSaves();
  await loadWorks();
  const item = works.value.find((row) => row.taskId === taskId);
  if (!item) {
    ElMessage.warning("作品不存在或已删除");
    return;
  }
  conversationId.value = null;
  messages.value = [];
  streamText.value = "";
  durationSeconds.value = nearestDuration(item.durationSeconds);
  const language = typeOptions.find(
    (option) => option.value !== "instrumental" && option.value === item.vocalLanguage,
  );
  selectedType.value = item.instrumental
    ? "instrumental"
    : ((language?.value as TypeOptionValue) ?? "zh");
  genre.value = item.genre || "";
  if (!item.instrumental && (item.vocalGender === "female" || item.vocalGender === "male")) {
    vocalGender.value = item.vocalGender;
  }
  // 历史里没存音色即"自动"，复用时也要还原成未指定
  if (!item.instrumental) vocalTimbre.value = item.vocalTimbre || "";

  messages.value.push({
    role: "assistant",
    content: "",
    card: {
      lyrics: item.instrumental ? "" : item.lyrics || "",
      stylePrompt: item.prompt || "",
      durationSeconds: durationSeconds.value,
      type: selectedType.value,
      genre: genre.value,
      vocalGender: vocalGender.value,
      vocalTimbre: vocalTimbre.value,
      taskId: "",
      status: "idle",
      progress: 0,
      stage: "",
      error: "",
      audioUrl: "",
      editing: false,
    },
  });
  persistSession();
  await nextTick();
  await scrollToBottom();
}

onUnmounted(() => {
  stopPolling();
  abortController?.abort();
});
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.ai-hero {
  margin-bottom: 24px;
}

.ai-hero__slogan {
  margin: 0;
  font-family: $font-display;
  font-size: clamp(1.05rem, 1.4vw, 1.2rem);
  font-weight: 600;
  letter-spacing: 0;
  line-height: 1.25;
  color: var(--foreground);
}

.ai-page :deep(.el-row) {
  align-items: stretch;
}

.ai-page :deep(.el-col) {
  display: flex;
}

.ai-chat,
.ai-result {
  flex: 1;
}

.ai-chat {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 20px;
  padding: 20px;
  box-shadow: $box-shadow;
}

.ai-chat__messages {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 16px;
  min-height: clamp(300px, calc(100vh - 440px), 480px);
  padding: 0 0 12px;
  overflow-y: auto;
}

.ai-chat__empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 560px;
  margin: auto;
  padding: 12px 4px 20px;
  color: var(--muted);
  text-align: center;
}

.ai-empty__badge {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border: 1px solid rgba(48, 164, 252, 0.2);
  border-radius: 18px;
  background: linear-gradient(
    140deg,
    rgba(48, 164, 252, 0.18),
    rgba(48, 164, 252, 0.04)
  );
  color: var(--accent);
  box-shadow: 0 10px 26px rgba(48, 164, 252, 0.14);
}

.ai-empty__title {
  margin: 16px 0 6px;
  font-family: $font-display;
  font-size: clamp(1rem, 1.4vw, 1.18rem);
  font-weight: 600;
  color: var(--foreground);
}

.ai-empty__desc {
  max-width: 420px;
  margin: 0;
  font-size: 0.85rem;
  line-height: 1.7;
}

.ai-empty__steps {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin: 18px 0 24px;
  font-size: 0.75rem;
}

.ai-empty__step {
  display: inline-flex;
  align-items: center;
  gap: 6px;

  i {
    display: grid;
    place-items: center;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    background: rgba(48, 164, 252, 0.12);
    color: var(--accent);
    font-size: 0.68rem;
    font-style: normal;
    font-weight: 600;
  }
}

.ai-empty__step-arrow {
  color: var(--border);
}

.ai-empty__label {
  width: 100%;
  margin: 0 0 10px;
  font-size: 0.75rem;
  text-align: left;
}

.ai-empty__prompts {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
  width: 100%;
}

.ai-idea {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
  padding: 14px;
  border: 1px solid var(--border);
  border-radius: 14px;
  background: var(--surface-secondary);
  font-family: inherit;
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease,
    box-shadow 0.2s ease;

  &:hover {
    transform: translateY(-2px);
    border-color: rgba(48, 164, 252, 0.4);
    background: var(--surface);
    box-shadow: 0 6px 18px rgba(0, 0, 0, 0.06);
  }

  &:focus-visible {
    outline: 2px solid var(--accent);
    outline-offset: 2px;
  }
}

.ai-idea__icon {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 9px;
  background: rgba(48, 164, 252, 0.12);
  color: var(--accent);
}

.ai-idea__title {
  color: var(--foreground);
  font-size: 0.82rem;
  font-weight: 600;
}

.ai-idea__text {
  display: -webkit-box;
  overflow: hidden;
  color: var(--muted);
  font-size: 0.75rem;
  line-height: 1.55;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.ai-idea__arrow {
  position: absolute;
  top: 14px;
  right: 12px;
  color: var(--muted);
  opacity: 0.45;
  transition: color 0.2s ease, opacity 0.2s ease;
}

.ai-idea:hover .ai-idea__arrow {
  color: var(--accent);
  opacity: 1;
}

.ai-msg {
  display: flex;
  align-items: flex-end;
  gap: 8px;

  &.is-user {
    flex-direction: row-reverse;
  }
}

.ai-msg__avatar {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 28px;
  height: 28px;
  border: 1px solid var(--border);
  border-radius: 50%;
  background: var(--surface-secondary);
  color: var(--muted);
}

.ai-msg.is-assistant .ai-msg__avatar {
  border-color: rgba(48, 164, 252, 0.18);
  background: rgba(48, 164, 252, 0.1);
  color: var(--accent);
}

.ai-msg__stack {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
  max-width: calc(100% - 36px);
}

.ai-msg.is-user .ai-msg__stack {
  align-items: flex-end;
  max-width: 86%;
}

.ai-msg__bubble {
  max-width: 100%;
  padding: 10px 14px;
  border-radius: 16px;
  background: var(--surface-secondary);
  color: var(--foreground);
  font-size: 0.9rem;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.ai-msg.is-user .ai-msg__bubble {
  background: var(--accent);
  color: #fff;
  border-bottom-right-radius: 6px;
}

.ai-msg.is-assistant .ai-msg__bubble {
  border: 1px solid var(--border);
  border-bottom-left-radius: 6px;

  &.is-streaming {
    border-color: rgba(48, 164, 252, 0.24);
  }
}

.ai-msg__typing {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--muted);

  i {
    width: 5px;
    height: 5px;
    border-radius: 50%;
    background: var(--accent);
    animation: ai-typing 1.1s infinite ease-in-out;
  }

  i:nth-child(2) {
    animation-delay: 0.15s;
  }

  i:nth-child(3) {
    animation-delay: 0.3s;
  }
}

.ai-msg__caret {
  display: inline-block;
  width: 2px;
  height: 1em;
  margin-left: 2px;
  background: var(--accent);
  vertical-align: -2px;
  animation: ai-caret 1s steps(1) infinite;
}

@keyframes ai-typing {
  0%,
  60%,
  100% {
    opacity: 0.4;
    transform: translateY(0);
  }

  30% {
    opacity: 1;
    transform: translateY(-3px);
  }
}

@keyframes ai-caret {
  50% {
    opacity: 0;
  }
}

.ai-chat__composer {
  padding-top: 16px;
}

.ai-composer__wrap {
  position: relative;
}

/* 未登录时盖住输入区，但给出明确的登录入口，不再像"能输入却点不动" */
.ai-composer__gate {
  position: absolute;
  inset: 0;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 24px;
  background: rgba(245, 245, 247, 0.72);
  cursor: pointer;
}

.ai-composer__gate-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  border: 1px solid var(--border);
  border-radius: 999px;
  background: var(--surface);
  box-shadow: $box-shadow;
  color: var(--accent);
  font-size: 0.8rem;
  font-weight: 600;
}

.ai-composer {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 6px 6px 6px 18px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 24px;
  box-shadow: $box-shadow, 0 4px 16px rgba(0, 0, 0, 0.05);
  transition: border-color 0.2s ease, box-shadow 0.2s ease;

  &:focus-within {
    border-color: rgba(48, 164, 252, 0.4);
    box-shadow: 0 0 0 3px rgba(48, 164, 252, 0.08),
      0 4px 16px rgba(0, 0, 0, 0.05);
  }

  &.is-disabled {
    background: var(--surface-secondary);
    box-shadow: none;
  }

  :deep(.el-textarea__inner) {
    padding: 7px 0;
    background: transparent;
    border: none;
    box-shadow: none;
    font-family: inherit;
    font-size: 0.92rem;
    line-height: 1.6;
    color: var(--foreground);
  }

  :deep(.el-textarea__inner::placeholder) {
    color: var(--muted);
  }
}

.ai-composer__input {
  flex: 1;
}

.ai-composer__send {
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  border: none;
  box-shadow: 0 2px 8px rgba(48, 164, 252, 0.35);

  :deep(.el-icon) {
    font-size: 17px;
  }

  &.is-disabled {
    box-shadow: none;
  }
}

.ai-result {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-sizing: border-box;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 20px;
  padding: 20px;
  box-shadow: $box-shadow;
}

.ai-result__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 12px;
}

.ai-chat__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  min-height: 42px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border);
}

.ai-chat__head-meta {
  min-width: 0;
}

.ai-chat__head-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 4px;
  overflow: hidden;
  color: var(--foreground);
  font-size: 0.95rem;
  font-weight: 600;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.ai-chat__status-dot {
  flex-shrink: 0;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--accent);
  box-shadow: 0 0 0 3px rgba(48, 164, 252, 0.14);
}

.ai-chat__settings {
  display: flex;
  align-items: center;
  gap: 5px;
  margin: 0;
  overflow: hidden;
  color: var(--muted);
  font-size: 0.72rem;
  line-height: 1.3;
  white-space: nowrap;
  text-overflow: ellipsis;

  svg {
    flex-shrink: 0;
  }
}

.ai-chat__settings-label {
  flex-shrink: 0;
  opacity: 0.75;
}

.ai-chat__settings-value {
  overflow: hidden;
  text-overflow: ellipsis;
}

.ai-chat__head-actions {
  display: flex;
  flex-shrink: 0;
  gap: 8px;

  :deep(.el-button + .el-button) {
    margin-left: 0;
  }
}

.ai-result__title {
  margin: 0;
  font-size: 1.05rem;
  font-weight: 600;
}

.ai-voice {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.ai-voice__row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ai-voice__label {
  flex-shrink: 0;
  width: 2rem;
  color: var(--muted);
  font-size: 0.8rem;
}

.ai-voice__options {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;

  .pill-chip {
    padding: 0.3rem 0.6rem;
    font-size: 0.8rem;
  }

  .pill-chip:disabled {
    opacity: 0.45;
    cursor: not-allowed;
  }

  /* 五行选项共用同一套 chip：浅底 + 细边框，选中态深色带勾 */
  .ai-chip {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 0.32rem 0.72rem;
    border: 1px solid var(--border);
    background: var(--surface-secondary);
    color: var(--muted);
    line-height: 1.4;
    transition: color 0.15s ease, background 0.15s ease,
      border-color 0.15s ease, box-shadow 0.15s ease, transform 0.15s ease;

    &:hover:not(:disabled) {
      color: var(--foreground);
      border-color: var(--foreground);
    }

    &:active:not(:disabled) {
      transform: translateY(1px);
    }

    &.is-active {
      background: var(--foreground);
      border-color: var(--foreground);
      color: #fff;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.14);

      &:hover {
        color: #fff;
      }
    }

    &:focus-visible {
      outline: 2px solid var(--accent);
      outline-offset: 2px;
    }
  }

  .ai-chip__check {
    flex-shrink: 0;
  }
}

.ai-voice__hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
  padding-left: calc(2rem + 8px);
  color: var(--muted);
  font-size: 0.75rem;
  line-height: 1.5;

  strong {
    color: var(--foreground);
    font-weight: 600;
  }
}

.ai-voice__dot {
  flex-shrink: 0;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent);
}

.ai-history__head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-history__title {
  font-size: 1.05rem;
  font-weight: 600;
}

.ai-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  box-sizing: border-box;
  width: 100%;
  padding: 16px;
  border: 1px solid var(--border);
  border-radius: 16px;
  background: var(--surface);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.03);

  &.is-running {
    border-color: rgba(48, 164, 252, 0.28);
  }

  &.is-succeeded {
    border-color: rgba(29, 144, 102, 0.24);
  }

  &.is-failed,
  &.is-cancelled {
    border-color: rgba(245, 108, 108, 0.28);
  }
}

.ai-card__head {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.ai-card__icon {
  display: grid;
  place-items: center;
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: rgba(48, 164, 252, 0.1);
  color: var(--accent);
}

.ai-card.is-succeeded .ai-card__icon {
  background: rgba(29, 144, 102, 0.12);
  color: #1d9066;
}

.ai-card.is-failed .ai-card__icon,
.ai-card.is-cancelled .ai-card__icon {
  background: rgba(245, 108, 108, 0.12);
  color: $color-red;
}

.ai-card.is-running .ai-card__icon svg {
  animation: ai-card-spin 1.6s linear infinite;
}

.ai-card__heading {
  flex: 1;
  min-width: 0;
}

.ai-card__title {
  margin: 0 0 6px;
  color: var(--foreground);
  font-size: 0.9rem;
  font-weight: 600;
}

.ai-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.ai-card__tag {
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--surface-secondary);
  color: var(--muted);
  font-size: 0.7rem;
  line-height: 1.5;
  white-space: nowrap;
}

.ai-card__status {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
  gap: 5px;
  padding: 3px 9px;
  border-radius: 999px;
  background: var(--surface-secondary);
  color: var(--muted);
  font-size: 0.7rem;
  font-weight: 600;
  white-space: nowrap;
}

.ai-card__status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

.ai-card__status.is-idle,
.ai-card__status.is-running {
  background: rgba(48, 164, 252, 0.1);
  color: var(--accent);
}

.ai-card__status.is-running .ai-card__status-dot {
  animation: ai-pulse 1.2s infinite ease-in-out;
}

.ai-card__status.is-succeeded {
  background: rgba(29, 144, 102, 0.12);
  color: #1d9066;
}

.ai-card__status.is-failed,
.ai-card__status.is-cancelled {
  background: rgba(245, 108, 108, 0.12);
  color: $color-red;
}

.ai-card__lyrics {
  max-height: 220px;
  padding: 14px 16px;
  overflow-y: auto;
  border-radius: 12px;
  background: var(--surface-secondary);
  color: var(--foreground);
  font-size: 0.85rem;
  line-height: 1.75;
  white-space: normal;
  word-break: break-word;
}

.ai-card__line {
  display: block;
  min-height: 1.75em;
  white-space: pre-wrap;
}

.ai-card__section {
  display: block;
  width: fit-content;
  margin: 6px 0 2px;
  padding: 1px 8px;
  border-radius: 6px;
  background: rgba(48, 164, 252, 0.12);
  color: var(--accent);
  font-size: 0.7rem;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.ai-card__hint {
  margin: 0;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--surface-secondary);
  color: var(--muted);
  font-size: 0.8rem;
  line-height: 1.6;
}

.ai-card__tip {
  margin: -4px 0 0;
  color: var(--muted);
  font-size: 0.75rem;
}

.ai-card__progress {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 4px 2px;
}

.ai-card__progress-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 0.78rem;
}

.ai-card__stage {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: var(--muted);
}

.ai-card__pulse {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--accent);
  animation: ai-pulse 1.2s infinite ease-in-out;
}

.ai-card__percent {
  color: var(--accent);
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.ai-card__error {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin: 0;
  padding: 12px 14px;
  border-radius: 12px;
  background: rgba(245, 108, 108, 0.08);
  color: $color-red;
  font-size: 0.83rem;
  line-height: 1.6;

  svg {
    flex-shrink: 0;
    margin-top: 2px;
  }
}

.ai-card__actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.ai-card__actions-secondary {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-right: auto;
}

.ai-card__actions-secondary :deep(.el-button + .el-button),
.ai-card__actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.ai-card__note {
  color: var(--muted);
  font-size: 0.72rem;
}

.ai-card__primary {
  box-shadow: 0 2px 8px rgba(48, 164, 252, 0.28);
}

.ai-card :deep(.el-textarea__inner) {
  border-radius: 12px;
  background: var(--surface-secondary);
  box-shadow: none;
  font-family: inherit;
  line-height: 1.6;
}

@keyframes ai-pulse {
  50% {
    opacity: 0.35;
  }
}

@keyframes ai-card-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .ai-msg__typing i,
  .ai-msg__caret,
  .ai-card__pulse,
  .ai-card__status.is-running .ai-card__status-dot,
  .ai-card.is-running .ai-card__icon svg {
    animation: none;
  }
}

.ai-result__tip {
  margin: 0;
  color: var(--muted);
  font-size: 0.8rem;
  line-height: 1.6;
}

.ai-history__list {
  display: flex;
  flex-direction: column;
  margin: 0;
  padding: 0;
}

.ai-history__item {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 14px 4px;
  border-top: 1px solid var(--border);

  &:first-child {
    border-top: 0;
  }
}

.ai-conv {
  flex-direction: row;
  align-items: center;
  gap: 12px;
  padding: 12px 8px;
  border-radius: 12px;
  cursor: pointer;

  &:hover,
  &.is-active {
    background: var(--surface-secondary);
  }
}

.ai-conv__info {
  flex: 1;
  min-width: 0;
}

.ai-conv__name {
  margin: 0;
  font-size: 0.92rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ai-conv__time {
  margin: 4px 0 0;
  color: var(--muted);
  font-size: 0.75rem;
}

.ai-conv__actions {
  display: flex;
  flex-shrink: 0;
  gap: 4px;

  .el-button + .el-button {
    margin-left: 0;
  }
}

@media (max-width: 1199px) {
  .ai-result {
    margin-bottom: 20px;
  }

  .ai-chat__messages {
    min-height: clamp(280px, 50vh, 360px);
  }
}

@media (max-width: 768px) {
  .ai-empty__steps {
    display: none;
  }

  .ai-chat__head-title {
    font-size: 0.88rem;
  }

  /* 窄屏灵感卡改成横滑，避免空状态把对话区撑得过高 */
  .ai-empty__prompts {
    display: flex;
    overflow-x: auto;
    padding-bottom: 4px;
    scroll-snap-type: x mandatory;
  }

  .ai-idea {
    flex: 0 0 200px;
    scroll-snap-align: start;
  }

  .ai-card {
    padding: 14px;
  }

  .ai-card__head {
    flex-wrap: wrap;
  }

  .ai-card__heading {
    flex: 1 1 calc(100% - 42px);
  }

  .ai-card__status {
    margin-left: 42px;
  }

  .ai-card__note {
    display: none;
  }
}

// 桌面端：整页占满视口，仅对话列表内部滚动
@media (min-width: 1200px) {
  .ai-page {
    display: flex;
    flex-direction: column;
    height: calc(100vh - var(--header-height) - var(--player-height));
    padding-bottom: 20px;
    overflow: hidden;
  }

  .ai-page :deep(.el-row) {
    flex: 1;
    min-height: 0;
  }

  .ai-page :deep(.el-col) {
    height: 100%;
    min-height: 0;
  }

  .ai-chat,
  .ai-result,
  .ai-chat__messages {
    min-height: 0;
  }
}
</style>
