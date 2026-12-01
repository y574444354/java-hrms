-- 仅用于本地冒烟（profile=local），不是生产表结构。
-- 完整表结构见 go-hrms/sql/sqlite_init.sql。
create table if not exists authority (
  id bigint auto_increment primary key,
  authority_id varchar(32) not null,
  staff_id varchar(32) not null,
  user_password varchar(32) not null,
  user_type varchar(32) not null
);

create table if not exists staff (
  id bigint auto_increment primary key,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null
);

merge into authority (id, authority_id, staff_id, user_password, user_type) key(id)
values (2, '2', 'admin', 'e00cf25ad42683b3df678c61f42c6bda', 'sys');

merge into staff (id, staff_id, staff_name) key(id)
values (2, 'admin', '管理员');
