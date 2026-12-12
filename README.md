# clothing-store

> 一个用 Web、Spring Boot 后端和 Android 客户端验证扫码登录方案的三端工程，链路与安全口径按生产标准设计。

## 📋 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [部署指南](#部署指南)
- [API 文档](#api-文档)
- [验收结果](#验收结果)
- [常见问题](#常见问题)

## 项目简介

浏览器打开登录页生成二维码，已登录的 Android 用户扫码并在手机上确认，浏览器随即获得会话，首页页头由「Sign in」变为真实用户名。商品、分类、购物车、结算页是静态展示，用于承载视觉稿，不接后端。

设计文档见 [docs/system-design.md](docs/system-design.md)，包含状态机、接口、Redis 键、威胁模型与偏离裁决。

### 核心功能

- [x] 浏览器出码，二维码带 180 秒有效期与独立浏览器凭据
- [x] Android 账号密码登录，由 auth-starter 签发 access + refresh，刷新轮换与重放检测
- [x] Android 扫码、确认、取消，手机端展示网页端浏览器与 IP
- [x] Web 轮询五态：等待、已扫描、已确认、已取消、已过期
- [x] Redis + Lua 原子状态迁移，兑换一次性消费，并发只有一个成功
- [x] Web 会话只持有内存 access token + HttpOnly refresh Cookie，Android 用 Bearer
- [x] 登录审计（`auth_audit_log`）、IP 维度失败封禁、出码与兑换限流
- [x] Web 首页、分类、详情、购物车、扫码登录页按 Figma 还原
- [x] Android 首页、详情、结算、个人页、扫码页
- [ ] 真机相机扫真实二维码（模拟器无摄像头，本轮用调试手动输入验证协议链路）

### 效果截图

Web 扫码登录页：

![Web 扫码登录页](assets/web登录页.png)

Android 扫码确认弹层：

<img src="assets/android登录确认.jpg" alt="Android 扫码确认弹层" width="360" />

## 技术栈

| 分类 | 技术 | 版本 |
| --- | --- | --- |
| 运行环境 | JDK | 17.0.21（Temurin） |
| 构建 | Maven | 3.9.8 |
| 后端框架 | Spring Boot | 3.5.16 |
| 安全 | Spring Security（auth-starter 托管） | 6.5.x（Boot BOM 管理） |
| 认证 | auth-starter | 1.0.0（需本地 `mvn install`） |
| 持久层 | MyBatis-Plus | 3.5.19 |
| 数据库 | MySQL | 8.0.37 |
| 缓存 | Redis | 8.6.3 |
| 接口文档 | springdoc-openapi | 2.8.17 |
| 工具库 | Hutool | 5.8.48 |
| Web 框架 | Vue 3 + TypeScript | 3.5.47 / 6.0.3 |
| Web 构建 | Vite | 8.4.2 |
| Web 状态与路由 | Pinia / Vue Router | 4.1.0 / 5.6.1 |
| Web 请求与二维码 | Axios / qrcode | 1.22.0 / 1.5.4 |
| Android 语言与构建 | Kotlin（AGP 内置）/ AGP / Gradle | 2.2.10 / 9.2.0 / 9.4.1 |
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
│   └── src/
├── clothing-store-android/          # Kotlin + Compose 客户端（Gradle 独立工程）
│   └── app/src/main/java/com/clothingstore/app/
├── db/                              # 建表与种子脚本，手工执行
├── docs/                            # 设计文档
└── logs/                            # 运行日志，git 忽略
```

## 环境要求

- JDK 17（`java -version` 与 Maven 的 runtime 都需指向 17）
- Maven 3.9.x
- Node.js 22.x / npm 10.x
- MySQL 8.0（本地 3306，账号 `root` / `123456`）
- Redis 8.x（本地 6379，无密码）
- Android SDK Platform 36.1、Build-Tools 36.1.0，模拟器或真机
- 本机 Docker Desktop 已启动（MySQL 与 Redis 以容器运行）
- auth-starter 1.0.0 已 `mvn install` 到本地 Maven 仓库

## 快速开始

### 0. 安装 auth-starter

后端依赖本地仓库里的 `com.example.auth:auth-web:1.0.0`，首次或 starter 更新后执行：

```bash
cd D:/MyProducts/auth-starter
mvn install -Dmaven.test.skip=true
```

### 1. 初始化数据库

```bash
docker cp db/01-schema.sql mysql-8.0:/tmp/01-schema.sql
docker cp db/02-seed.sql mysql-8.0:/tmp/02-seed.sql
docker cp db/03-auth-schema.sql mysql-8.0:/tmp/03-auth-schema.sql
docker exec mysql-8.0 sh -c "mysql -uroot -p123456 < /tmp/01-schema.sql"
docker exec mysql-8.0 sh -c "mysql -uroot -p123456 < /tmp/02-seed.sql"
docker exec mysql-8.0 sh -c "mysql -uroot -p123456 clothing_store < /tmp/03-auth-schema.sql"
```

`03-auth-schema.sql` 建 `auth_refresh_token`、`auth_user_state`、`auth_audit_log` 三张表，重复执行会报「表已存在」。

种子账号：`alice / Alice@123456`、`bob / Bob@123456`。

### 2. 启动后端

```bash
cd clothing-store-parent
mvn clean package
cd ..
java -jar clothing-store-parent/clothing-store-server/target/clothing-store-server-1.0.0.jar
```

服务监听 `http://localhost:8080`。日志输出到控制台与 `logs/clothing-store.log`。

### 3. 启动 Web

```bash
cd clothing-store-web
npm install
npm run dev
```

打开 `http://localhost:5173`，Vite 会把 `/api` 代理到 8080，Cookie 同源。

### 4. 构建并安装 Android

以下命令在仓库根目录用 PowerShell 执行：

```powershell
cd clothing-store-android
.\gradlew.bat :app:assembleDebug
cd ..

# PowerShell 引用带引号的 exe 路径必须加 &，否则 install 会被当成新语句
& "D:\Android\Sdk\platform-tools\adb.exe" install -r "clothing-store-android\app\build\outputs\apk\debug\app-debug.apk"
```

连接了多台设备时追加 `-s <序列号>`，序列号用 `& "D:\Android\Sdk\platform-tools\adb.exe" devices` 查看。安装报 `INSTALL_FAILED_USER_RESTRICTED` 时，在开发者选项打开「USB 调试（安全设置）」后重试。

默认接口地址已写成本机局域网 IP `http://192.168.0.150:8080/`，手机和模拟器都可直连。换网络或换电脑时用 `-PapiBaseUrl` 覆盖（模拟器访问宿主机也可以传 `http://10.0.2.2:8080/`）：

```powershell
cd clothing-store-android
.\gradlew.bat :app:assembleDebug -PapiBaseUrl=http://192.168.1.20:8080/
```

debug 变体已放行明文 HTTP，release 不允许。模拟器没有可用摄像头时，扫描页右上角的 `Manual` 可粘贴二维码内容完成同一套协议。

### 5. 走一遍扫码登录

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

1. 后端 `mvn clean package` 后取 `clothing-store-server/target/clothing-store-server-1.0.0.jar`，以 `AUTH_SECRET`、`WEB_BASE_URL` 启动；`app.auth.cookie.secure` 固定 true，生产必须 HTTPS。
2. Web `npm run build`，产物在 `clothing-store-web/dist/`。
3. Nginx 同域提供 SPA 静态文件，`/api` 反代到后端 8080，全站 HTTPS。后端已开启 `server.forward-headers-strategy=framework`，代理后仍能取到真实 IP。
4. 后端无状态，多实例共享 MySQL 与 Redis，不需要会话粘滞；多实例必须给每个实例注入唯一的 `app.auth.worker-id` 与 `app.auth.datacenter-id`，否则雪花主键会冲突。
5. Android 用 `./gradlew :app:assembleRelease -PapiBaseUrl=https://你的域名/` 打包，release 只允许 HTTPS。

## API 文档

启动后访问 `http://localhost:8080/swagger-ui.html`。生产环境通过 `springdoc.api-docs.enabled=false` 与 `springdoc.swagger-ui.enabled=false` 关闭。

| 方法 | 路径 | 说明 | 鉴权 |
| --- | --- | --- | --- |
| POST | `/api/app/auth/login` | Android 账号密码登录，`grantType=password` 且必带 `deviceId` | 无 |
| POST | `/api/app/auth/refresh` | 刷新，body 带 `refreshToken` 与同一个 `deviceId` | 无 |
| POST | `/api/app/auth/logout` | 登出当前会话 | 凭 refresh |
| GET | `/api/app/auth/sessions` | 当前账号在 App 端的活跃会话 | Bearer(app) |
| DELETE | `/api/app/auth/sessions/{familyId}` | 踢掉指定会话 | Bearer(app) |
| POST | `/api/web/auth/refresh` | 浏览器刷新，refresh 从 HttpOnly Cookie 读 | Cookie + 同源 |
| POST | `/api/web/auth/logout` | 浏览器登出并清 Cookie | Cookie + 同源 |
| GET | `/api/auth/me` | 当前登录用户 | Bearer(app/web) |
| POST | `/api/app/qr/{ticket}/scan` | App 扫码登记 | Bearer(app) |
| POST | `/api/app/qr/{ticket}/confirm` | App 确认登录 | Bearer(app) |
| POST | `/api/app/qr/{ticket}/cancel` | App 取消登录 | Bearer(app) |
| POST | `/api/auth/qr/sessions` | 浏览器出码 | 无 |
| GET | `/api/auth/qr/sessions/{ticket}` | 浏览器轮询状态 | `X-QR-Secret` |
| POST | `/api/auth/qr/sessions/{ticket}/exchange` | 浏览器兑换，写 refresh Cookie 并返回 access token | `X-QR-Secret` |

`/api/web/auth/login` 对任何 `grantType` 都返回 40108：Web 端只走扫码，不开放密码登录。响应体统一为 `{ code, message, data }`，失败码沿用 auth-starter：40103 端不匹配、40104 账号或密码错误、40105 账号停用、40107 refresh 无效、40109 刷新并发、40111 限流。

## 验收结果

| 编号 | 结果 | 证据 |
| --- | --- | --- |
| A1 出码 | 通过 | `/login` 生成二维码，Redis 出现 `cs:auth:qr:{ticket}`，TTL 180 秒 |
| A2 扫码反馈 | 通过 | 手机 scan 后网页显示 `Scanned by Pixel 10 Pro XL Android 16` |
| A3 确认登录 | 通过 | `login_log` 新增 `WEB / QR / 成功`，`auth_audit_log` 新增 `LOGIN_SUCCESS`，页头显示 `Hi, alice` |
| A4 取消 | 通过 | 手机 cancel 后网页显示 `Sign-in canceled on your phone`，刷新按钮出现 |
| A5 过期 | 通过 | 删除会话键模拟过期，网页显示 `This code has expired` |
| A6 一次性兑换 | 通过 | 重复兑换返回 404；`QrSessionStoreTest` 覆盖 |
| A7 并发兑换 | 通过 | 20 线程同时兑换，恰好 1 次成功 |
| A8 登录失败封禁 | 口径变更 | 账号维度只计数并按阈值要求滑块（当前关闭），同一 IP 一小时内失败 60 次封禁 10 分钟。实测 6 次错误密码后正确密码仍可登录，避免账号被恶意锁死 |
| A9 越权确认 | 通过 | bob 确认 alice 扫过的码返回 40902 |

2026-12-12 认证迁移后复验：curl 走通登录 → 出码 → 扫码 → 确认 → 兑换 → 刷新 → 登出；Chrome 中完成真实扫码登录，刷新页面靠 refresh Cookie 恢复会话，登出后刷新回到未登录。

后端自动化测试共 16 项（8 条扫码链路 + 8 条 QR 状态机）：

```bash
cd clothing-store-parent
mvn test
```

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
A: `backend-stack` 指定的 `com.baizhukui:knife4j` 在 Maven Central 查不到，改用官方 `springdoc-openapi` 2.8.17，接口文档地址见上一节。

**Q: Web 端刷新页面为什么还保持登录？**
A: access token 只放内存，刷新后丢失；前端启动时用 HttpOnly 的 `__Secure-co_rt_web` Cookie 调 `/api/web/auth/refresh` 换新 access token。Cookie 的 Path 是 `/api/web/auth`，只有刷新和登出请求会带上它，JS 读不到。

**Q: 连续输错密码为什么没有锁定账号？**
A: 这是 auth-starter 的取舍：账号维度只累计失败次数并按阈值要求滑块，真正封禁看同一 IP 一小时内的失败量（60 次封 10 分钟），避免攻击者用错误密码把正常账号锁死。当前关闭滑块，所以失败只体现为计数。

**Q: 换手机或清掉 App 数据后刷新失败？**
A: body 模式刷新必须带与登录时一致的 `deviceId`（App 首次启动生成并存在 DataStore，登出不清）。清 App 数据等于换设备，starter 会按设备不一致处理，需要重新输密码登录。

**Q: 启动报 `app.auth.clients.web 未配置` 或 40108？**
A: Web 端只用于扫码兑换，`app.auth.clients.web.grants` 必须是空数组 `[]`；配了 `password` 反而会让 `/api/web/auth/login` 变成可用的密码入口。

**Q: Android 构建提示 compileSdk 36.1 不认识？**
A: 工程用 AGP 9.2.0 的 `compileSdkMinor` 支持 Android 16.1，需使用仓库自带的 Gradle 9.4.1 wrapper，不要用更低版本的 Gradle 打开。
