# 差分测试（go vs java）

作者：鄢桥志

同一组请求分别打到旧系统（go，8888）和新系统（java，8890），归一化后比对响应。
这是验证「迁移后行为一致」唯一能覆盖**未知差异**的手段；手写 e2e 只能覆盖你想到的。

## 跑

```bash
pwsh parity/run.ps1    # 差分 + 不变量，一起跑
```

## 跑（单独）

```bash
pwsh parity/run.ps1                 # 起两端 → 跑全部用例 → 生成 parity/report.md
$env:PARITY_ONLY='staff_create_then_query'; $env:PARITY_DEBUG='1'; node parity/run.mjs
```

前置：`backend/target/java-hrms-0.1.0.jar` 存在（脚本会自动打包）；`../go-hrms` 能 `go run main.go`。

## 当前状态

25 个用例：22 个一致、3 个已知差异（重复审批、按标题查的 total、考勤编辑在 go 侧失效）、0 失败。

覆盖：登录三条分支、无 cookie 401、部门/职级/员工/通知/候选人的增改删查、考勤增改删、薪资重复创建与发放、审批通过算薪 / 拒绝 / 重复审批、按标题分页。

另含 **M5 不变量**（`invariants.mjs`）：两端各跑一遍「建员工 → 建套账 → 上报 → 审批 → 查薪资记录」，验证薪资恒等式、非负性、未发放状态、分页约束；Java 另验站内信未读单调。

## 观察面与豁免（必须先声明，否则无法判定）

| 豁免项 | 理由 |
| --- | --- |
| `ID` / `id` | 自增主键，两端起点不同 |
| `CreatedAt/UpdatedAt/DeletedAt`、`created_at/updated_at/deleted_at` | go 的 gorm.Model 字段，本版不返回 |
| 各类业务 ID（`dep_id`/`rank_id`/`staff_id`/…） | 随机生成，值天然不同 |
| **日期只比到天** | go 序列化成 RFC3339（`2026-12-01T00:00:00Z`），本版用 `yyyy-MM-dd`；已登记为有意差异 |
| `dep_name`/`rank_name`（仅员工用例） | go 的 `RandomID` 用秒级种子，同一秒创建的部门/职级 ID 会重复，join 结果不确定（go 的缺陷，本版已修，见 `backend/docs/port-differences.md`） |
| 登录失败的 `result` 文案 | 错误提示措辞不同，状态码仍严格比对 |

**除上表外，任何差异都算失败。**

## 归一化规则

1. 对象按键排序后逐键比较（不依赖字段顺序）
2. 数组元素归一化后按 JSON 字符串排序（不依赖返回顺序）
3. 空字符串视为 `null`（go 的空 `desc` 与 null 等价）
4. 日期取前 10 位
5. 空数组与 `null` 等价（go 的空 slice 序列化成 `null`，本版返回 `[]`）
6. 浮点保留 6 位小数（避免浮点表示差异误报）

## 已知差异（expectDiff）

用例可以声明 `expectDiff.reason`：两端不一致时记为「已知差异」而不是失败；若两端反而一致，记为「意外一致」提醒你删掉声明。这样差异是**登记过**的，而不是被忽略的。

## 差异分类

```
一致 | 值不同 | HTTP 不同 | 请求失败
```

准入线：**值不同与 HTTP 不同必须为 0**，或被上面「豁免项」显式认领。

## 加一个用例

在 `cases.json` 里追加：

```json
{
  "id": "唯一名字",
  "auth": true,
  "steps": [
    { "name": "create", "method": "POST", "path": "/xxx/create", "body": { "name": "X{{run}}" } },
    { "name": "query",  "method": "GET",  "path": "/xxx/query/{{vars.create.msg.xxx_id}}" }
  ],
  "compare": "query",
  "ignoreKeys": ["可选：本用例额外豁免"]
}
```

- `{{run}}`：每个用例唯一的数字后缀，避免重名
- `{{vars.<步骤名>.<字段路径>}}`：引用前面步骤的响应
- `auth: false`：不带 cookie

## 已知限制

- **夹具**：两端不复用同一份数据库快照，靠「同一串写入请求」构造数据。只读接口若依赖预置数据（如分公司、初始部门），比对会受夹具差异干扰。
- **写操作**：用例会真的写库；重复跑会累积数据（命名带唯一后缀，不影响结论）。
- **未覆盖**：并发、性能、排序规则、大字段（Excel/附件）。
- **只覆盖契约与业务面**，不证明用户可见行为一致（那部分由 Playwright 覆盖）。
