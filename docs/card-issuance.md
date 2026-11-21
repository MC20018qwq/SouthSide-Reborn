# 通过 SSH 发放卡密

入口脚本：server/tools/remote_cards.py。

当前默认连接 root@10.0.0.147:22，使用 southside-auth.service 正在运行的数据库配置，调用 /opt/southside/bin/southside-auth-server issue-card。发卡不会重启服务，也不会修改注册卡密校验开关。

## 首次准备

本机需要 Python 3.10 或以上与 Paramiko。当前机器已经安装。

~~~powershell
python -m pip install paramiko
~~~

脚本校验 ~/.ssh/known_hosts 中的 SSH 主机密钥。当前服务器已经记录。更换服务器时先用 ssh root@服务器地址 连接，核对并接受主机密钥，再执行脚本。主机密钥不匹配时应确认服务器身份，不要直接清空 known_hosts。

## 发放永久卡

在 Windows PowerShell 执行：

~~~powershell
cd 'C:\Users\winme\Desktop\git\Southside-Reborn'
python server/tools/remote_cards.py issue --count 100 --days forever
~~~

按提示输入 SSH 密码；输入时不会回显。密码不写入脚本、卡密文件或批次记录。

默认参数就是 100 张永久卡，因此也可直接运行：

~~~powershell
python server/tools/remote_cards.py issue
~~~

每次 issue 都会生成一个新批次。成功时输出本地 TXT 路径、批次编号、数据库核验数量和服务器备份位置，不会在终端打印卡密明文。

输出默认保存到仓库的 .local-auth/cards/批次编号.txt，一行一张卡密。该目录已被 Git 忽略。相邻的 .txt.batch.json 保存批次定位信息，不包含密码或卡密。

指定数量、天数或输出位置：

~~~powershell
python server/tools/remote_cards.py issue --count 20 --days forever
python server/tools/remote_cards.py issue --count 50 --days 30
python server/tools/remote_cards.py issue --count 100 --days forever --output '.local-auth/cards/permanent-next-batch.txt'
~~~

数量允许 1–10000；天数允许 1–36500，forever 表示永久。已存在的输出文件不会被覆盖。自定义输出位置时，将文件保存在不进入版本库的位置。

## 断线后恢复下载

服务器在独立后台进程里执行发卡，并将本批明文保存到 /root/.southside-card-batches/批次编号/cards.txt。批次目录权限为 700，文件为 600。原始命令输出和状态也保留在该目录，供故障时核对。

如果 SSH 中断、本机退出或等待超时，不要直接再执行 issue。用终端或 .txt.batch.json 中记录的批次编号重新下载：

~~~powershell
python server/tools/remote_cards.py recover 替换为实际批次编号
~~~

recover 只等待已有批次并下载文件，不会新增卡密。原来用了自定义输出路径时，再传相同的 --output。已有文件内容相同则保留，内容不同则拒绝覆盖。

脚本调用服务端原有发卡命令；该命令先提交数据库，再输出卡密。因此若服务器或 Java 进程恰好在提交后、明文输出前崩溃，该批明文仍可能无法恢复。脚本不会自动重试发卡；保留批次目录检查实际结果，避免误发新的一批。

## 数据库核验

成功后脚本在同一数据库逐张匹配 SHA-256 摘要，并确认：

- 匹配行数等于请求数量，明文没有重复。
- 永久卡的 duration_days 为 NULL；限时卡天数与请求一致。
- 所有卡的 used_by、redeemed_at 都为 NULL，即核验时尚未兑换。

只有上述全部符合才打印 SUCCESS。发卡明文会先落盘，即使后续核验失败也保留已生成的卡密。

服务端需要运行中的 systemd 服务、Python 3、Java 与 psql；本次部署已具备。脚本通过 root 读取运行中服务的数据库配置，不把数据库密码传回本机。目前支持单主机且无查询参数的 PostgreSQL JDBC URL，与本机部署相符。服务停止时不能发卡。

如需更换 SSH 地址或使用私钥，可添加 --host、--port、--key，例如：

~~~powershell
python server/tools/remote_cards.py issue --count 10 --host 10.0.0.147 --key "$HOME/.ssh/id_ed25519"
~~~

当前 --key 方式适用于无需解锁口令的私钥；默认方式为交互输入 SSH 密码。
