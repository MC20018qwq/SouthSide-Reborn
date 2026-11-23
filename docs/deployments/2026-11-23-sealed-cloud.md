# 加密云端构建上线（北京时间）

2026-11-23 18:29完成升级，保留旧域名、旧登录及旧v1云端实现包。客户端、打包工具和服务端配对改动及实测范围见 ../cloud-runtime.md。

- 部署备份：C:/Southside/backups/before-sealed-cloud-20261123-182908，原服务JAR、auth.json、服务XML及PostgreSQL自定义格式备份齐全。
- 后端SHA-256：1b222ae7b60c298cfde53cc6d34a3089e88a0fb970022dbb4c38072e43f04753。
- 新构建ID：c22c823d65af13b2b06e18a980719a92c4fb44f6a534d09abd3c952b3589d418，对应 .bin/.key 已放入 C:/Southside/cloud-runtime。
- LocalService仅有密钥读取权限；管理员和SYSTEM保留管理权限。暂存目录中的密钥只允许管理员和SYSTEM读取。
- Windows服务存在依赖链，按Tunnel、Web、Auth顺序停止，反向启动；配置与数据库无修改。
- Auth/Web/Tunnel均为Running/Automatic。启动核验3个云端构建成功，旧登录仍true。
- 新旧域名的TLS、WebSocket101与pong均通过；新加密客户端和上一轮普通云端客户端都完成实际登录、下载和初始化。
- 两个实际运行均出现OpenAL设备打开失败，未验证声音或游戏内进服；初始化证据不能替代游戏验证。

首次尝试单独停止Auth被Windows依赖服务检查拒绝，旧后端保持运行；按既有依赖链执行后成功发布。未新增对外端口，未调整防火墙、数据库或域名。
