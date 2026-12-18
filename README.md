# clothing-store

> 用 Web、Spring Boot 后端和 Android 客户端跑通扫码登录的三端工程，认证与会话口径按生产标准设计。

## 📋 目录

- [项目简介](#项目简介)
- [界面预览](#界面预览)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [部署指南](#部署指南)
- [常见问题](#常见问题)

## 项目简介

浏览器打开登录页生成二维码，已登录的 Android 用户扫码并在手机上确认，浏览器随即拿到会话，页头由 `Sign in` 变成 `Hi, alice`。商品、分类、购物车、结算页是静态展示，用来承载视觉稿，不接后端。

状态机、接口、Redis 键与威胁模型见 [docs/system-design.md](docs/system-design.md)。

### 核心功能

- √ 浏览器出码，二维码有效期 180 秒，每次出码带独立浏览器凭据
- √ Android 账号密码登录，由 auth-starter 签发 access + refresh，刷新轮换与重放检测
- √ Android 扫码、确认、取消，手机端展示网页端的浏览器和 IP
- √ Web 轮询五态：等待、已扫描、已确认、已取消、已过期（浏览器实测五态均正常）
- √ Redis + Lua 原子状态迁移，兑换一次性消费；20 线程并发兑换实测只有 1 次成功
- √ Web 会话只在内存放 access token，refresh 走 HttpOnly Cookie；Android 用 Bearer
- √ 登录审计（`auth_audit_log`）、IP 维度失败封禁、出码与兑换限流
- √ Web 首页、分类、详情、购物车、扫码登录页按 Figma 还原；Android 首页、详情、结算、个人、扫码页
- 真机相机扫真实二维码（规划中：模拟器无摄像头，当前用扫描页 `Manual` 输入二维码内容走通协议链路）

2026-12-12 用 curl 走通登录 → 出码 → 扫码 → 确认 → 兑换 → 刷新 → 登出，并在 Chrome 中完成真实扫码登录、刷新恢复会话与登出后回退到未登录。后端自动化测试 16 项：8 条扫码链路 + 8 条 QR 状态机。

## 界面预览

截图覆盖 Web 扫码登录页和 Android 扫码确认弹层。

### Web

| 扫码登录页 |
| ---- |
| <img src="assets/web-login.png" width="640" alt="Web 扫码登录页：二维码与等待扫码状态" /> |

### Android

| 扫码确认弹层 |
| ---- |
| <img src="assets/android-login-confirm.jpg" width="360" alt="Android 扫码确认弹层：显示网页端浏览器与 IP" /> |

## 技术栈

| 分类 | 技术 | 版本 |
| --- | --- | --- |
| 运行环境 | JDK | 17.0.21（Temurin） |
| 构建 | Maven | 3.9.8 |
| 后端框架 | Spring Boot | 3.5.16 |
| 安全 | Spring Security（auth-starter 托管） | 6.5.x（Boot BOM 管理） |
| 认证 | auth-starter（`com.example.auth:auth-web`） | 1.0.0（需本地 `mvn install`） |
| 持久层 | MyBatis-Plus | 3.5.19 |
| 数据库 | MySQL | 8.0.37 |
| 缓存 | Redis | 6.2.6 |
| 接口文档 | springdoc-openapi | 2.8.17 |
| 工具库 | Hutool | 5.8.48 |
| Web 框架 | Vue 3 + TypeScript | 3.5.47 / 6.0.3 |
| Web 构建 | Vite | 8.4.2 |
| Web 状态与路由 | Pinia / Vue Router | 4.1.0 / 5.6.1 |
| Web 请求与二维码 | Axios / qrcode | 1.22.0 / 1.5.4 |
| Android 语言与构建 | Kotlin / AGP / Gradle | 2.2.10 / 9.5.0 / 9.6.0 |
| Android UI | Jetpack Compose（BOM） | 2026.02.01 |
| Android 相机与识别 | CameraX / ML Kit barcode-scanning | 1.6.2 / 17.3.0 |
| Android 网络与存储 | Retrofit / OkHttp / DataStore | 2.11.0 / 4.12.0 / 1.1.6 |

## 项目结构

```text
clothing-store/
├── clothing-store-parent/           # 后端 Maven 聚合根，仓库根不放 pom.xml
│   ├── clothing-store-common/       # Result、ErrorCode、BizException、ClientType
│   ├── clothing-store-framework/    # 认证接入、Jackson、全局异常、OpenAPI
│   └── clothing-store-server/       # 启动类、auth 业务模块、Lua 脚本、配置
├── clothing-store-web/              # Vue 3 前台与扫码登录页（Vite 独立工程）
│   ├── public/images/               # 从 Figma 导出的图片
│   └── src/                         # 页面、组件、接口封装与路由
├── clothing-store-android/          # Kotlin + Compose 客户端（Gradle 独立工程）
│   └── app/src/main/java/com/clothingstore/app/  # 页面、网络层与扫码协议
├── assets/                          # README 界面预览截图
├── db/                              # 建表与种子脚本，手工执行
├── docs/                            # 设计文档与需求记录
└── logs/                            # 运行日志，git 忽略
```

## 环境要求

- JDK 17（`java -version` 与 `mvn -v` 都必须指向 17，当前实测 17.0.21 Temurin）
- Maven 3.9.8
- Node.js 22.22.2 / npm 10.9.7
- MySQL 8.0.37（Docker 容器 `mysql-8.0`，3306，root / 123456）
- Redis 6.2.6（Docker 容器 `redis-6.2.6`，6379，无密码）
- Android SDK Platform 36（含 36.1 minor），模拟器或真机
- 本机 Docker Desktop 已启动，MySQL 与 Redis 以容器运行
- auth-starter 1.0.0 已 `mvn install` 到本地 Maven 仓库

## 快速开始

### 后端

```bash
# 1. 进入 auth-starter 工程（首次或 starter 更新后执行）
cd D:/MyProducts/auth-starter
# 2. 跳过测试安装，产物进本地 Maven 仓库
mvn install -Dmaven.test.skip=true
# 3. 回到本工程根目录
cd D:/MyProducts/clothing-store
# 4. 复制业务建表脚本到 MySQL 容器
docker cp db/01-schema.sql mysql-8.0:/tmp/01-schema.sql
# 5. 复制种子脚本到容器
docker cp db/02-seed.sql mysql-8.0:/tmp/02-seed.sql
# 6. 复制认证建表脚本到容器
docker cp db/03-auth-schema.sql mysql-8.0:/tmp/03-auth-schema.sql
# 7. 导入业务表；必须指定 utf8mb4，否则中文注释会按 Windows-1252 解释成乱码
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 < /tmp/01-schema.sql"
# 8. 导入种子数据，账号 alice / Alice@123456、bob / Bob@123456
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 < /tmp/02-seed.sql"
# 9. 导入认证表，重复执行会报「表已存在」
docker exec mysql-8.0 sh -c "mysql --default-character-set=utf8mb4 -uroot -p123456 clothing_store < /tmp/03-auth-schema.sql"
# 10. 进入后端聚合根打包，产物在 clothing-store-server/target/
cd clothing-store-parent
mvn clean package
# 11. 回到工程根目录准备启动
cd ..
# 12. 启动后端，监听 http://localhost:8080，日志写到 logs/clothing-store.log
java -jar clothing-store-parent/clothing-store-server/target/clothing-store-server-1.0.0.jar
# 13. 另开一个终端做健康检查：返回 200 与 OpenAPI JSON 即启动成功，接口定义也在 http://localhost:8080/swagger-ui.html
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/v3/api-docs
```

### Web

```bash
# 1. 进入 Web 工程
cd clothing-store-web
# 2. 按 package-lock.json 安装依赖
npm install
# 3. 启动开发服务器，浏览器访问 http://localhost:5173；Vite 把 /api 代理到 8080，Cookie 同源
npm run dev
# 4. 编译生产包到 clothing-store-web/dist/，由 Nginx 托管
npm run build
```

### Android

以下命令在仓库根目录用 PowerShell 执行：

```powershell
# 1. 进入 Android 工程
cd clothing-store-android
# 2. 用仓库自带的 Gradle 9.6.0 wrapper 打包 debug APK，产物在 app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat :app:assembleDebug
# 3. 安装到当前设备；连接多台设备时追加 -s <序列号>
& "D:\Android\Sdk\platform-tools\adb.exe" install -r "clothing-store-android\app\build\outputs\apk\debug\app-debug.apk"
# 4. 查看已连接设备的序列号
& "D:\Android\Sdk\platform-tools\adb.exe" devices
# 5. 换网络或换电脑时覆盖接口地址；模拟器访问宿主机可传 http://10.0.2.2:8080/
.\gradlew.bat :app:assembleDebug -PapiBaseUrl=http://192.168.1.20:8080/
```

默认接口地址写死为开发机局域网 IP `http://192.168.0.150:8080/`，手机和模拟器都可直连。

debug 变体放行明文 HTTP，release 不允许。安装报 `INSTALL_FAILED_USER_RESTRICTED` 时，在开发者选项打开「USB 调试（安全设置）」后重试。

### 走一遍扫码登录

1. 浏览器打开 `http://localhost:5173/login`，页面生成二维码。
2. Android 用 `alice / Alice@123456` 登录（debug 包已预填这两个字段），点首页右上角扫码图标。
3. 模拟器用 `Manual` 粘贴 `http://localhost:5173/login?qr=...`，真机直接扫屏幕。
4. 手机弹层确认，浏览器在 1～2 秒内跳到首页并显示 `Hi, alice`。

## 配置说明

| 配置项 | 说明 | 默认值 |
| --- | --- | --- |
| `app.auth.secret` / 环境变量 `AUTH_SECRET` | JWT 签名密钥，至少 32 字节，生产必须替换 | `clothing-store-dev-only-secret-key-32bytes-min` |
| `app.auth.clients.app.path` | Android 认证与业务路径前缀 | `/api/app/auth` |
| `app.auth.clients.web.path` | Web 认证路径前缀，refresh Cookie 的 Path 也取它 | `/api/web/auth` |
| `app.auth.clients.*.access-ttl` | access token 有效期，上限 30 分钟 | `15m` |
| `app.auth.clients.*.refresh-absolute-ttl` | refresh token 绝对有效期 | `7d` |
| `app.auth.cookie.secure` | 固定为 true，配 false 启动失败；开发走 `localhost` | `true` |
| `app.auth.captcha.enabled` | 滑块总开关，关闭后登录不再要求票据 | `false` |
| `app.auth.permit-paths` | 额外放行路径 | `/api/auth/qr/**` |
| `app.qr.web-base-url` / 环境变量 `WEB_BASE_URL` | 二维码内容里的 Web 地址 | `http://localhost:5173` |
| `app.qr.ttl-seconds` | 二维码会话有效期 | `180` |
| `app.qr.confirm-ttl-seconds` | 确认后留给浏览器兑换的时间 | `60` |
| `app.qr.poll-interval-ms` | 前端轮询间隔 | `1200` |
| `spring.datasource.url` | MySQL 连接 | `jdbc:mysql://localhost:3306/clothing_store` |
| `spring.data.redis.host` / `port` | Redis 连接 | `localhost` / `6379` |
| Gradle 属性 `apiBaseUrl` | Android 接口地址，默认取开发机局域网 IP | `http://192.168.0.150:8080/` |

## 部署指南

1. 后端 `mvn clean package` 后取 `clothing-store-server/target/clothing-store-server-1.0.0.jar`，注入 `AUTH_SECRET`、`WEB_BASE_URL` 启动；`app.auth.cookie.secure` 固定 true，生产必须 HTTPS。
2. Web `npm run build`，产物在 `clothing-store-web/dist/`，由 Nginx 托管。
3. Nginx 同域提供 SPA 静态文件，`/api` 反代到后端 8080，全站 HTTPS。后端已开启 `server.forward-headers-strategy=framework`，代理后仍能取到真实 IP。
4. 后端无状态，多实例共享 MySQL 与 Redis，不需要会话粘滞；多实例必须给每个实例注入唯一的 `app.auth.worker-id` 与 `app.auth.datacenter-id`，否则雪花主键会冲突。
5. 生产通过 `springdoc.api-docs.enabled=false` 与 `springdoc.swagger-ui.enabled=false` 关闭接口文档。
6. Android 用 `./gradlew :app:assembleRelease -PapiBaseUrl=https://你的域名/` 打包，release 只允许 HTTPS。

## 常见问题

**Q: 手机或模拟器提示 Cannot reach the server？**
A: 默认地址是开发机局域网 IP，手机需与电脑在同一 Wi-Fi，且 Windows 防火墙放行 Java 的 8080 入站；模拟器用默认地址即可，若改成了 `localhost` 则要换回局域网 IP 或 `10.0.2.2`。确认后端监听 8080 且打包时没有覆盖成旧 IP。

**Q: 电脑换了网络，IP 变了怎么办？**
A: 重新打包并覆盖地址：`./gradlew :app:assembleDebug -PapiBaseUrl=http://<新的电脑IP>:8080/`。

**Q: 扫描页是黑的 / 没有摄像头？**
A: 模拟器默认没有可用摄像头。用扫描页右上角的 `Manual` 粘贴二维码内容；真机需要授予相机权限。

**Q: 网页扫码后没有反应？**
A: 检查浏览器是否停留在 `/login` 且页面可见，轮询在标签页隐藏时会暂停；同时确认手机点的是「Confirm」而不是「Cancel」。

**Q: 为什么不用 Knife4j？**
A: `backend-stack` 指定的 `com.baizhukui:knife4j` 在 Maven Central 查不到，改用官方 `springdoc-openapi` 2.8.17。本地接口定义见后端启动步骤里的 `/v3/api-docs` 与 `/swagger-ui.html`。

**Q: Web 端刷新页面为什么还保持登录？**
A: access token 只放内存，刷新后丢失；前端启动时用 HttpOnly 的 `__Secure-co_rt_web` Cookie 调 `/api/web/auth/refresh` 换新 access token。Cookie 的 Path 是 `/api/web/auth`，只有刷新和登出请求会带上它，JS 读不到。

**Q: 连续输错密码为什么没有锁定账号？**
A: 这是 auth-starter 的取舍：账号维度只累计失败次数并按阈值要求滑块，真正封禁看同一 IP 一小时内的失败量（60 次封 10 分钟），避免攻击者用错误密码把正常账号锁死。当前关闭滑块，所以失败只体现为计数。

**Q: 换手机或清掉 App 数据后刷新失败？**
A: body 模式刷新必须带与登录时一致的 `deviceId`（App 首次启动生成并存在 DataStore，登出不清）。清 App 数据等于换设备，starter 会按设备不一致处理，需要重新输密码登录。

**Q: 启动报 `app.auth.clients.web 未配置` 或 40108？**
A: Web 端只用于扫码兑换，`app.auth.clients.web.grants` 必须是空数组 `[]`；配了 `password` 反而会让 `/api/web/auth/login` 变成可用的密码入口。

**Q: Android 构建提示 compileSdk 36.1 不认识？**
A: 工程用 AGP 9.5.0 的 `compileSdkMinor` 支持 Android 16.1，需使用仓库自带的 Gradle 9.6.0 wrapper，不要用更低版本的 Gradle 打开。
