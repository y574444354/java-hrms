# entity/ — 表映射

- 类名与表名一一对应（`Staff» ↔ `staff»），字段用驼峰，`@TableField("snake_case")» 映射列名。
- 主键用 `@TableId»；与 go 版一致使用业务主键（如 `staff_id»）时，注明 `type = IdType.INPUT»。
- **禁止**在 entity 里写业务方法。
- 改字段 = 改表：同步 `docs/sql/» 迁移脚本与 `docs/port-ledger.json»。
