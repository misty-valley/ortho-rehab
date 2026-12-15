#!/bin/bash
# 数据库 + 整机配置每日备份脚本：/opt/ortho/backup.sh
# 1) mysqldump 全量备份（单事务，不锁表）
# 2) 配置文件打包：nginx、systemd 单元、logrotate、应用环境文件、crontab —— 凭此包可在新机器上整机重建
# 本地保留 7 天；由本机计划任务（pull-backup.py）每日异地拉取
# crontab: 0 2 * * * /bin/bash /opt/ortho/backup.sh

DATE=$(date +%F)
BACKUP_DIR=/opt/ortho/backups
LOG_DIR=/var/log/ortho
mkdir -p "$BACKUP_DIR" "$LOG_DIR"

# 从应用环境文件读取数据库连接信息（chmod 600）
source /opt/ortho/app.env

# 1. 数据库全量备份（--no-tablespaces 避免需要 PROCESS 权限）
mysqldump -h127.0.0.1 -P3307 -u"$DB_USER" -p"$DB_PASSWORD" \
  --single-transaction --no-tablespaces "$DB_NAME" | gzip > "$BACKUP_DIR/ortho_$DATE.sql.gz"

# 2. 整机配置打包（含凭据，仅存服务器 root 与本机 D:\ortho-backup，不入 Git）
STAGE=$(mktemp -d)
mkdir -p "$STAGE/etc/nginx/conf.d" "$STAGE/etc/systemd/system" "$STAGE/etc/logrotate.d" "$STAGE/opt/ortho"
cp /etc/nginx/conf.d/ortho.conf "$STAGE/etc/nginx/conf.d/"
cp /etc/systemd/system/ortho.service "$STAGE/etc/systemd/system/"
cp /etc/logrotate.d/nginx-ortho "$STAGE/etc/logrotate.d/"
cp /opt/ortho/app.env /opt/ortho/backup.sh "$STAGE/opt/ortho/"
crontab -l > "$STAGE/opt/ortho/crontab.txt" 2>/dev/null
tar -czf "$BACKUP_DIR/ortho-config_$DATE.tar.gz" -C "$STAGE" .
rm -rf "$STAGE"

# 3. 清理 7 天前的本地备份
find "$BACKUP_DIR" -name 'ortho_*.sql.gz' -mtime +7 -delete
find "$BACKUP_DIR" -name 'ortho-config_*.tar.gz' -mtime +7 -delete

echo "$(date) backup done" >> "$LOG_DIR/backup.log"
