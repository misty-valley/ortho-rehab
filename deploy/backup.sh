#!/bin/bash
# 数据库每日备份脚本：/opt/ortho/backup.sh
# 本地保留 7 天；若配置了 OSS_BUCKET 并安装 ossutil，则同时上传 OSS 私有桶（异地容灾）
# crontab: 0 2 * * * /bin/bash /opt/ortho/backup.sh

DATE=$(date +%F)
BACKUP_DIR=/opt/ortho/backups
LOG_DIR=/var/log/ortho
mkdir -p "$BACKUP_DIR" "$LOG_DIR"

# 从应用环境文件读取数据库连接信息（chmod 600）
source /opt/ortho/app.env

# 全量备份（单事务，不锁表；--no-tablespaces 避免需要 PROCESS 权限）
mysqldump -h127.0.0.1 -P3307 -u"$DB_USER" -p"$DB_PASSWORD" \
  --single-transaction --no-tablespaces "$DB_NAME" | gzip > "$BACKUP_DIR/ortho_$DATE.sql.gz"

# 上传 OSS（可选：设置 OSS_BUCKET 且已安装配置 ossutil 时启用）
if [ -n "$OSS_BUCKET" ] && command -v ossutil >/dev/null 2>&1; then
    ossutil cp "$BACKUP_DIR/ortho_$DATE.sql.gz" "oss://$OSS_BUCKET/db/"
fi

# 清理 7 天前的本地备份
find "$BACKUP_DIR" -name 'ortho_*.sql.gz' -mtime +7 -delete

echo "$(date) backup done" >> "$LOG_DIR/backup.log"
