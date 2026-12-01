// 迁移涉及的表与列，生成脚本和校验脚本共用一份，避免两边写岔。
// 作者：鄢桥志

export const TABLES = [
  { name: 'branch_company', columns: ['id', 'branch_id', 'name', 'desc'] },
  { name: 'authority', columns: ['id', 'authority_id', 'staff_id', 'user_password', 'user_type', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'authority_detail', columns: ['id', 'user_type', 'model', 'authority_content', 'name'] },
  { name: 'department', columns: ['id', 'dep_id', 'dep_name', 'dep_describe', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'rank', columns: ['id', 'rank_id', 'rank_name', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'staff', columns: ['id', 'staff_id', 'staff_name', 'leader_staff_id', 'leader_name', 'birthday', 'identity_num', 'sex', 'nation', 'school', 'major', 'edu_level', 'base_salary', 'card_num', 'rank_id', 'dep_id', 'email', 'phone', 'entry_date', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'notification', columns: ['id', 'notice_id', 'notice_title', 'notice_content', 'type', 'date', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'attendance_record', columns: ['id', 'attendance_id', 'staff_id', 'staff_name', 'date', 'work_days', 'leave_days', 'overtime_days', 'approve', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'salary', columns: ['id', 'salary_id', 'staff_id', 'staff_name', 'base', 'subsidy', 'bonus', 'commission', 'fund', 'other', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'salary_record', columns: ['id', 'salary_record_id', 'staff_id', 'staff_name', 'base', 'subsidy', 'bonus', 'commission', 'other', 'pension_insurance', 'unemployment_insurance', 'medical_insurance', 'housing_fund', 'tax', 'overtime', 'total', 'is_pay', 'salary_date', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'recruitment', columns: ['id', 'recruitment_id', 'job_name', 'job_type', 'base_location', 'base_salary', 'edu_level', 'experience', 'describe', 'email', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'candidate', columns: ['id', 'candidate_id', 'staff_id', 'name', 'job_name', 'edu_level', 'major', 'experience', 'describe', 'evaluation', 'email', 'status', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'example', columns: ['id', 'example_id', 'name', 'describe', 'date', 'limit', 'content', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'example_score', columns: ['id', 'example_id', 'staff_id', 'staff_name', 'name', 'date', 'content', 'commit', 'score', 'created_at', 'updated_at', 'deleted_at'] },
  { name: 'message', columns: ['id', 'staff_id', 'title', 'content', 'type', 'is_read', 'created_at'] },
]
