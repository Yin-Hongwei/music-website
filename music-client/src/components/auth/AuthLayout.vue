<template>
  <main :class="pageClass">
    <div class="login-logo">
      <svg class="icon" aria-hidden="true">
        <use xlink:href="#icon-erji"></use>
      </svg>
    </div>
    <div class="sign-column">
      <section class="sign">
        <h2 class="sign-head">{{ title }}</h2>
        <slot />
      </section>
      <p class="sign-copyright">Copyright © 2018 Yin-Hongwei</p>
    </div>
  </main>
</template>

<script lang="ts" setup>
withDefaults(
  defineProps<{
    title: string;
    pageClass?: string;
  }>(),
  {
    pageClass: "sign-page",
  },
);
</script>

<style lang="scss" scoped>
@import "@/assets/css/var.scss";
@import "@/assets/css/global.scss";

main {
  display: flex;
  align-items: stretch;
}

.sign-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 0;
  min-height: calc(100vh - var(--header-height) - var(--player-height));
  padding: 60px 24px 0;
  box-sizing: border-box;
}

.sign-copyright {
  margin: 24px 0 0;
  color: var(--muted);
  font-size: 14px;
}

.sign {
  padding: 32px 40px;
  border-radius: 24px;
  background: var(--surface);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  box-sizing: border-box;

  .sign-head {
    margin: 0 0 1rem;
    text-align: center;
    font-family: $font-display;
    font-size: 1.5rem;
    font-weight: 600;
    letter-spacing: -0.02em;
    color: var(--foreground);
    line-height: 1.2;
  }

  .sign-btn:deep(.el-form-item__content) {
    @include layout(space-between);
    gap: 12px;

    button {
      flex: 1;
    }
  }
}

.login-logo {
  background-color: $color-blue-light;
  height: calc(100vh - var(--header-height) - var(--player-height));
  width: 50vw;
  overflow: hidden;
  @include layout(center, center);

  .icon {
    @include icon(36rem, $color-blue-dark);
    transform: rotate(-30deg);
  }
}

@media screen and (max-width: $sm) {
  main {
    flex-direction: column;
  }

  .login-logo {
    width: 100vw;
  }

  .sign-column {
    display: block;
    min-height: 0;
    padding: 0;
  }

  .sign {
    width: 84vw;
    max-width: 28rem;
    position: relative;
    margin: -78vh auto 0;
    padding: 24px 20px;
    border-radius: 20px;
  }

  .sign-copyright {
    margin: 16px 0 0;
    padding: 0 0 calc(var(--player-height) + 16px);
    text-align: center;
  }
}

@media screen and (min-width: $sm) {
  .sign {
    width: min(400px, 36vw);
  }

  .forgot-password-page .sign {
    width: min(440px, 40vw);
  }
}
</style>
