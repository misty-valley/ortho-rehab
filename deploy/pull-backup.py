# -*- coding: utf-8 -*-
"""异地备份拉取脚本（部署在本地电脑）

功能：通过 SSH 密钥从阿里云 ECS 拉取每日备份（数据库 ortho_*.sql.gz +
     整机配置 ortho-*.tar.gz）到本地 D:\\ortho-backup，本地保留 30 天。
     服务器侧由 crontab 每日 2:00 生成备份（/opt/ortho/backup.sh），
     本脚本在本地定时任务（每日 9:00）执行拉取，实现"备份存放到另一台机器"。

前置：本机 ~/.ssh/id_ed25519 已加入服务器 authorized_keys。
手动执行：python pull-backup.py
"""
import os
import glob
import time
import posixpath

import paramiko

HOST = "47.114.53.112"
USER = "root"
KEY = os.path.expanduser(r"~\.ssh\id_ed25519")
REMOTE_DIR = "/opt/ortho/backups"
LOCAL_DIR = r"D:\ortho-backup"
KEEP_DAYS = 30

# 需要拉取的备份类型：数据库备份 + 整机配置包
SUFFIXES = (".sql.gz", ".tar.gz")

LOG = os.path.join(LOCAL_DIR, "pull.log")


def log(msg):
    line = "[%s] %s" % (time.strftime("%Y-%m-%d %H:%M:%S"), msg)
    print(line)
    with open(LOG, "a", encoding="utf-8") as f:
        f.write(line + "\n")


def local_backups():
    files = []
    for p in glob.glob(os.path.join(LOCAL_DIR, "ortho_*.sql.gz")):
        files.append(p)
    for p in glob.glob(os.path.join(LOCAL_DIR, "ortho-*.tar.gz")):
        files.append(p)
    return files


def main():
    os.makedirs(LOCAL_DIR, exist_ok=True)
    c = paramiko.SSHClient()
    c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    c.connect(HOST, username=USER, key_filename=KEY, timeout=30,
              look_for_keys=False, allow_agent=False)
    sftp = c.open_sftp()

    # 服务器上的备份文件列表
    remote_files = [f for f in sftp.listdir(REMOTE_DIR) if f.endswith(SUFFIXES)]
    if not remote_files:
        log("服务器上暂无备份文件，跳过")
        c.close()
        return

    # 清理上次中断遗留的 0 字节残片
    for p in local_backups():
        if os.path.getsize(p) == 0:
            os.remove(p)
            log("已清理残片: %s" % os.path.basename(p))

    pulled = 0
    for name in remote_files:
        local_path = os.path.join(LOCAL_DIR, name)
        if os.path.exists(local_path) and os.path.getsize(local_path) > 0:
            continue  # 已存在（文件名含日期，天然幂等）
        part_path = local_path + ".part"
        # 远程路径用 posix 分隔符拼接
        sftp.get(posixpath.join(REMOTE_DIR, name), part_path)
        os.replace(part_path, local_path)
        pulled += 1
        log("已拉取: %s (%.1f KB)"
            % (name, os.path.getsize(local_path) / 1024.0))

    # 本地清理 30 天前的备份
    cutoff = time.time() - KEEP_DAYS * 86400
    for p in local_backups():
        if os.path.getmtime(p) < cutoff:
            os.remove(p)
            log("已清理过期本地备份: %s" % os.path.basename(p))

    sftp.close()
    c.close()
    log("完成：本次拉取 %d 个文件，本地共 %d 个备份"
        % (pulled, len(local_backups())))


if __name__ == "__main__":
    main()
