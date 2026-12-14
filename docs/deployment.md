# 部署与维护

`rentdevice.qirin.love` 通过 HTTPS 到达 Nginx，代理至 `127.0.0.1:18097`，再转发给 `lab-borrow` 容器内的 8080。应用使用 `mysql_default` 网络中的 MySQL 8，数据库为 `lab_borrow`。服务目录为 `/opt/lab-borrow`。Compose 只管理应用容器。

## 首次部署

1. 准备 Docker Compose v2、Nginx、MySQL 8。确认 `docker network inspect mysql_default` 中有名为 `mysql` 的数据库服务。检查本机 18097 端口和目标域名没有被其他服务占用。
2. 确认 `lab_borrow` 为空后用 UTF-8 客户端执行 `sql/schema.sql`。线上单独录入实验室、设备和用户。`sql/data.sql` 的账号仅供本机演示。不要在已有库重放初始化脚本。
3. 给 `lab_borrow_app` 设置随机数据库密码，限制来源为实际 Docker 网段。授予 `lab_borrow.*` 的 SELECT、`equipment` 的 INSERT/UPDATE/DELETE 和 `borrow_record` 的 INSERT/UPDATE。应用无需数据库管理员权限。
4. 在服务目录准备权限为 600 的 `.env` 文件，写入 `DB_PASSWORD=` 和上一步的随机密码。源代码方式执行 `mvn clean package`。使用发布包时将 JAR 放在 `target/lab-equipment-borrowing-1.1.0.jar`，同一服务目录需要 `Dockerfile`、`.dockerignore`、`docker-compose.yml`。
5. 执行 `docker compose config -q && docker compose up -d --build`。应用内存上限 208 MiB，启动后检查容器占用，再决定是否调整上限。数据库处于独立容器，数据不随应用重建而删除。
6. DNS 生效后运行 `certbot certonly --nginx -d rentdevice.qirin.love`。将[站点配置](../deploy/rentdevice.qirin.love.conf)放入 `/etc/nginx/conf.d/`，执行 `nginx -t && systemctl reload nginx`。其他域名需同步替换证书路径、域名和限流区名称。配置 Certbot 定期续期，续期后重新载入 Nginx。

## 账号与升级

生产环境启用 `prod`，要求 HTTPS。密码存储格式为 `Base64(16 字节随机盐):Base64(PBKDF2-HMAC-SHA256 结果)`，迭代 600000 次，输出 32 字节。可在受控终端运行以下命令生成单个用户的哈希，将结果作为 `sys_user.password` 参数写入，角色只能为 `ADMIN` 或 `STUDENT`。

```sh
python3 - <<'PY'
import base64, getpass, hashlib, secrets
salt = secrets.token_bytes(16)
password = getpass.getpass('New password: ').encode()
digest = hashlib.pbkdf2_hmac('sha256', password, salt, 600000)
print(':'.join(base64.b64encode(value).decode() for value in (salt, digest)))
PY
```

从 v1.0.0 升级需先备份数据库，给每个账号重设独立密码并写入上述哈希，再切换应用。旧客户端改用 Cookie。服务器重启或更换容器后用户需重新登录。账号交接文件、数据库备份和 `.env` 应由运维人员保管，勿放入仓库或发布附件。

## 验收与排错

```sh
docker compose ps
docker compose logs --tail 40 lab-borrow
curl -fsS http://127.0.0.1:18097/ | grep 'LAB BORROW'
curl -sS -o /dev/null -w '%{http_code}\n' https://rentdevice.qirin.love/api/equipments
```

未登录查询设备预期为 401。若首页为 502，先查本机端口和容器日志。若页面能打开但登录失败，检查数据库账号授权、网络和密码格式。登录后核对中文名称，借用一件设备后确认库存减少一件，归还后确认恢复。

升级前保留当前镜像及配置，使用 `mysqldump --single-transaction` 单独备份 `lab_borrow` 并验证可恢复性。回退时使用与数据库格式匹配的已验证镜像。需要恢复数据时先还原到独立数据库，核对后再切换连接。避免将仅支持旧身份请求头的版本暴露到公网。
