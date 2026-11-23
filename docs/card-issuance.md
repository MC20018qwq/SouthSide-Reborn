# 通过 SSH 发放卡密

入口脚本：server/tools/remote_cards.py。Windows工作进程为同目录的 remote_cards_worker.ps1，两个文件需要一起保留。

默认连接 Administrator@10.10.10.5:22（EasyTier内网），使用 C:/Southside 的现有Java和PostgreSQL。发卡调用服务端原有 issue-card 命令，不需要重启认证服务，也不修改注册卡密校验开关。旧Linux服务器已停用，不再是默认目标。

## 本机准备

需要Python3.10+和Paramiko。本机已安装；服务器不需要安装Python。脚本校验 ~/.ssh/known_hosts 中的主机密钥，当前Windows服务器已记录。更换服务器时先用OpenSSH连接并确认主机身份，不要清空已有known_hosts。

~~~powershell
python -m pip install paramiko
cd 'C:\Users\winme\Desktop\git\Southside-Reborn'
~~~

运行时输入SSH密码，输入不回显；脚本、批次记录和卡密文件不保存SSH密码。也支持 --key 指定无需口令解锁的SSH私钥。

## 发卡

~~~powershell
python server/tools/remote_cards.py issue --count 10 --days 30d
python server/tools/remote_cards.py issue --count 10 --days 1d
python server/tools/remote_cards.py issue --count 100 --days forever
python server/tools/remote_cards.py issue --count 10 --days 30 --output '.local-auth/cards/next-30d.txt'
~~~

--days 支持1–36500、30d/1d这样的天数写法或forever。未指定参数时保留原有默认行为：100张永久卡。批次编号使用北京时间。

默认输出为仓库 .local-auth/cards/批次编号.txt，一行一张；相邻 .txt.batch.json 保存请求、服务器路径和数据库核验结果，不含SSH密码或卡密明文。这些文件位于Git忽略目录，不会随提交上传。已有输出文件不会被覆盖。

## 断线恢复

Windows远端批次保存于 C:/Southside/card-batches/批次编号。目录只允许Administrators和SYSTEM访问。工作进程通过一次性Windows任务运行，完成后注销任务；SSH断线不重复发卡。每个批次还有独占启动标记，恢复命令只下载已产生的结果。

如果SSH中断或等待超时，使用已打印的批次编号恢复，不要重新执行issue：

~~~powershell
python server/tools/remote_cards.py recover 实际批次编号
python server/tools/remote_cards.py recover 实际批次编号 --output '.local-auth/cards/next-30d.txt'
~~~

已有本地TXT内容一致时直接保留，不一致则拒绝覆盖。远端保留 cards.txt、issuance.stdout/stderr、verification.stdout/stderr、status.json，便于追溯。任务会在5分钟内停止；异常中断后保留批次并核对实际结果。

服务端原有发卡命令先提交数据库，再输出明文。服务器或Java若在两者之间崩溃，明文可能无法恢复；脚本不会自动重新发放。即使后续核验失败，已输出的卡密也尽量保留在远端和本地。

## 数据库核验

脚本确认运行中的SouthsideAuth服务存在，校对服务XML与auth.json的数据库配置一致，再使用同一Java运行时发卡。数据库密码只在远端工作进程环境里使用，不传回本机。成功前逐张核对SHA-256摘要，并确认：

- 数量与请求一致，明文无重复。
- duration_days与请求一致；永久卡为NULL。
- used_by和redeemed_at均为NULL，即核验时全部未兑换。

全部符合才输出SUCCESS；终端不打印卡密明文。

## 自定义服务器与旧批次

可用 --host、--port、--user、--root 修改Windows目标。默认身份需要有读配置、创建任务和设置批次目录权限的管理员权限。

原Linux工作进程仍保留，只在明确指定 --platform linux --host 地址 --user root 时使用；Linux批次目录仍为 /root/.southside-card-batches。旧服务器当前已停服，脚本不会自动启服。Linux发卡要求运行中的systemd认证服务、Python3及psql。
