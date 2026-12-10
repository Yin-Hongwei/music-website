<div align="center">

<h1 align="center">music-website</h1>

<p align="center">
  <strong>基于 Vue + Spring Boot 的全栈音乐网站</strong>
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
  <strong>中文</strong> · <a href="README.en.md">English</a>
</p>

</div>

<br/>

## 项目说明

本音乐网站的客户端和管理端使用 **Vue** 框架来实现，服务端使用 **Spring Boot + MyBatis** 来实现，数据库使用了 **MySQL**。项目内置 **AI 音乐创作**：前台「AI 工坊」通过多轮对话写词并调用 ACE-Step 生成歌曲。实现思路可参考 **[博客文章](https://yin-hongwei.github.io/2019/03/04/music/)**。本地启动步骤见下方 [快速开始](#快速开始)。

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

![前台首页](./docs/assets/screenshot-20260721-161311.png)
![歌单列表](./docs/assets/screenshot-20260721-160257.png)
![歌手列表](./docs/assets/screenshot-20260721-160319.png)
![歌手列表](./docs/assets/screenshot-20260721-160319.png)
![歌手详情](./docs/assets/screenshot-20260721-160525.png)
![歌词页](./docs/assets/screenshot-20260721-160333.png)
![AI工坊](./docs/assets/screenshot-20261210-162311.png)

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

| 模块         | 能力                                                         |
| ------------ | ------------------------------------------------------------ |
| **用户**     | 登录注册、资料编辑、个人中心（收藏歌曲/歌单）                |
| **发现**     | Banner 与热门歌单、歌手展示、歌曲/歌单搜索                   |
| **互动**     | 歌曲与歌单评论                                               |
| **播放器**   | 播放控制、进度拖动、音量、歌词同步、下载                     |
| **AI 工坊**  | 多轮对话作词、风格设定（时长/曲风/人声/音色）、AI 作曲、试听与下载、生成历史 |
| **AI 广场**  | 公开作品浏览、按类型筛选、在线试听                           |
| **管理后台** | Banner、用户、歌曲、歌手、歌单、评论、AI 作品审核            |

<br/>

## 技术栈

| 层级     | 技术                                                                                         |
| -------- | -------------------------------------------------------------------------------------------- |
| **后端** | Spring Boot · MyBatis · Redis · 本地媒体存储（`music-server/data`）                          |
| **前端** | Vue 3 · TypeScript · Vue Router · Pinia · Axios · Element Plus（客户端）/ Naive UI（管理端） |
| **AI**   | Ollama 或任意 OpenAI 兼容 LLM（对话/作词）· ACE-Step 1.5（音频生成，需本地自部署）           |
| **部署** | Docker · Docker Compose                                                                      |

<br/>

## 开发环境

| 环境            | 版本                                                                                                         |
| --------------- | ------------------------------------------------------------------------------------------------------------ |
| JDK             | 21+（如 Temurin 21）                                                                                           |
| Maven           | 3.6+                                                                                                         |
| MySQL           | 8.0+                                                                                                         |
| Redis           | 5.0.8+，或使用 [Docker 启动 Redis](<https://nanshaws.github.io/docker/docker启动redis(完美过程).html>)       |
| Node.js         | 16+                                                                                                          |
| AI 服务（可选） | 对话：Ollama 或任意 OpenAI 兼容 LLM（可走云端 API）；音频：ACE-Step 1.5 本地部署（需 Python 3.11–3.12 + uv） |
| IDE             | IntelliJ IDEA / VS Code                                                                                      |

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
2. 后端默认以 `root/123456` 连接 `localhost:3306/yin_music`（默认激活 `dev` profile，见 `application.properties`）。本机账号密码不同时，在 `music-server/.local/application-local.properties` 中覆盖 `spring.datasource.username` / `spring.datasource.password`（模板见同目录 `.example`），不要直接修改 `application-dev.properties`

### 4. 启动服务

按以下顺序启动各服务（可开多个终端窗口）：

| 服务                 | 目录           | 命令                                                            |
| -------------------- | -------------- | --------------------------------------------------------------- |
| **Redis**            | —              | `redis-server`                                                  |
| **后端 API**         | `music-server` | `mvn clean spring-boot:run`                                     |
| **前台客户端**       | `music-client` | `npm install && npm run serve`                                  |
| **管理后台**         | `music-manage` | `npm install && npm run serve`                                  |
| **Ollama**（可选）   | —              | `ollama serve`                                                  |
| **ACE-Step**（可选） | 仓库根目录     | `nohup scripts/start-ace-step.sh > /tmp/acestep-api.log 2>&1 &` |

<details>
<summary><b>后端启动命令详情</b></summary>

```bash
# 本仓库未内置可用的 Maven Wrapper，需先安装 Maven 3.6+
mvn clean spring-boot:run
```

</details>

<details>
<summary><b>Redis 安装参考</b></summary>

- 下载：https://redis.io/
- Mac 安装示例：https://www.jianshu.com/p/ce27d9ab4f8c

</details>

启动后访问：前台 `http://localhost:8080`，管理端默认同样为 `8080`（端口被占用时 vue-cli 会自动顺延，以终端输出为准），后端 API `http://localhost:8888`。

<br/>

### 5. 配置 AI 音乐服务（可选）

AI 工坊需要「对话/作词」与「音频生成」两个服务，不配置不影响其它功能。

**对话 / 作词（二选一）**

- 云端：任意 OpenAI 兼容服务（如 DeepSeek），本地无需安装，配置里填 `api-key` 即可
- 本地：安装 [Ollama](https://ollama.com)，`ollama pull <模型名>` 后 `ollama serve`

**音频生成（本项目不内置，必须自部署一个 ACE-Step 实例）**

需要 Python 3.11–3.12 与 [uv](https://docs.astral.sh/uv/)（示例装在 `~/ACE-Step-1.5`，可放任意目录）：

```bash
git clone https://github.com/ACE-Music/ACE-Step-1.5.git ~/ACE-Step-1.5
cd ~/ACE-Step-1.5 && uv sync
```

在仓库根目录启动（首次运行自动下载模型；首次生成请求需懒加载模型约 1 分钟，生成本身视时长与机器而定，10 秒音频实测约 4 分钟）：

```bash
nohup scripts/start-ace-step.sh > /tmp/acestep-api.log 2>&1 &
```

脚本默认从 `~/ACE-Step-1.5` 启动；装在其他目录时用 `ACESTEP_DIR=<安装目录>` 指定。

**配置**

```bash
cp music-server/.local/application-local.properties.example music-server/.local/application-local.properties
```

```properties
# 对话用 DeepSeek 官方 API + 本机 ACE-Step（模板默认示例）
app.ai.llm.protocol=openai
app.ai.llm.base-url=https://api.deepseek.com
app.ai.llm.model=deepseek-chat
app.ai.llm.api-key=sk-...
app.ai.music.base-url=http://127.0.0.1:8001
```

改用本地 Ollama 时设为 `protocol=ollama`、`base-url=http://127.0.0.1:11434`、`model=<模型名>`，无需 `api-key`。`APP_AI_*` 环境变量优先级高于该文件。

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
AI 工坊为可选功能：在 `deploy/.env` 中提供 `APP_AI_LLM_API_KEY` 与 `APP_AI_MUSIC_BASE_URL`（模板见 `deploy/.env.example`）。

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
