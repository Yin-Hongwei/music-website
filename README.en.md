<div align="center">

<h1 align="center">music-website</h1>

<p align="center">
  <strong>Full-stack music website built with Vue 3 + Spring Boot · For learning and sharing</strong>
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
</p>

<br/>

<p align="center">
  <a href="README.md">中文</a> · <strong>English</strong>
</p>

</div>

<br/>

## About

The client and admin panels of this music website are built with **Vue**, the server uses **Spring Boot + MyBatis**, and the database is **MySQL**. For implementation details, see the **[blog post](https://yin-hongwei.github.io/2019/03/04/music/)**. For local setup, see [Quick Start](#quick-start) below.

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
<table>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-161311.png" width="100%" alt="Home"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160603.png" width="100%" alt="Song sheets"/></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160257.png" width="100%" alt="Singer detail"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160319.png" width="100%" alt="Player"/></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160333.png" width="100%" alt="Lyrics"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160525.png" width="100%" alt="Search"/></td>
  </tr>
</table>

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
| **Users**     | Sign in / sign up, profile editing, personal center                          |
| **Discovery** | Song sheet recommendations, song sheets & singers, song/sheet search         |
| **Social**    | Comments on song sheets and songs, favorites                                 |
| **Player**    | Play, pause, seek, volume control, synced lyrics, download                   |
| **Admin**     | Banner, user, song, singer, song sheet, and comment management               |

<br/>

## Tech Stack

| Layer        | Technologies                                                                                          |
| ------------ | ----------------------------------------------------------------------------------------------------- |
| **Backend**  | Spring Boot · MyBatis · Redis · Local media storage (`music-server/data`)                             |
| **Frontend** | Vue 3 · TypeScript · Vue Router · Pinia · Axios · Element Plus (client) / Naive UI (admin)          |
| **Deploy**   | Docker · Docker Compose                                                                               |

<br/>

## Development Environment

| Tool    | Version                                                                                                |
| ------- | ------------------------------------------------------------------------------------------------------ |
| JDK     | 8+ (e.g. jdk-8u141)                                                                                    |
| MySQL   | 8.0+                                                                                                   |
| Redis   | 5.0.8+, or [run Redis with Docker](<https://nanshaws.github.io/docker/docker启动redis(完美过程).html>) |
| Node.js | 16+                                                                                                    |
| IDE     | IntelliJ IDEA / VS Code                                                                                |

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
2. Edit `music-server/src/main/resources/application-dev.properties` and update `spring.datasource.username` and `spring.datasource.password` (the `dev` profile is active by default; see `application.properties`)

### 4. Start services

Start each service in the following order (you can use separate terminal windows):

| Service          | Directory      | Command                                                   |
| ---------------- | -------------- | --------------------------------------------------------- |
| **Backend API**  | `music-server` | `./mvnw clean spring-boot:run` (use `mvnw.cmd` on Windows) |
| **Redis**        | —              | `redis-server`                                            |
| **Web client**   | `music-client` | `npm install && npm run serve`                            |
| **Admin panel**  | `music-manage` | `npm install && npm run serve`                            |

<details>
<summary><b>Backend startup commands</b></summary>

```bash
# macOS / Linux (recommended — uses the project's Maven Wrapper)
./mvnw clean spring-boot:run

# Windows (recommended)
mvnw.cmd clean spring-boot:run

# Alternative: if Maven is installed locally
mvn clean spring-boot:run
```

</details>

<details>
<summary><b>Redis installation references</b></summary>

- Download: https://redis.io/
- Mac install example: https://www.jianshu.com/p/ce27d9ab4f8c

</details>

<br/>

### 5. Configure AI Music Services (optional)

The AI workshop talks to two external services: a chat/lyrics LLM and an audio generator. All settings come
from `app.ai.*`; no model name, endpoint, or credential is hard-coded in Java. Override them with `APP_AI_*`
environment variables when switching models or providers.

The chat service supports two protocols, selected by `app.ai.llm.protocol`:

- `openai` (default): `/chat/completions`; DeepSeek's official API uses this protocol and requires an API key
- `ollama`: `/api/chat`, no API key

**Local development** reads `music-server/.local/application-local.properties` (loaded automatically in the dev
profile). Copy the template and fill in your values:

```bash
cp music-server/.local/application-local.properties.example music-server/.local/application-local.properties
# edit the file with your endpoints, model name and credentials
cd music-server && ./mvnw spring-boot:run
```

```properties
# music-server/.local/application-local.properties (DeepSeek example)
app.ai.llm.protocol=openai
app.ai.llm.base-url=https://api.deepseek.com
app.ai.llm.model=deepseek-chat
app.ai.llm.api-key=sk-...
app.ai.llm.unload-on-generate=false
app.ai.music.base-url=<your audio generation service URL>
```

You can also set `APP_AI_*` environment variables instead; they take precedence over the config file.

**Production / Docker** defaults to DeepSeek's official API. The API key must be supplied via environment:

```bash
APP_AI_LLM_API_KEY=sk-...          # required; a clear "not configured" error is returned when missing
# The following are prod defaults and can be overridden
APP_AI_LLM_PROTOCOL=openai
APP_AI_LLM_BASE_URL=https://api.deepseek.com
APP_AI_LLM_MODEL=deepseek-chat
```

> Ollama-specific `keep_alive` and the `/api/generate` model-unload call are only sent when `protocol=ollama`;
> they are skipped under the OpenAI protocol.

| Variable                        | Property                        | Purpose                                      | Local source            | prod default |
| ------------------------------- | ------------------------------- | -------------------------------------------- | ----------------------- | ------------ |
| `APP_AI_LLM_PROTOCOL`           | `app.ai.llm.protocol`           | `ollama` (`/api/chat`) or `openai` (`/chat/completions`) | local config / env var  | `openai`     |
| `APP_AI_LLM_MODEL`              | `app.ai.llm.model`              | Chat model name (with tag), **required**     | local config / env var  | `deepseek-chat` |
| `APP_AI_LLM_BASE_URL`           | `app.ai.llm.base-url`           | Chat service root URL                        | local config / env var  | `https://api.deepseek.com` |
| `APP_AI_LLM_API_KEY`            | `app.ai.llm.api-key`            | Bearer token; required for `openai`, empty for local Ollama | local config / env var | none, must be set |
| `APP_AI_LLM_KEEP_ALIVE`         | `app.ai.llm.keep-alive`         | Model residency duration (Ollama only)       | `10m` / env var         | `10m`        |
| `APP_AI_LLM_UNLOAD_ON_GENERATE` | `app.ai.llm.unload-on-generate` | Unload the chat model before generation (Ollama only) | local config / env var | `false`      |
| `APP_AI_MUSIC_BASE_URL`         | `app.ai.music.base-url`         | Audio generation service root URL            | local config / env var  | none, must be set |
| `APP_AI_AUDIO_TTL_HOURS`        | `app.ai.audio.ttl-hours`        | Hours to keep generated audio                | `24` / env var          | `24`         |
| `APP_AI_HTTP_*_TIMEOUT_SECONDS` | `app.ai.http.*-timeout-seconds` | Connect / read / write timeouts (seconds)    | `5` / `300` / `30`      | same         |

The `prod` profile uses the defaults in `application-prod.properties` and points to DeepSeek's official API. The API
key has no default; when it is missing, AI endpoints fail with an explicit "not configured" message.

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
The AI workshop defaults to DeepSeek's official API: provide `APP_AI_LLM_API_KEY` (required) in `deploy/.env` or the environment; `APP_AI_LLM_BASE_URL` / `APP_AI_LLM_MODEL` default to `https://api.deepseek.com` / `deepseek-chat`. The audio generator still requires `APP_AI_MUSIC_BASE_URL`. To connect the container to a local Ollama on the host, set `APP_AI_LLM_PROTOCOL=ollama` and `APP_AI_LLM_BASE_URL=http://host.docker.internal:<Ollama port>`, using the port your service actually listens on. See "Configure AI Music Services" above for other settings.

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

<a href="https://www.star-history.com/#Yin-Hongwei/music-website&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=Yin-Hongwei/music-website&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=Yin-Hongwei/music-website&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=Yin-Hongwei/music-website&type=Date" />
  </picture>
</a>

<br/>

## License

This project is licensed under the [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/) license. **Commercial use is not permitted.**

Copyright (c) 2018 Yin-Hongwei
