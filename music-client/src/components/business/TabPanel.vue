<template>
  <section class="tab-panel">
    <header class="tab-panel__header">
      <div class="tab-panel__heading">
        <h2 class="tab-panel__title">{{ title }}</h2>
        <span class="tab-panel__count">共 {{ count }} {{ unit }}</span>
      </div>
      <el-button v-if="actionText" class="tab-panel__action" round @click="emit('action')">
        {{ actionText }}
        <ArrowUpRight class="tab-panel__action-icon" />
      </el-button>
    </header>

    <div v-if="empty" class="tab-panel__empty">
      <span class="tab-panel__empty-icon" aria-hidden="true">
        <component :is="emptyIcon" :size="26" :stroke-width="1.6" />
      </span>
      <h3 class="tab-panel__empty-title">{{ emptyTitle }}</h3>
      <p v-if="emptyDescription" class="tab-panel__empty-desc">{{ emptyDescription }}</p>
    </div>
    <div v-else class="tab-panel__body">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from "vue";
import type { Component } from "vue";
import { ArrowUpRight, Disc3, Inbox, ListMusic, Sparkles } from "@lucide/vue";

const props = withDefaults(
  defineProps<{
    title: string;
    count?: number;
    unit?: string;
    empty?: boolean;
    emptyTitle?: string;
    emptyDescription?: string;
    actionText?: string;
    icon?: string;
  }>(),
  {
    count: 0,
    unit: "首",
    empty: false,
    emptyTitle: "这里还是空的",
    emptyDescription: "",
    actionText: "",
    icon: "inbox",
  },
);

const emit = defineEmits<{
  (e: "action"): void;
}>();

const iconMap: Record<string, Component> = {
  music: Disc3,
  playlist: ListMusic,
  sparkles: Sparkles,
  inbox: Inbox,
};

const emptyIcon = computed(() => iconMap[props.icon] || Inbox);
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";

.tab-panel {
  padding: 24px;
  border-radius: 24px;
  background: var(--surface);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
}

.tab-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.tab-panel__heading {
  display: flex;
  align-items: baseline;
  gap: 10px;
  min-width: 0;
}

.tab-panel__title {
  margin: 0;
  font-size: 1.0625rem;
  font-weight: 600;
  letter-spacing: -0.01em;
  color: var(--foreground);
  line-height: 1.3;
}

.tab-panel__count {
  flex-shrink: 0;
  font-size: 0.8125rem;
  color: var(--muted);
}

.tab-panel__action {
  flex-shrink: 0;
  background: var(--surface-secondary);
  border-color: transparent;
  color: var(--foreground);

  &:hover,
  &:focus {
    background: var(--surface-tertiary);
    border-color: transparent;
    color: var(--foreground);
  }
}

.tab-panel__action-icon {
  width: 15px;
  height: 15px;
  margin-left: 6px;
}

.tab-panel__body {
  margin-top: 20px;
}

.tab-panel__empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 228px;
  margin-top: 20px;
  text-align: center;
}

.tab-panel__empty-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--surface-secondary);
  color: var(--muted);
}

.tab-panel__empty-title {
  margin: 18px 0 0;
  font-size: 1rem;
  font-weight: 600;
  color: var(--foreground);
}

.tab-panel__empty-desc {
  margin: 8px 0 0;
  max-width: 22rem;
  font-size: 0.875rem;
  line-height: 1.55;
  color: var(--muted);
}

@media screen and (max-width: $sm) {
  .tab-panel {
    padding: 18px 16px;
    border-radius: 20px;
  }

  .tab-panel__header {
    gap: 10px;
  }

  .tab-panel__heading {
    flex-direction: column;
    gap: 2px;
  }

  .tab-panel__action {
    padding-left: 12px;
    padding-right: 12px;
  }

  .tab-panel__empty {
    min-height: 196px;
  }
}
</style>
