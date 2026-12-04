import { defineStore } from "pinia";

interface ConfigureState {
  token: boolean;
  showAside: boolean;
  showSongCommentDialog: boolean;
}

export const useConfigureStore = defineStore("configure", {
  state: (): ConfigureState => ({
    token: false,
    showAside: false,
    showSongCommentDialog: false,
  }),
  actions: {
    setToken(token: boolean) {
      this.token = token;
    },
    setShowAside(showAside: boolean) {
      this.showAside = showAside;
    },
    setShowSongCommentDialog(showSongCommentDialog: boolean) {
      this.showSongCommentDialog = showSongCommentDialog;
    },
  },
});
