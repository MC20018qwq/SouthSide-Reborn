# 当前远程部署的管理方式

以下信息于本次操作中通过 SSH 读取确认：

- SSH 地址：root@10.0.0.147（需要当前网络能访问该内网地址）。
- 服务单元：southside-auth.service，已启用开机启动，当前 active/running。
- 安装/工作目录：/opt/southside。
- 启动命令：/opt/southside/bin/southside-auth-server serve。
- 服务定义：/etc/systemd/system/southside-auth.service。
- 数据库服务：postgresql.service，当前 active。
- 登录服务监听：10.0.0.147:8923。

在 Windows PowerShell 连接：

```powershell
ssh root@10.0.0.147
```

输入 SSH 密码时终端不显示字符。成功连接后执行下面的 Linux 命令。

重启、状态和实时日志：

```bash
systemctl restart southside-auth.service
systemctl status southside-auth.service --no-pager -l
journalctl -u southside-auth.service -f
```

Ctrl+C 退出日志查看；exit 退出 SSH。

其他常用命令：

```bash
journalctl -u southside-auth.service -n 100 --no-pager
systemctl stop southside-auth.service
systemctl start southside-auth.service
systemctl is-enabled southside-auth.service
systemctl status postgresql.service --no-pager
cd /opt/southside
```

更新服务端程序后使用 restart；修改 .service 单元文件时，先执行 systemctl daemon-reload，再 restart。客户端 JAR 与 /opt/southside 下的服务端发行包是不同产物。
