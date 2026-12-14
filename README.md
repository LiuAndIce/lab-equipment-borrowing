# 借点 · 校园实验室设备借用管理系统

[进入工作台](https://rentdevice.qirin.love/) · [下载 v1.1.0](https://github.com/LiuAndIce/lab-equipment-borrowing/releases/tag/v1.1.0) · [部署与维护](docs/deployment.md) · [数据模型](docs/er.svg)

借点把实验室位置、可用库存和归还日期放在同一个工作台。学生可以查询设备、填写用途并借用，归还后库存自动恢复。管理员可以查看全体借用记录、代办归还，并通过 API 维护设备台账。每次借用直接扣减库存，无需审批。

## 第一次使用

1. 用实验室提供的账号登录。线上账号由管理员分配，页面不开放注册。
2. 输入设备名称或资产编号，例如 `EQ-2026-002`，点击「查询」。设备卡片显示所在实验室和在库数量。维护中、已报废或库存为零的设备不能借用。
3. 点击「借用」，选择数量和归还日期，按需填写用途。确认后在「我的借用记录」核对到期日。
4. 交回实物后点击「归还」，核对数量再确认。每条记录一次性归还全部数量。共用电脑上使用完毕请退出。

## 本地运行

需要 Java 17、MySQL 8。下载发布页的 JAR 和 SQL 压缩包，解压 SQL 到当前目录。自行编译时还需要 Maven 3.8+，在仓库根目录执行 `mvn clean package`，生成物位于 `target/`。

使用具备建库权限的 MySQL 客户端，在**独立的本地开发实例**里初始化空库。`data.sql` 只供本地演示。

```sql
SOURCE sql/schema.sql;
SOURCE sql/data.sql;
```

使用具有 `lab_borrow` 库读写权限的数据库账号。PowerShell 下在 JAR 所在目录执行以下命令。

```powershell
$env:DB_USERNAME = Read-Host 'MySQL 用户名'
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'MySQL 密码' -AsSecureString)).Password
java -jar lab-equipment-borrowing-1.1.0.jar --server.address=127.0.0.1
```

浏览器打开 <http://127.0.0.1:8080/>。仅本地示例库可用 `student01 / 123456` 和 `admin / admin123`。线上密码另行分配。数据库默认使用本机 3306 端口。

## 接口与权限

登录接口接收 JSON 字段 `username` 和 `password`。客户端保存响应中的 `LABSESSION` Cookie，后续请求自动带回。所有已登录的写操作携带 `X-Requested-With: lab-borrow`。会话空闲 30 分钟失效。响应包含 `success`、`message`，有结果时附 `data`。

| 方法与路径 | 用途 | 权限 |
| --- | --- | --- |
| `POST /api/auth/login` | 建立会话 | 所有人 |
| `GET /api/auth/me`、`POST /api/auth/logout` | 查询身份、退出 | 登录用户 |
| `GET /api/equipments` | 按 `keyword`、`roomId`、`status` 查询 | 登录用户 |
| `GET /api/equipments/{id}` | 设备与所属实验室 | 登录用户 |
| `POST /api/equipments`、`PUT /api/equipments/{id}` | 新增、修改设备 | 管理员 |
| `DELETE /api/equipments/{id}` | 删除无关联记录的设备 | 管理员 |
| `GET /api/borrows` | 按 `status` 筛选记录，管理员可指定 `borrowerId` | 学生仅本人，管理员全部 |
| `POST /api/borrows` | 提交 `equipmentId`、`quantity`、`dueDate` 和可选 `purpose` | 登录用户 |
| `POST /api/borrows/{id}/return` | 按借用记录编号归还 | 本人或管理员 |

新增或更新设备的 JSON 示例，`roomId` 必须指向已有实验室。系统根据借出数量计算可用库存。

```json
{"assetNo":"EQ-2026-005","name":"万用表","category":"测量仪器","roomId":1,"totalQuantity":5,"status":"AVAILABLE","description":"电子电路实验"}
```

## 技术实现

Spring Boot 3.3.5 提供静态网页与 REST 接口。MyBatis 负责动态查询、多表关联与行锁。借还服务用 Spring 事务同时更新 MySQL 中的设备库存和借用记录。网页随 JAR 发布，无需安装 Node.js。

详细的登录协议变更、版本升级和下载说明见 [v1.1.0 发布说明](docs/release-notes-v1.1.0.md)。
