-- 可选索引：MySQL 语法，H2 校验时不需要执行。
-- 作者：鄢桥志

create index idx_authority_staff on `authority` (staff_id);
create index idx_att_staff_date on `attendance_record` (staff_id, date);
create index idx_candidate_staff on `candidate` (staff_id);
create index idx_score_example on `example_score` (example_id);
create index idx_message_staff on `message` (staff_id, is_read);
create index idx_notice_date on `notification` (`date`);
create index idx_salary_staff on `salary` (staff_id);
create index idx_salary_record_staff on `salary_record` (staff_id);
create index idx_staff_staff_id on `staff` (staff_id);
create index idx_staff_identity on `staff` (identity_num);
