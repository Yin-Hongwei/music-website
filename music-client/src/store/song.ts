import { defineStore } from "pinia";

export const PLAY_MODE_LIST_LOOP = "listLoop";
export const PLAY_MODE_SINGLE_LOOP = "singleLoop";
export const PLAY_MODE_SHUFFLE = "shuffle";

export type PlayMode =
  | typeof PLAY_MODE_LIST_LOOP
  | typeof PLAY_MODE_SINGLE_LOOP
  | typeof PLAY_MODE_SHUFFLE;

export const useSongStore = defineStore("song", {
  state: () => ({
    songId: "" as string | number,
    songTitle: "",
    songUrl: "",
    songPic: "/img/songPic/tubiao.jpg",
    singerName: "",
    lyric: "",
    isPlay: false,
    playSource: "song" as "song" | "ai",
    volume: 0,
    duration: 0,
    curTime: 0,
    changeTime: 0,
    autoNext: true,
    playMode: PLAY_MODE_LIST_LOOP as PlayMode,
    currentPlayList: [] as any[],
    songDetails: null as any,
    currentPlayIndex: -1,
  }),
  actions: {
    setSongId(songId: string | number) {
      this.songId = songId;
    },
    setSongTitle(songTitle: string) {
      this.songTitle = songTitle;
    },
    setSongUrl(songUrl: string) {
      this.songUrl = songUrl;
    },
    setSongPic(songPic: string) {
      this.songPic = songPic;
    },
    setSingerName(singerName: string) {
      this.singerName = singerName;
    },
    setAutoNext(autoNext: boolean) {
      this.autoNext = autoNext;
    },
    setPlayMode(playMode: PlayMode) {
      this.playMode = playMode;
    },
    setLyric(lyric: any) {
      this.lyric = lyric;
    },
    setIsPlay(isPlay: boolean) {
      this.isPlay = isPlay;
    },
    setPlaySource(playSource: "song" | "ai") {
      this.playSource = playSource;
    },
    setVolume(volume: number) {
      this.volume = volume;
    },
    setDuration(duration: number) {
      this.duration = duration;
    },
    setCurTime(curTime: number) {
      this.curTime = curTime;
    },
    setChangeTime(changeTime: number) {
      this.changeTime = changeTime;
    },
    setCurrentPlayList(currentPlayList: any[]) {
      this.currentPlayList = currentPlayList;
    },
    setSongDetails(songDetails: any) {
      this.songDetails = songDetails;
    },
    setCurrentPlayIndex(currentPlayIndex: number) {
      this.currentPlayIndex = currentPlayIndex;
    },
    playMusic({
      id,
      url,
      pic,
      index,
      songTitle,
      singerName,
      lyric,
      currentSongList,
      duration,
      source = "song",
    }: {
      id: string | number;
      url: string;
      pic: string;
      index: number;
      songTitle: string;
      singerName: string;
      lyric: any;
      currentSongList: any[];
      duration?: number | null;
      source?: "song" | "ai";
    }) {
      this.setSongId(id);
      this.setSongUrl(url);
      this.setSongPic(pic);
      this.setPlaySource(source);
      this.setCurrentPlayIndex(index);
      this.setSongTitle(songTitle);
      this.setSingerName(singerName);
      this.setLyric(lyric);
      this.setCurrentPlayList(currentSongList);
      const seconds = Number(duration);
      this.setDuration(Number.isFinite(seconds) && seconds > 0 ? seconds : 0);
      this.setCurTime(0);
      this.setChangeTime(0);
    },
  },
});
