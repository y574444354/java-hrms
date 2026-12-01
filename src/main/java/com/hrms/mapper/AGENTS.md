# mapper/ — 数据访问

- 接口名 `XxxMapper»，继承 `BaseMapper<Xxx>»；复杂查询写在 `resources/mapper/XxxMapper.xml»。
- **禁止**返回 `ApiResult»、禁止业务判断、禁止跨表拼装 DTO。
- SQL 必须带租户条件时，条件来自入参，不要在 SQL 里写死库名。
- 表名/列名用下划线，与 go 版表结构一致。
