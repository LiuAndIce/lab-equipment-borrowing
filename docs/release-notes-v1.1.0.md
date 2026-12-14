# 借点 v1.1.0 · HTTPS 工作台

[进入网站](https://rentdevice.qirin.love/) · [使用说明](https://github.com/LiuAndIce/lab-equipment-borrowing/blob/v1.1.0/README.md) · [部署与维护](https://github.com/LiuAndIce/lab-equipment-borrowing/blob/v1.1.0/docs/deployment.md)

- 网页支持登录、库存搜索、借用、归还和退出。管理员可查看所有记录，设备维护使用 API。
- 修复列表中的设备名称和实验室映射，归还时保留设备维护或报废状态。
- 账号密码改为加盐 PBKDF2 哈希，生产会话使用 Secure、HttpOnly、SameSite=Strict Cookie。
- Docker 以非 root 用户运行，端口绑定本机回环地址，Nginx 提供 HTTPS 和登录限流。

**升级注意**　旧版 `X-User-Id` 已停用。升级前备份数据库，重设旧用户密码后切换至新版。演示 SQL 只适用于本地空库。

**下载**　运行需要 Java 17 和 MySQL 8。下载 JAR 与 SQL 压缩包，按 README 完成初始化。`SHA256SUMS.txt` 可用于核对文件完整性。
