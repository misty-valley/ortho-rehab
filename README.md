# 骨科术后康复云随访系统（Ortho Rehab Cloud Follow-up）

《计算机网络》综合实践项目。B/S 架构，前后端分离，部署于阿里云 ECS，公网 HTTPS 访问。

- 前端：Vue 3 + Vite + Element Plus + ECharts
- 后端：Spring Boot 3 + MyBatis-Plus + Spring Security + JWT（JDK 17+）
- 数据库：MySQL 8（生产环境改端口 3307，仅本地监听）
- Web 服务器：nginx（静态托管 + /api 反向代理 + HTTPS 终止）
- 云资源：阿里云 ECS；数据库备份异地存放于本机（D:\ortho-backup）

## 目录结构

```
ortho-rehab/
├── ortho-backend/     # Spring Boot 后端
├── ortho-frontend/    # Vue 3 前端
├── sql/init.sql       # 建库建表脚本
├── deploy/            # nginx 配置、systemd 单元、备份脚本、logrotate
├── docs/              # 选题说明表等交付文档
└── README.md
```

## 功能（F1–F5）

1. 用户与患者档案（注册登录、三类角色：患者/医生/管理员，档案含手术类型、左右肢、手术日期、植入物、过敏史）
2. 康复计划管理（医生按阶段配置动作/组数/频次/周期，患者查看当日任务）
3. 训练打卡记录（完成次数、关节活动角度、VAS 疼痛评分）
4. 医患留言互动（患者留言、医生回复、按患者归档）
5. 统计看板与预警（完成率、疼痛趋势、活动度变化；连续 3 次 VAS≥6 自动预警）

## 本地启动

### 1. 数据库

```bash
mysql -uroot -p < sql/init.sql
```

### 2. 后端（默认连 localhost:3306，账号 root/root，可用环境变量覆盖）

```bash
cd ortho-backend
# Windows: mvnw.cmd spring-boot:run   Linux/Mac: ./mvnw spring-boot:run
# 数据库参数可用环境变量覆盖：DB_HOST / DB_PORT / DB_NAME / DB_USER / DB_PASSWORD
```

首次启动自动写入模拟账号（密码均为 123456，仅课程演示用）：

| 账号 | 角色 | 姓名 |
|---|---|---|
| admin | 管理员 | 系统管理员 |
| doctor01 | 医生 | 李医生 |
| patient01 | 患者 | 张建国 |
| patient02 | 患者 | 王秀兰 |

所有示例数据均为模拟生成，不含真实患者信息。

### 3. 前端

```bash
cd ortho-frontend
npm install
npm run dev      # http://localhost:5173，/api 已代理到 8080
```

## 生产部署（阿里云，已上线）

在线地址：http://47.114.53.112/ （ECS 弹性公网 IP + 80 端口，评审与演示均经此地址访问）

域名解析环节由指导教师统一负责安排。如后续提供域名，服务器侧已预留切换方案：A 记录指向该 IP 后，换用 `deploy/nginx-ortho.conf`（80→443 + SSL）并申请免费 DV 证书即可启用 HTTPS。

服务器：阿里云 ECS，2 核 2G，Ubuntu 20.04，公网 IP 47.114.53.112。

- JDK：Temurin 17（`/opt/jdk-17.0.21.1+2`，`/usr/bin/java` 软链，`/etc/profile.d/java.sh` 配 JAVA_HOME）
- MySQL 8.0：端口 3307，仅绑定 127.0.0.1，`innodb_buffer_pool_size=256M`；应用专用账号 `ortho_app`，强密码存于 `/opt/ortho/app.env`（权限 600，不入 Git）
- 后端：`/opt/ortho/app.jar`，systemd 单元 `ortho.service`（`-Xms256m -Xmx512m`，开机自启，仅监听 127.0.0.1:8080）
- 前端：`/var/www/ortho`，nginx 托管；gzip_static 命中预压缩 .gz，`/assets/` 缓存 30 天 immutable，首屏 gzip 约 68 KB
- nginx：`/etc/nginx/conf.d/ortho.conf`（IP 直连版）；nginx 日志由 `/etc/logrotate.d/nginx-ortho` 按天轮转保留 30 天
- 应用日志：logback 按天滚动，保留 30 天（`/opt/ortho/logs`）
- 备份：服务器 crontab 每日 2:00 备份（mysqldump 数据库包 + 整机配置包 tar.gz，本地保留 7 天）；本机计划任务 OrthoRehabBackup 每日 9:00 拉取两类备份到 `D:\ortho-backup`（异地存放，保留 30 天，脚本 `deploy/pull-backup.py`）；2026-12-15 已完成一次恢复演练（临时库导入 7 表 4 用户成功）
- SSH：仅密钥登录（本机 `id_ed25519.pub` 已授权，密码登录已禁用）

### 发版流程（更新代码后）

```bash
# 1. 本地构建
cd ortho-backend && ./mvnw clean package -DskipTests && cd ..
cd ortho-frontend && npm run build && cd ..

# 2. 上传并重启
scp ortho-backend/target/ortho-backend-0.1.0.jar root@47.114.53.112:/opt/ortho/app.jar
tar -czf dist.tar.gz -C ortho-frontend/dist . && scp dist.tar.gz root@47.114.53.112:/opt/
ssh root@47.114.53.112 "tar -xzf /opt/dist.tar.gz -C /var/www/ortho && rm /opt/dist.tar.gz && systemctl restart ortho"
```

## Git 约定（任务书要求）

- 远程仓库：https://github.com/misty-valley/ortho-rehab
- 分支：master（稳定，默认分支，仅接受 dev 合并）+ dev（日常开发），复杂功能开 feature/xxx
- 提交信息格式：`类型(模块): 具体改动`，禁止 "update"/"fix" 空泛信息
- .gitignore 排除 node_modules、target、dist、.env、日志、密钥
- 全组合计不少于 20 次有效提交
