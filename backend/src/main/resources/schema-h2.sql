-- 仅用于本地冒烟（profile=local），不是生产表结构。
-- 完整表结构见 go-hrms/sql/sqlite_init.sql。
create table if not exists authority (
  id bigint auto_increment primary key,
  authority_id varchar(32) not null,
  staff_id varchar(32) not null,
  user_password varchar(32) not null,
  user_type varchar(32) not null,
  -- 与 sql/mysql/schema.sql 对齐：软删除列不能少，员工列表按 deleted_at 过滤 authority
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists authority_detail (
  id bigint auto_increment primary key,
  user_type varchar(32) not null,
  model varchar(32) not null,
  name varchar(32) not null,
  authority_content varchar(255) not null
);

create table if not exists recruitment (
  id bigint auto_increment primary key,
  recruitment_id varchar(32) not null,
  job_name varchar(64) not null,
  job_type varchar(32) not null,
  base_location varchar(64) not null,
  base_salary varchar(32) not null,
  edu_level varchar(32) not null,
  experience varchar(32) not null,
  describe varchar(255),
  email varchar(64) not null,
  deleted_at date
);

create table if not exists candidate (
  id bigint auto_increment primary key,
  candidate_id varchar(32) not null,
  staff_id varchar(32),
  name varchar(32) not null,
  job_name varchar(64),
  edu_level varchar(32),
  major varchar(64),
  experience varchar(32),
  describe varchar(255),
  email varchar(64),
  evaluation varchar(255),
  status int default 0,
  deleted_at date
);

create table if not exists salary (
  id bigint auto_increment primary key,
  salary_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  base bigint default 0,
  subsidy bigint default 0,
  bonus bigint default 0,
  commission bigint default 0,
  other bigint default 0,
  fund bigint default 0,
  deleted_at date
);

create table if not exists salary_record (
  id bigint auto_increment primary key,
  salary_record_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32),
  base bigint default 0,
  subsidy bigint default 0,
  bonus bigint default 0,
  commission bigint default 0,
  other bigint default 0,
  pension_insurance double default 0,
  unemployment_insurance double default 0,
  medical_insurance double default 0,
  housing_fund double default 0,
  tax double default 0,
  overtime bigint default 0,
  total double default 0,
  is_pay int default 1,
  salary_date varchar(16),
  deleted_at date
);

create table if not exists attendance_record (
  id bigint auto_increment primary key,
  attendance_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32),
  date varchar(16) not null,
  work_days bigint default 0,
  leave_days bigint default 0,
  overtime_days bigint default 0,
  approve int default 0,
  deleted_at date
);

create table if not exists example (
  id bigint auto_increment primary key,
  example_id varchar(32) not null,
  name varchar(64) not null,
  describe varchar(255),
  date varchar(32),
  `limit` bigint default 0,
  content text,
  deleted_at date
);

create table if not exists notification (
  id bigint auto_increment primary key,
  notice_id varchar(32) not null,
  notice_title varchar(64) not null,
  notice_content text not null,
  type varchar(32) not null,
  date date not null,
  deleted_at date
);

create table if not exists branch_company (
  id bigint primary key,
  branch_id varchar(32) not null,
  name varchar(32) not null,
  `desc` varchar(255)
);

create table if not exists department (
  id bigint auto_increment primary key,
  dep_id varchar(32) not null,
  dep_describe varchar(64),
  dep_name varchar(32) not null,
  deleted_at date
);

create table if not exists `rank` (
  id bigint auto_increment primary key,
  rank_id varchar(32) not null,
  rank_name varchar(32) not null,
  deleted_at date
);

create table if not exists staff (
  id bigint auto_increment primary key,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  leader_staff_id varchar(32),
  leader_name varchar(32),
  birthday date,
  identity_num varchar(18),
  sex int,
  nation varchar(32),
  school varchar(32),
  major varchar(32),
  edu_level varchar(32),
  base_salary bigint,
  card_num varchar(32),
  rank_id varchar(32),
  dep_id varchar(32),
  email varchar(64),
  phone bigint,
  entry_date date,
  deleted_at date
);

merge into authority (id, authority_id, staff_id, user_password, user_type) key(id)
values (2, '2', 'admin', 'e00cf25ad42683b3df678c61f42c6bda', 'sys');

-- 超级管理员 root/root1，与 go 版 sqlite 里的账号一致；角色权限 / 密码列表 / 组织架构只有它能动
merge into staff (id, staff_id, staff_name, leader_staff_id, birthday, identity_num, sex,
                 nation, school, major, edu_level, base_salary, card_num, rank_id, dep_id,
                 email, phone, entry_date)
key(id)
values (3, 'root', '超级管理员', null, '1990-01-01', '110101199001011000', 1,
        '汉', '示例大学', '计算机', '本科', 12000, '6222000000000002', 'R001', 'D001',
        'root@example.com', 13800000001, '2021-03-01');

merge into authority (id, authority_id, staff_id, user_password, user_type) key(id)
values (1, '1', 'root', 'e5d9dee0892c9f474a174d3bfffb7810', 'supersys');

merge into department (id, dep_id, dep_describe, dep_name) key(id)
values (1, 'D001', '负责产品研发', '技术部');

merge into `rank` (id, rank_id, rank_name) key(id)
values (1, 'R001', 'P5');

merge into staff (id, staff_id, staff_name, leader_staff_id, birthday, identity_num, sex,
                 nation, school, major, edu_level, base_salary, card_num, rank_id, dep_id,
                 email, phone, entry_date)
key(id)
values (2, 'admin', '管理员', null, '1990-01-01', '110101199001011234', 1,
        '汉', '示例大学', '计算机', '本科', 12000, '6222000000000001', 'R001', 'D001',
        'admin@example.com', 13800000000, '2021-03-01');

merge into authority_detail (id, user_type, model, name, authority_content) key(id)
values (1, 'supersys', 'staff_manage', '员工管理', 'create|delete|update|query');

merge into authority_detail (id, user_type, model, name, authority_content) key(id)
values (2, 'sys', 'admin_staff_manage', '员工管理', 'create|delete|update|query');

merge into authority_detail (id, user_type, model, name, authority_content) key(id)
values (3, 'normal', 'normal_staff_manage', '员工管理', 'query|update');

merge into branch_company (id, branch_id, name, `desc`) key(id)
values (1, 'C001', '广州总部', null);

create table if not exists example_score (
  id bigint auto_increment primary key,
  example_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32),
  name varchar(64),
  date varchar(32),
  content text not null,
  commit text not null,
  score bigint default 0,
  deleted_at date
);

create table if not exists message (
  id bigint auto_increment primary key,
  staff_id varchar(32) not null,
  title varchar(128) not null,
  content text,
  type varchar(32),
  is_read int default 0,
  created_at timestamp default current_timestamp
);

-- scaffold:end
