# dto/ — 入参 / 出参

- 成套命名 `XxxCreateDTO» / `XxxEditDTO»，与 go 版 `model» 包同名，便于逐字段对照。
- 校验注解放这里（`@NotBlank» `@NotNull» `@Size»），controller 只负责 `@Valid»。
- **禁止**把 DTO 当实体直接落库；也禁止在 `controller» 里定义 DTO。
- 字段名用驼峰 + `@JsonProperty» 映射到前端的 snake_case，保持与 go 版 JSON 一致。
