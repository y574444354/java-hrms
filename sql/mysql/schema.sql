-- MySQL 表结构（每个分公司一个库：hrms_C001 / hrms_C002 ...）
-- 与 go-hrms/sql/sqlite_init.sql 对应，额外多一张本版新增的 message 表。
-- 作者：鄢桥志
--
-- 用法：
--   mysql -uroot -p -e "create database if not exists hrms_C001 character set utf8mb4 collate utf8mb4_general_ci"
--   mysql -uroot -p hrms_C001 < sql/mysql/schema.sql
--   mysql -uroot -p hrms_C001 < sql/mysql/data_C001.sql
--   mysql -uroot -p hrms_C001 < sql/mysql/indexes.sql      # 可选，建索引
--
-- 说明：不写 ENGINE/CHARSET，MySQL 默认 InnoDB；字符集在建库时指定，
-- 这样同一份 DDL 也能在 H2（MODE=MySQL）里跑起来做迁移校验。

create table if not exists authority (
  id bigint not null auto_increment primary key,
  authority_id varchar(32) not null,
  staff_id varchar(32) not null,
  user_password varchar(32) not null,
  user_type varchar(32) not null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists authority_detail (
  id bigint not null auto_increment primary key,
  user_type varchar(32) not null,
  model varchar(32) not null,
  authority_content varchar(255) not null,
  name varchar(32) not null
);

create table if not exists branch_company (
  id bigint not null auto_increment primary key,
  branch_id varchar(32) not null,
  name varchar(32) not null,
  `desc` varchar(255) default null
);

create table if not exists candidate (
  id bigint not null auto_increment primary key,
  candidate_id varchar(32) not null,
  staff_id varchar(32) default null,
  name varchar(32) not null,
  job_name varchar(64) default null,
  edu_level varchar(32) default null,
  major varchar(64) default null,
  experience text,
  `describe` text,
  email varchar(64) default null,
  evaluation text,
  status int not null default 0,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists department (
  id bigint not null auto_increment primary key,
  dep_id varchar(32) not null,
  dep_name varchar(32) not null,
  dep_describe varchar(64) default null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists example (
  id bigint not null auto_increment primary key,
  example_id varchar(32) not null,
  name varchar(32) not null,
  `describe` varchar(64) default null,
  `date` varchar(10) not null,
  `limit` int not null default 0,
  content text not null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists example_score (
  id bigint not null auto_increment primary key,
  example_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  name varchar(32) not null,
  `date` varchar(32) not null,
  content text not null,
  `commit` text not null,
  score int not null default 0,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists message (
  id bigint not null auto_increment primary key,
  staff_id varchar(32) not null,
  title varchar(128) not null,
  content text,
  type varchar(32) default null,
  is_read int not null default 0,
  created_at datetime default current_timestamp
);

create table if not exists notification (
  id bigint not null auto_increment primary key,
  notice_id varchar(32) not null,
  notice_title varchar(64) not null,
  notice_content text not null,
  type varchar(32) not null,
  `date` datetime not null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists `rank` (
  id bigint not null auto_increment primary key,
  rank_id varchar(32) default null,
  rank_name varchar(32) default null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists recruitment (
  id bigint not null auto_increment primary key,
  recruitment_id varchar(32) not null,
  job_name varchar(64) not null,
  job_type varchar(32) not null,
  base_location varchar(64) not null,
  base_salary varchar(32) not null,
  edu_level varchar(32) not null,
  experience varchar(32) not null,
  `describe` text not null,
  email varchar(64) not null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists salary (
  id bigint not null auto_increment primary key,
  salary_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  base int not null default 0,
  subsidy int not null default 0,
  bonus int not null default 0,
  commission int not null default 0,
  fund int not null default 0,
  other int not null default 0,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists salary_record (
  id bigint not null auto_increment primary key,
  salary_record_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  base int not null default 0,
  subsidy int not null default 0,
  bonus int not null default 0,
  commission int not null default 0,
  other int not null default 0,
  pension_insurance decimal(10,2) not null default 0,
  unemployment_insurance decimal(10,2) not null default 0,
  medical_insurance decimal(10,2) not null default 0,
  housing_fund decimal(10,2) not null default 0,
  tax decimal(10,2) not null default 0,
  overtime int not null default 0,
  total decimal(10,2) not null default 0,
  is_pay int not null default 0,
  salary_date varchar(32) not null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists staff (
  id bigint not null auto_increment primary key,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  leader_staff_id varchar(32) default null,
  leader_name varchar(32) default null,
  birthday date default null,
  -- go 里声明的是 varchar(18)，但源库已有 19 位的脏数据，放宽到 32
  identity_num varchar(32) default null,
  sex int default null,
  nation varchar(32) default null,
  school varchar(32) default null,
  major varchar(32) default null,
  edu_level varchar(32) default null,
  base_salary int default null,
  card_num varchar(32) default null,
  rank_id varchar(32) default null,
  dep_id varchar(32) default null,
  email varchar(64) default null,
  phone bigint default null,
  entry_date date default null,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);

create table if not exists attendance_record (
  id bigint not null auto_increment primary key,
  attendance_id varchar(32) not null,
  staff_id varchar(32) not null,
  staff_name varchar(32) not null,
  `date` varchar(32) not null,
  work_days int not null default 0,
  leave_days int not null default 0,
  overtime_days int not null default 0,
  approve int not null default 0,
  created_at datetime default null,
  updated_at datetime default null,
  deleted_at datetime default null
);
