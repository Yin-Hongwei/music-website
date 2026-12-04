<div align="center">

<h1 align="center">music-website</h1>

<p align="center">
  <strong>基于 Vue 3 + Spring Boot 的全栈音乐网站 · 学习交流</strong>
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
  <strong>中文</strong> · <a href="README.en.md">English</a>
</p>

</div>

<br/>

## 项目说明

本音乐网站的客户端和管理端使用 **Vue** 框架来实现，服务端使用 **Spring Boot + MyBatis** 来实现，数据库使用了 **MySQL**。实现思路可参考 **[博客文章](https://yin-hongwei.github.io/2019/03/04/music/)**。本地启动步骤见下方 [快速开始](#快速开始)。

<br/>

## 项目结构

```
music-website/
├── music-client/     # 前台 Web 客户端（Vue 3）
├── music-manage/     # 后台管理端（Vue 3）
├── music-server/     # 后端 API（Spring Boot）
│   └── data/         # 本地媒体与日志（img / song / logs）
├── deploy/           # Docker Compose 编排（镜像由各应用 Dockerfile 构建）
├── sql/              # 数据库初始化脚本
└── docs/             # 文档
```

<br/>

## 项目预览

<b>前台截图</b>
<table>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-161311.png" width="100%" alt="前台首页"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160603.png" width="100%" alt="歌单列表"/></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160257.png" width="100%" alt="歌手详情"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160319.png" width="100%" alt="播放器"/></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160333.png" width="100%" alt="歌词页"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160525.png" width="100%" alt="搜索页"/></td>
  </tr>
</table>

<br/>
<b>后台截图</b>
<table>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160704.png" width="100%" alt="后台首页"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160715.png" width="100%" alt="用户管理"/></td>
  </tr>
  <tr>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160724.png" width="100%" alt="歌曲管理"/></td>
    <td width="50%" align="center"><img src="./docs/assets/screenshot-20260721-160802.png" width="100%" alt="歌手管理"/></td>
  </tr>
</table>

<br/>

## 项目主要功能

| 模块         | 能力                                           |
| ------------ | ---------------------------------------------- |
| **用户**     | 登录注册、资料编辑、个人中心                   |
| **发现**     | 歌单推荐、歌单与歌手展示、歌曲/歌单搜索        |
| **互动**     | 歌单与歌曲评论、收藏                           |
| **播放器**   | 播放、暂停、进度拖动、音量控制、歌词同步、下载 |
| **管理后台** | Banner、用户、歌曲、歌手、歌单、评论管理       |

<br/>

## 技术栈

| 层级     | 技术                                                                                         |
| -------- | -------------------------------------------------------------------------------------------- |
| **后端** | Spring Boot · MyBatis · Redis · 本地媒体存储（`music-server/data`）                          |
| **前端** | Vue 3 · TypeScript · Vue Router · Pinia · Axios · Element Plus（客户端）/ Naive UI（管理端） |
| **部署** | Docker · Docker Compose                                                                      |

<br/>

## 开发环境

| 环境    | 版本                                                                                                   |
| ------- | ------------------------------------------------------------------------------------------------------ |
| JDK     | 8+（如 jdk-8u141）                                                                                     |
| MySQL   | 8.0+                                                                                                   |
| Redis   | 5.0.8+，或使用 [Docker 启动 Redis](<https://nanshaws.github.io/docker/docker启动redis(完美过程).html>) |
| Node.js | 16+                                                                                                    |
| IDE     | IntelliJ IDEA / VS Code                                                                                |

<br/>

## 快速开始

### 1. 克隆仓库

```bash
git clone git@github.com:Yin-Hongwei/music-website.git
cd music-website
```

### 2. 下载媒体资源

下载歌曲与图片资源：

- 链接：https://pan.quark.cn/s/f64a22313775
- 提取码：`21p9`

将网盘中的 `data` 文件夹放到 `music-server` 下，得到：

```
music-server/data/img/
music-server/data/song/
```

> **注意：** 请保持上述路径；本地日志默认写入 `music-server/data/logs/`。

<p align="left">
  <img src="./docs/assets/screenshot-20260721-162029.png" height="200px" alt="资源目录结构"/>
</p>

### 3. 配置数据库

1. 在 MySQL 中创建数据库，并导入 `sql/yin_music.sql`
2. 编辑 `music-server/src/main/resources/application-dev.properties`，修改 `spring.datasource.username` 与 `spring.datasource.password`（默认激活 `dev` profile，见 `application.properties`）

### 4. 启动服务

按以下顺序启动各服务（可开多个终端窗口）：

| 服务           | 目录           | 命令                                                      |
| -------------- | -------------- | --------------------------------------------------------- |
| **后端 API**   | `music-server` | `./mvnw clean spring-boot:run`（Windows 使用 `mvnw.cmd`） |
| **Redis**      | —              | `redis-server`                                            |
| **前台客户端** | `music-client` | `npm install && npm run serve`                            |
| **管理后台**   | `music-manage` | `npm install && npm run serve`                            |

<details>
<summary><b>后端启动命令详情</b></summary>

```bash
# macOS / Linux（推荐，使用项目自带 Maven Wrapper）
./mvnw clean spring-boot:run

# Windows（推荐）
mvnw.cmd clean spring-boot:run

# 备选：本机已安装 Maven 时
mvn clean spring-boot:run
```

</details>

<details>
<summary><b>Redis 安装参考</b></summary>

- 下载：https://redis.io/
- Mac 安装示例：https://www.jianshu.com/p/ce27d9ab4f8c

</details>

<br/>

### 5. 配置 AI 音乐服务（可选）

AI 工坊依赖「对话/作词（LLM）」与「音频生成」两个外部服务。相关参数统一由 `app.ai.*` 注入，
代码里不写死模型名、服务地址或凭据；换模型 / 换服务商只需改配置或设环境变量，不必改代码重新打包。

对话服务支持两种协议，由 `app.ai.llm.protocol` 切换：

- `openai`（默认）：调用 `/chat/completions`，DeepSeek 官方 API 使用该协议，必须配置 API Key
- `ollama`：调用 `/api/chat`，无需 API Key

**本地开发**从 `music-server/.local/application-local.properties` 读取配置（dev 启动时自动加载），首次使用可复制模板：

```bash
cp music-server/.local/application-local.properties.example music-server/.local/application-local.properties
# 编辑该文件，填入你的服务地址、模型名与凭据
cd music-server && ./mvnw spring-boot:run
```

```properties
# music-server/.local/application-local.properties（DeepSeek 示例）
app.ai.llm.protocol=openai
app.ai.llm.base-url=https://api.deepseek.com
app.ai.llm.model=deepseek-chat
app.ai.llm.api-key=sk-...
app.ai.llm.unload-on-generate=false
app.ai.music.base-url=<你的音频生成服务地址>
```

也可以直接设 `APP_AI_*` 环境变量，优先级高于配置文件。

**生产 / Docker 部署**：`prod` profile 默认连接 DeepSeek 官方 API，API Key 必须通过环境变量提供：

```bash
APP_AI_LLM_API_KEY=sk-...          # 必填；缺失时接口返回明确的「未配置」错误
# 以下为 prod 默认值，可按需覆盖
APP_AI_LLM_PROTOCOL=openai
APP_AI_LLM_BASE_URL=https://api.deepseek.com
APP_AI_LLM_MODEL=deepseek-chat
```

> Ollama 专有的 `keep_alive` 与 `/api/generate` 卸载模型请求只在 `protocol=ollama` 时发送，
> 切到 OpenAI 协议不会调用这些接口。

| 环境变量                          | 对应配置                            | 说明                                        | 本地值来源              | prod 默认值   |
| --------------------------------- | ----------------------------------- | ------------------------------------------- | ----------------------- | ------------- |
| `APP_AI_LLM_PROTOCOL`             | `app.ai.llm.protocol`               | `ollama`（`/api/chat`）或 `openai`（`/chat/completions`） | 本地配置 / 环境变量     | `openai`      |
| `APP_AI_LLM_MODEL`                | `app.ai.llm.model`                  | 对话模型名（含标签），**必填**              | 本地配置 / 环境变量     | `deepseek-chat` |
| `APP_AI_LLM_BASE_URL`             | `app.ai.llm.base-url`               | 对话服务根地址                              | 本地配置 / 环境变量     | `https://api.deepseek.com` |
| `APP_AI_LLM_API_KEY`              | `app.ai.llm.api-key`                | Bearer 凭据；`openai` 协议必填，Ollama 本地服务留空 | 本地配置 / 环境变量     | 无，必须显式设置 |
| `APP_AI_LLM_KEEP_ALIVE`           | `app.ai.llm.keep-alive`             | 模型驻留时长（仅 Ollama 协议）              | `10m` / 环境变量        | `10m`         |
| `APP_AI_LLM_UNLOAD_ON_GENERATE`   | `app.ai.llm.unload-on-generate`     | 生成音乐前先卸载对话模型（仅 Ollama 协议，本地小显存用） | 本地配置 / 环境变量     | `false`       |
| `APP_AI_MUSIC_BASE_URL`           | `app.ai.music.base-url`             | 音频生成服务根地址                          | 本地配置 / 环境变量     | 无，必须显式设置 |
| `APP_AI_AUDIO_TTL_HOURS`          | `app.ai.audio.ttl-hours`            | 生成音频保留时长（小时）                    | `24` / 环境变量         | `24`          |
| `APP_AI_HTTP_*_TIMEOUT_SECONDS`   | `app.ai.http.*-timeout-seconds`     | 连接 / 读 / 写超时（秒）                    | `5` / `300` / `30`      | 同左          |

生产（`prod` profile / Docker 部署）由 `application-prod.properties` 提供默认值，默认连接 DeepSeek 官方 API；
API Key 没有默认值，未配置时 AI 接口会返回明确的「未配置」提示。

<br/>

## 常见问题

| 现象               | 处理方式                                                                                             |
| ------------------ | ---------------------------------------------------------------------------------------------------- |
| 图片或音乐加载失败 | 确认资源位于 `music-server/data/img` 与 `music-server/data/song`，并在 `music-server` 目录下启动后端 |
| 音乐无法播放       | 资源文件可能损坏，请从网盘重新下载并替换                                                             |

<br/>

## Docker 部署

> 本地开发可跳过本节。适用于 Linux 服务器部署。

镜像定义放在各应用目录（`music-server` / `music-client` / `music-manage` 的 `Dockerfile`），`deploy/docker-compose.yml` 只负责编排。

```bash
cd deploy
docker compose up --build
```

启动后：

| 服务   | 地址                  |
| ------ | --------------------- |
| 前台   | http://localhost:8080 |
| 管理端 | http://localhost:8081 |
| API    | http://localhost:8888 |

可选环境变量：`MYSQL_ROOT_PASSWORD`、`API_PUBLIC_URL`（前端构建时写入的后端地址，默认 `http://localhost:8888`）。
AI 工坊默认连接 DeepSeek 官方 API：在 `deploy/.env` 或环境变量中提供 `APP_AI_LLM_API_KEY`（必填），
`APP_AI_LLM_BASE_URL` / `APP_AI_LLM_MODEL` 默认分别为 `https://api.deepseek.com`、`deepseek-chat`。
音频生成服务仍需显式提供 `APP_AI_MUSIC_BASE_URL`。若容器要连宿主机上的本地 Ollama，设
`APP_AI_LLM_PROTOCOL=ollama`、`APP_AI_LLM_BASE_URL=http://host.docker.internal:<Ollama 端口>` 等，端口按实际监听值填写。
`APP_AI_LLM_API_KEY` 等其余项见上文「配置 AI 音乐服务」。

<br/>

## 贡献者

感谢所有为本仓库提交过代码与改进建议的贡献者。

<a href="https://github.com/Yin-Hongwei/music-website/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=Yin-Hongwei/music-website" alt="Contributors" />
</a>

<br/>

## 赞助

如果此项目对你确实有帮助，欢迎给我打赏一杯咖啡～

<img src="./docs/assets/sponsor-qr.png" height="300px" alt="微信打赏二维码"/>

<br/>

## 联系方式

**1、邮箱📮：[yinhongwei96@126.com](mailto:yinhongwei96@126.com)**

**2、微信公众号**

<img src="./docs/assets/wechat-official-account-qr.png" alt="微信公众号 YinHongwei"/>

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
