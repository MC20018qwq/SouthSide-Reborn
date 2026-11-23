# 登录后云端实现包

## 构建与部署

先执行 `gradlew.bat :server:distZip remapJar --offline`，再执行 `python tool/obfuscate-southside.py --profile cloud --work-dir F:\SouthsideCloudBuild`。构建一次生成配对的客户端和实现包，随机重命名表不能跨批次混用。

- 客户端为 `build/libs/southside-3.0.0-obfuscated-cloud.jar`。
- 实现包为 `build/libs/cloud-runtime/<SHA-256>.bin` 与同名 `.key`，只上传服务端。`.bin` 是加密后的实现包，`.key` 是每个构建独立的32字节密钥；两者均不能随客户端分发。
- 映射和详细类名单保留给开发者定位问题，不随客户端或服务端下载接口发送。
- `--candidate-only` 只生成候选客户端。运行验证通过后再发布对应候选，不需要再次混淆。

服务端设置 `SOUTHSIDE_CLOUD_DIRECTORY=C:\Southside\cloud-runtime`，同时写入 auth.json 与服务 XML。目录及文件授予认证服务账号 LocalService 读取权限；不要授予写入权限。上传完整的哈希命名 `.bin` 和同名 `.key` 后重启认证，启动时核对文件大小、SHA-256和GCM认证标签。已有普通 `.jar` 构建继续保留并按旧协议下发。目录最多保留16个构建；保留仍有客户端使用的构建。

新能力通过现有 WSS 协议的30/31号包实现，无需新端口。两个域名继续接入同一个服务；`SOUTHSIDE_ALLOW_LEGACY_LOGIN=true` 不变。云端下载要求完成新版签名授权，普通旧客户端不调用该接口。

## 加载和兼容边界

完整开发 JAR 没有 southside-cloud.properties，仍在原有 client 入口登录。云端包在 Fabric preLaunch 入口先调用同一套原生登录，成功后取得带随机挑战的签名清单，经同一 WSS 连接顺序下载24KiB分块。客户端校验构建标识、时间、签名、大小和最终哈希，最后把临时 JAR 加入 Fabric 的同一个类加载器。

实现包每次启动下载，正常 JVM 退出时清理临时文件。异常强制退出可能留下临时文件；云端下发不能防止已授权用户从文件或 JVM 中提取代码。此设计的作用是让未登录的原始客户端缺少实现，并保证下发包的来源与完整性。

登录前的9个类保留重命名，排除会注入其他类型引用的方法体变换。实际运行发现 ZKM 的引用解析与控制流类型数组会提前依赖随机业务类，因此必须保留这条边界。Mixin类及其类型声明闭包保留本地；普通业务实现仍使用 max 的重命名、控制流、异常、字符串/数值、反射引用及参数变换。

拆分在同一批次完成混淆后执行，以保留跨包成员引用、JNI符号和类身份。校验两个 JAR 的类集合不重叠且并集等于完整产物，远端每个类的字节与完整混淆产物一致。

报告分别对全部项目类与 Southside 自身类计算两种比例：包含实际反射解析调用的类、实际放入云端的类。两种比例均须达到50%。不把嵌套第三方依赖计入覆盖率，不把“含反射调用”描述成所有调用都反射化。

## 加密容器和 class 目录条目

cloud构建在原有ZKM变换后，把本地与云端的项目class条目写成 `名称.class/`，设置ZIP目录属性，并在该条目保存原class字节。外层客户端仍是正常Fabric模组JAR；资源、Fabric/Mixin配置与嵌套第三方依赖保持原格式。解压器可能把这些条目当作目录而丢弃其内容，不能解包后再重新压缩分发。

云端ZIP随后使用AES-256-GCM加密：8字节格式标识、12字节随机nonce、密文和16字节认证标签。每个构建独立生成256位随机密钥；构建ID为整个加密容器的SHA-256。加密密钥仅保存在开发构建目录及服务端同名 `.key` 中，打包检查会拒绝包含该密钥的客户端。构建脚本需要Python cryptography；客户端与服务端只用JDK标准加密API。

新版签名清单使用v2并绑定 `sealed-v1`、算法、密钥、构建哈希、大小、新鲜nonce及有效期。下载、验签和整包哈希通过后，客户端先验证GCM标签，再写出可由Fabric读取的临时JAR。解密后的项目class仍为目录条目；加载器仍是Fabric自己的Knot，没有引入另一套业务类加载器。运行时存在可提取的明文class，不能宣称无落盘或无法dump。

原有v1普通云端JAR和普通旧登录均继续兼容。只有新包使用v2；客户端描述符绑定格式，不允许把v2降级为v1。服务端启动时对每个加密包验证密钥和标签，避免把错误配对上线。该加密阻止直接把云端容器作为ZIP解包，目录条目阻碍一部分普通扫描/解压流程，均不等于增加ZKM反射覆盖率。

## 验证范围

2026-11-23（北京时间）完成客户端/原生DLL/服务端编译、实际ZKM变换、JNI/框架检查、加密拆包与真实客户端启动。环境为Java25.0.2、Fabric Loader0.18.4、Minecraft1.21.4、Fabric API0.119.4。新验证目录为 F:/SouthsideCloudBuild/game-sealed，原游戏安装保持只读。

| 指标 | 全部项目类 | Southside自身类 |
| --- | --- | --- |
| 类数 | 1024 | 768 |
| 含实际反射解析调用 | 678（66.2%） | 491（63.9%） |
| 移入云端的原始类 | 839（81.9%） | 619（80.6%） |

本地185个类、云端842个类（839个原始类加3个ZKM辅助类），全部以带数据的class目录条目存储；嵌套第三方依赖不计入这个统计。新一轮增强的是加密容器和归档读取障碍，反射覆盖率与上一轮相同。

最终客户端为 build/libs/southside-3.0.0-obfuscated-cloud.jar，46,522,068字节，SHA-256：e1588a861d0aca7310f6599bee542de47ece78c04e468679506748fbe7e31e8d。云端加密容器6,848,988字节，SHA-256：c22c823d65af13b2b06e18a980719a92c4fb44f6a534d09abd3c952b3589d418；解密后ZIP为6,848,952字节，SHA-256：9d9cb3170acb54ddaad221cb1292a31ace3590b9fb55a9a179b744bc17931842。

18:29:42生产服务记录新包原生登录成功，18:29:53下载解密完成。实际下载的ZIP哈希与构建产物相同，842个条目全部为携带class数据的目录。18:30:03加载Southside，18:30:11输出 Finish Initializing，随后完成资源图集初始化。验证目录只预置bootstrap和Fabric API，没有预置云端实现或把它加入启动参数。javap对bootstrap中入口类的直接查询失败，但实际Knot加载、JNI登录、Mixin和客户端初始化均成功。

兼容复核使用上一轮客户端（SHA-256：f5f5d0c111bbc5d1e6f0bde038bea2086e2fc024cb68ecb6dcd718e6a3665314），18:30:53登录成功，重新下载旧v1实现包，哈希仍为4b63bd89b1cf785926d56f7d2d6fcefa81f59a72b833082fa7889bd8ca8bc184，18:31:23输出 Finish Initializing。新旧两个验证进程已停止，日志与运行产物保留用于排查。

本次环境中新包和上一轮旧包均出现 OpenAL 音频设备打开失败，声音未通过验证；还存在LWJGL对Java25的JNI提示。没有执行进服游玩、第三方模组全集或窗口交互检查，不据初始化成功宣称所有功能正常。详细证据见 build/libs/southside-cloud-runtime-verification.json。

生产后端已升级，SHA-256：1b222ae7b60c298cfde53cc6d34a3089e88a0fb970022dbb4c38072e43f04753。当前同时读取两个旧v1构建和一个新加密构建，数据库迁移版本仍为2，SOUTHSIDE_ALLOW_LEGACY_LOGIN=true保持不变。wss.fandmc.cn与wss.eastsidenel.online均通过TLS/WebSocket101/对应pong复核。此次部署前完整备份为 C:/Southside/backups/before-sealed-cloud-20261123-182908，包含原后端、配置和10,841,095字节的pg_dump。未提交推送。
