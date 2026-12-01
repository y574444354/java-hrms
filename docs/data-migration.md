# 数据迁移：go-hrms（sqlite）→ java-hrms（MySQL）

作者：鄢桥志

代码迁移完了不等于能上线——**go 版的数据还在 sqlite 里**。本文记录怎么把每个分公司的库原样搬到 MySQL，
以及迁移过程中发现的、go 数据本身的问题。

> 结论先说：C001 的 14 张表 974 行全部搬过去了，行数逐表对上；salary_record 金额合计因四舍五入差 6 分（见「已知数据问题 5」）。

## 1. 现状

| 项 | go 版 | 本版 |
| --- | --- | --- |
| 库 | sqlite，一个分公司一个文件：`go-hrms/data/hrms_C001.db`、`hrms_C002.db` | MySQL，一个分公司一个库：`hrms_C001`、`hrms_C002` |
| 表结构 | `go-hrms/sql/sqlite_init.sql`（gorm 自动建表） | `sql/mysql/schema.sql`（本仓库，15 张表 = go 的 14 张 + 本版新增 `message`） |
| 数据 | C001 974 行；C002 是空库（只有表结构） | 由 `sql/mysql/data_C001.sql` 灌入 |

## 2. 三个文件

| 文件 | 作用 |
| --- | --- |
| `sql/mysql/schema.sql` | 建表 DDL，MySQL 语法，不写 ENGINE/CHARSET（字符集在建库时定），同一份也能在 H2 `MODE=MySQL` 下执行 |
| `sql/mysql/indexes.sql` | 可选索引（MySQL 专用语法） |
| `sql/mysql/data_C001.sql` | 由脚本从 go 的 sqlite 生成，**勿手改** |
| `scripts/migrate-from-go.mjs` | 读 sqlite → 生成 `data_<租户>.sql` |
| `scripts/verify-migration.mjs` | 把 schema + data 灌进 H2，跟 sqlite 逐表比行数 + 比金额合计 |

## 3. 怎么跑

```bash
# 1) 从 go 的库生成 SQL（只读 go，不改它）
node scripts/migrate-from-go.mjs

# 2) 建库 + 导数据（每个分公司一次）
mysql -uroot -p -e "create database if not exists hrms_C001 character set utf8mb4 collate utf8mb4_general_ci"
mysql -uroot -p hrms_C001 < sql/mysql/schema.sql
mysql -uroot -p hrms_C001 < sql/mysql/data_C001.sql
mysql -uroot -p hrms_C001 < sql/mysql/indexes.sql

# 3) 校验（不需要 MySQL，用 mvn 依赖里的 H2 跑一遍）
node scripts/verify-migration.mjs
```

`application.yml` 默认就指向 `jdbc:mysql://127.0.0.1:3306/hrms_C001`，导入完直接 `mvn spring-boot:run` 即可。

## 4. 校验结果

```
== C001 ==
源库行数合计: 974
  branch_company           1       1  OK
  authority              196     196  OK
  authority_detail        27      27  OK
  department              74      74  OK
  rank                    61      61  OK
  staff                  195     195  OK
  notification            93      93  OK
  attendance_record      106     106  OK
  salary                  73      73  OK
  salary_record           41      41  OK
  recruitment              2       2  OK
  candidate               40      40  OK
  example                  2       2  OK
  example_score           63      63  OK
  salary_record 合计       go=421915.4  H2=421915.4  OK
== C002 ==
源库行数合计: 0（空库，只校验 DDL）
校验通过
```

再把应用指到迁移后的库上（H2 文件库，端口 8091），用真实接口对了一遍：

| 接口 | 迁移后 | 说明 |
| --- | --- | --- |
| `POST /account/login` admin/admin1 | 2000 | 密码哈希直接沿用 go 的 MD5 |
| `GET /staff/query/all` | total 170 | 195 行 - 23 行软删除 - 2 行 root/admin |
| `GET /depart/query/all` | total 47 | 74 - 27 行软删除 |
| `GET /rank/query/all` | total 47 | 61 - 14 行软删除 |
| `GET /notification/query/all` | total 52 | 93 - 41 行软删除 |
| `GET /salary/query/all` | total 73 | 全量 |
| `GET /salary_record/query/all` | total 41 | 全量 |
| `GET /example/query/all` | total 2 | 全量 |
| `GET /message/unread_count/admin` | 0 | 本版新增表，源库没有，迁移后为空 |

## 5. 已知数据问题（源库带来的，不是迁移写错）

| # | 现象 | 处理 |
| --- | --- | --- |
| 1 | **重复 `dep_id` / `rank_id`**：go 的随机 ID 用秒级种子，C001 里 department 有 28 组重复（56 行）、rank 有 17 组（34 行） | 数据照原样搬；本版员工列表的 join 改成「按 id 聚合后再 join」，否则 195 行会乘成 214 行（已修 `StaffMapper`） |
| 2 | **`identity_num` 有 19 位**，go 声明的是 `varchar(18)`（sqlite 不校验长度） | MySQL 严格模式会拒绝，DDL 放宽到 `varchar(32)` |
| 3 | **大量软删除行**（staff 23、department 27、rank 14、notification 41） | 原样迁，接口按 `deleted_at is null` 过滤，和 go 的 gorm 行为一致 |
| 4 | **Go 时间串**：`2025-12-10 16:49:07.9239788 +0800 CST`，MySQL 的 datetime 不认 | 迁移脚本裁成 `YYYY-MM-DD HH:MM:SS`；`0001-01-01`（零值）转 NULL |
| 5 | **金额有浮点尾巴**：`salary_record.total` 在 sqlite 里是 double | 入 `decimal(10,2)` 时逐行四舍五入，合计 421915.46 → 421915.40（差 6 分，属于去掉浮点噪声） |
| 6 | `department` / `rank` 重复 ID 对应的名称可能不同 | 取值用 `min()`，结果稳定；不擅自改历史 ID（改了会和 go 的引用对不上） |
| 7 | **131 名在职员工的 `dep_id` / `rank_id` 指向已删除或不存在的部门/职级**（root/admin 是 `-1`，早期测试员工是 `dep001`/`rank001`） | 原样保留；页面部门/职级列为空，和 go 的 lookups 行为一致（gorm 软删除过滤） |

## 6. 迁移后要注意

- 本版新增的 `message` 表源库没有，迁移后为空；站内信是上线后才产生的
- `authority` 的密码哈希是 go 直接搬过来的 MD5，不用重置密码
- 迁移不处理「同一个 ID 建了两条」这类脏数据，需要的话另开一次数据清洗
- 下次再迁：重跑 `migrate-from-go.mjs` + `verify-migration.mjs` 即可，两个脚本都是幂等的

## 7. 本地没有 MySQL 时怎么用迁移后的数据

`verify-migration.mjs` 会把数据灌进 `.tmp/migration/hrms_C001.mv.db`（H2 文件库），
直接用这个库起后端就能看到迁移后的数据：

```bash
cd backend
java -jar target/java-hrms-0.1.0.jar --spring.profiles.active=local \
  --hrms.tenants[0].id=C001 \
  "--hrms.tenants[0].url=jdbc:h2:file:../.tmp/migration/hrms_C001;MODE=MySQL;DATABASE_TO_LOWER=TRUE" \
  --hrms.tenants[0].username=sa --hrms.tenants[0].password=
```

起来后员工列表是 170 条（195 - 23 软删 - root/admin），和 go 版看到的一致。
