<div align="center">

<h1 align="center">music-website</h1>

<p align="center">
  <strong>Full-stack music website built with Vue + Spring Boot</strong>
</p>

<br/>

<p align="center">
  <a href="https://github.com/Yin-Hongwei/music-website/stargazers"><img alt="GitHub stars" src="https://img.shields.io/github/stars/Yin-Hongwei/music-website?style=flat-square"></a>
  <a href="https://github.com/Yin-Hongwei/music-website/network/members"><img alt="GitHub forks" src="https://img.shields.io/github/forks/Yin-Hongwei/music-website?style=flat-square"></a>
  <a href="https://github.com/Yin-Hongwei/music-website/graphs/contributors"><img alt="Contributors" src="https://img.shields.io/github/contributors/Yin-Hongwei/music-website?style=flat-square"></a>
  <a href="https://github.com/Yin-Hongwei/music-website/issues"><img alt="Issues" src="https://img.shields.io/github/issues-search/Yin-Hongwei/music-website?query=is%3Aissue&label=issues&style=flat-square"></a>
  <a href="https://github.com/Yin-Hongwei/music-website/pulls"><img alt="Pull requests" src="https://img.shields.io/github/issues-search/Yin-Hongwei/music-website?query=is%3Apr&label=pull%20requests&style=flat-square"></a>
  <a href="https://github.com/Yin-Hongwei/music-website/discussions"><img alt="Discussions" src="https://img.shields.io/github/discussions/Yin-Hongwei/music-website?style=flat-square"></a>
  <a href="https://github.com/Yin-Hongwei/music-website/blob/master/LICENSE"><img alt="License: CC BY-NC 4.0" src="https://img.shields.io/badge/license-CC%20BY--NC%204.0-lightgrey?style=flat-square"></a>
</p>

<p align="center">
  <img alt="Vue 3" src="https://img.shields.io/badge/Vue_3-4FC08D?style=flat-square&logo=vuedotjs&logoColor=white">
  <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-3178C6?style=flat-square&logo=typescript&logoColor=white">
  <img alt="Pinia" src="https://img.shields.io/badge/Pinia-FFD859?style=flat-square&logo=pinia&logoColor=black">
  <img alt="Element Plus" src="https://img.shields.io/badge/Element_Plus-409EFF?style=flat-square&logo=element&logoColor=white">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white">
  <img alt="MyBatis" src="https://img.shields.io/badge/MyBatis-red?style=flat-square">
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white">
  <img alt="Redis" src="https://img.shields.io/badge/Redis-DC382D?style=flat-square&logo=redis&logoColor=white">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white">
  <img alt="AI Music" src="https://img.shields.io/badge/AI_Music-8B5CF6?style=flat-square">
  <img alt="LLM" src="https://img.shields.io/badge/LLM-Ollama_%2F_OpenAI-000000?style=flat-square">
  <img alt="ACE-Step" src="https://img.shields.io/badge/ACE--Step_1.5-FF6B6B?style=flat-square">
</p>

<br/>

<p align="center">
  <a href="README.md">中文</a> · <strong>English</strong>
</p>

</div>

<br/>

## About

The client and admin panels of this music website are built with **Vue**, the server uses **Spring Boot + MyBatis**, and the database is **MySQL**. The project also ships **AI music creation**: the public **AI Workshop** writes lyrics through multi-turn chat and generates songs with ACE-Step. For implementation details, see the **[blog post](https://yin-hongwei.github.io/2019/03/04/music/)**. For local setup, see [Quick Start](#quick-start) below.

<br/>

## Project Structure

```
music-website/
├── music-client/     # Public web client (Vue 3)
├── music-manage/     # Admin panel (Vue 3)
├── music-server/     # Backend API (Spring Boot)
│   └── data/         # Local media and logs (img / song / logs)
├── deploy/           # Docker Compose orchestration (images built from each app's Dockerfile)
├── sql/              # Database initialization scripts
└── docs/             # Documentation
```

<br/>

## Preview

<b>Client screenshots</b>

![Home](./docs/assets/screenshot-20260721-161311.png)
![Playlists](./docs/assets/screenshot-20260721-160257.png)
![Artists](./docs/assets/screenshot-20260721-160319.png)
![Artists](./docs/assets/screenshot-20260721-160319.png)
![Artist detail](./docs/assets/screenshot-20260721-160525.png)
![Lyrics](./docs/assets/screenshot-20260721-160333.png)
![AI Studio](./docs/assets/screenshot-20261210-162311.png)

<br/>
<b>Admin screenshots</b>
<table>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160704.png" width="100%" alt="Admin home"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160715.png" width="100%" alt="User management"/></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160724.png" width="100%" alt="Song management"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160802.png" width="100%" alt="Singer management"/></td>
  </tr>
</table>

<br/>

## Features

| Module        | Capabilities                                                                 |
| ------------- | ---------------------------------------------------------------------------- |
| **Users**     | Sign in / sign up, profile editing, personal center (favorited songs/sheets) |
| **Discovery** | Banner & popular song sheets, singers, song/sheet search                     |
| **Social**    | Comments on songs and song sheets                                            |
| **Player**    | Playback control, seek, volume, synced lyrics, download                      |
| **AI Workshop** | Multi-turn lyric writing, style settings (duration/genre/voice/timbre), AI composition, preview & download, generation history |
| **AI Square** | Browse public works, filter by type, stream in place                         |
| **Admin**     | Banner, user, song, singer, song sheet, comment, and AI work review          |

<br/>

## Tech Stack

| Layer        | Technologies                                                                                     |
| ------------ | ------------------------------------------------------------------------------------------------ |
| **Backend**  | Spring Boot · MyBatis · Redis · Local media storage (`music-server/data`)                        |
| **Frontend** | Vue 3 · TypeScript · Vue Router · Pinia · Axios · Element Plus (client) / Naive UI (admin)       |
| **AI**       | Ollama or any OpenAI-compatible LLM (chat/lyrics) · ACE-Step 1.5 (audio generation, self-hosted) |
| **Deploy**   | Docker · Docker Compose                                                                          |

<br/>

## Development Environment

| Tool                   | Version                                                                                                                        |
| ---------------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| JDK                    | 21+ (e.g. Temurin 21)                                                                                                            |
| Maven                  | 3.6+                                                                                                                           |
| MySQL                  | 8.0+                                                                                                                           |
| Redis                  | 5.0.8+, or [run Redis with Docker](<https://nanshaws.github.io/docker/docker启动redis(完美过程).html>)                         |
| Node.js                | 16+                                                                                                                            |
| AI services (optional) | Chat: Ollama or any OpenAI-compatible LLM (cloud API works too); audio: self-hosted ACE-Step 1.5 (needs Python 3.11–3.12 + uv) |
| IDE                    | IntelliJ IDEA / VS Code                                                                                                        |

<br/>

## Quick Start

### 1. Clone the repository

```bash
git clone git@github.com:Yin-Hongwei/music-website.git
cd music-website
```

### 2. Download media assets

Download songs and images:

- Link: https://pan.quark.cn/s/f64a22313775
- Extraction code: `21p9`

Place the `data` folder from the cloud drive under `music-server` so you have:

```
music-server/data/img/
music-server/data/song/
```

> **Note:** Keep the paths above. Local logs are written to `music-server/data/logs/` by default.

<p align="left">
  <img src="./docs/assets/screenshot-20260721-162029.png" height="200px" alt="Asset directory structure"/>
</p>

### 3. Configure the database

1. Create a database in MySQL and import `sql/yin_music.sql`
2. The backend connects to `localhost:3306/yin_music` as `root/123456` by default (the `dev` profile is active by default; see `application.properties`). If your local credentials differ, override `spring.datasource.username` / `spring.datasource.password` in `music-server/.local/application-local.properties` (template: the `.example` file in the same directory). Do not edit `application-dev.properties`.

### 4. Start services

Start each service in the following order (you can use separate terminal windows):

| Service                 | Directory      | Command                                                         |
| ----------------------- | -------------- | --------------------------------------------------------------- |
| **Redis**               | —              | `redis-server`                                                  |
| **Backend API**         | `music-server` | `mvn clean spring-boot:run`                                     |
| **Web client**          | `music-client` | `npm install && npm run serve`                                  |
| **Admin panel**         | `music-manage` | `npm install && npm run serve`                                  |
| **Ollama** (optional)   | —              | `ollama serve`                                                  |
| **ACE-Step** (optional) | repo root      | `nohup scripts/start-ace-step.sh > /tmp/acestep-api.log 2>&1 &` |

<details>
<summary><b>Backend startup commands</b></summary>

```bash
# This repo does not ship a working Maven Wrapper; install Maven 3.6+ first
mvn clean spring-boot:run
```

</details>

<details>
<summary><b>Redis installation references</b></summary>

- Download: https://redis.io/
- Mac install example: https://www.jianshu.com/p/ce27d9ab4f8c

</details>

After startup: client at `http://localhost:8080`, admin at `8080` by default too (vue-cli automatically picks the next free port if it is taken—check the terminal output), API at `http://localhost:8888`.

<br/>

### 5. Configure AI Music Services (optional)

The AI workshop needs a chat/lyrics LLM and an audio generation service. Without them, every other feature still starts normally.

**Chat / lyrics (pick one)**

- Cloud: any OpenAI-compatible service (e.g. DeepSeek); nothing to install locally, just set `api-key`
- Local: [Ollama](https://ollama.com) — `ollama pull <model>` then `ollama serve`

**Audio generation (not bundled; a self-hosted ACE-Step instance is required)**

Requires Python 3.11–3.12 and [uv](https://docs.astral.sh/uv/). The example installs to `~/ACE-Step-1.5`; any directory works:

```bash
git clone https://github.com/ACE-Music/ACE-Step-1.5.git ~/ACE-Step-1.5
cd ~/ACE-Step-1.5 && uv sync
```

Start it from the repo root (models download automatically on first run; the first generation request lazy-loads them in about 1 minute, and generation itself takes several minutes — a 10-second clip took about 4 minutes in testing):

```bash
nohup scripts/start-ace-step.sh > /tmp/acestep-api.log 2>&1 &
```

The script looks for `~/ACE-Step-1.5` by default; install elsewhere and set `ACESTEP_DIR=<install dir>`.

**Configuration**

```bash
cp music-server/.local/application-local.properties.example music-server/.local/application-local.properties
```

```properties
# DeepSeek official API + local ACE-Step (template default example)
app.ai.llm.protocol=openai
app.ai.llm.base-url=https://api.deepseek.com
app.ai.llm.model=deepseek-chat
app.ai.llm.api-key=sk-...
app.ai.music.base-url=http://127.0.0.1:8001
```

For a local Ollama, set `protocol=ollama`, `base-url=http://127.0.0.1:11434` and `model=<model name>`; no `api-key` needed. `APP_AI_*` environment variables take precedence over the file.

<br/>

## FAQ

| Symptom                      | Solution                                                                                                      |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------- |
| Images or music fail to load | Ensure assets are in `music-server/data/img` and `music-server/data/song`, and start the backend from `music-server` |
| Music won't play             | Asset files may be corrupted—re-download from the cloud drive and replace them                                |

<br/>

## Docker Deployment

> You can skip this section for local development. It is intended for Linux server deployment.

Image definitions live in each app directory (`Dockerfile` under `music-server` / `music-client` / `music-manage`); `deploy/docker-compose.yml` handles orchestration only.

```bash
cd deploy
docker compose up --build
```

After startup:

| Service | URL                   |
| ------- | --------------------- |
| Client  | http://localhost:8080 |
| Admin   | http://localhost:8081 |
| API     | http://localhost:8888 |

Optional environment variables: `MYSQL_ROOT_PASSWORD`, `API_PUBLIC_URL` (backend URL baked into the frontend build at compile time; default `http://localhost:8888`).
The AI workshop is optional: provide `APP_AI_LLM_API_KEY` and `APP_AI_MUSIC_BASE_URL` in `deploy/.env` (template: `deploy/.env.example`).

<br/>

## Contributors

Thanks to everyone who has contributed code and improvements to this repository.

<a href="https://github.com/Yin-Hongwei/music-website/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Yin-Hongwei/music-website" alt="Contributors" />
</a>

<br/>

## Sponsorship

If this project has been helpful to you, feel free to buy me a coffee.

<img src="./docs/assets/sponsor-qr.png" height="300px" alt="WeChat sponsorship QR code"/>

<br/>

## Contact

**1. Email: [yinhongwei96@126.com](mailto:yinhongwei96@126.com)**

**2. WeChat Official Account**

<img src="./docs/assets/wechat-official-account-qr.png" alt="WeChat Official Account YinHongwei"/>

<br/>

## Git History

<a href="https://star-history.dera.page/#Yin-Hongwei/music-website&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://star-history.dera.page/svg?repos=Yin-Hongwei/music-website&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://star-history.dera.page/svg?repos=Yin-Hongwei/music-website&type=Date" />
    <img alt="Star History Chart" src="https://star-history.dera.page/svg?repos=Yin-Hongwei/music-website&type=Date" />
  </picture>
</a>

<br/>

## License

This project is licensed under the [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/) license. **Commercial use is not permitted.**

Copyright (c) 2018 Yin-Hongwei
