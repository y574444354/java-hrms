# go 版视图审计

> 作者：鄢桥志  
> 由 `scripts/audit-views.ps1` 生成，勿手改。数据来源：`../go-hrms/views/*.html`

## 总量

- 页面数：64
- 去重接口：71
- 权限位：create / delete / query / update

## 按模块

| 模块 | 页面数 | 行数 | 去重接口 | 模板表达式 |
| --- | ---: | ---: | ---: | ---: |
| account | 2 | 217 | 2 | 6 |
| attendance | 8 | 1936 | 11 | 90 |
| authority | 3 | 290 | 3 | 0 |
| candidate | 7 | 1531 | 9 | 39 |
| department | 3 | 420 | 4 | 12 |
| example | 7 | 1080 | 8 | 46 |
| notification | 5 | 955 | 4 | 30 |
| other | 2 | 356 | 3 | 0 |
| rank | 3 | 345 | 4 | 12 |
| recruitment | 5 | 927 | 4 | 36 |
| salary | 10 | 2176 | 13 | 93 |
| shell | 2 | 401 | 3 | 5 |
| staff | 7 | 2035 | 8 | 45 |

## 页面明细

| 页面 | 模块 | 行数 | 接口 | 权限位 |
| --- | --- | ---: | --- | --- |
| 404.html | other | 110 |  |  |
| admin_manage.html | other | 246 | /authority/set_admin/, /authority/set_normal/, /staff/query/all |  |
| admin_notification_add.html | notification | 174 | /notification/create |  |
| admin_notification_detail.html | notification | 122 | /notification/edit |  |
| admin_notification_edit.html | notification | 137 | /notification/edit |  |
| admin_notification_manage.html | notification | 261 | /notification/delete/, /notification/query/all | create, delete, query, update |
| admin_staff_manage.html | staff | 354 | /staff/del/, /staff/excel_export, /staff/query/all | create, delete, query, update |
| attendance_approve_manage.html | attendance | 318 | /attendance_record/approve/query/, /attendance_record/approve_accept/, /attendance_record/approve_reject/, /attendance_record/get_attend_record_is_pay/ | create, query, update |
| attendance_giving_manage.html | attendance | 307 | /attendance_record/delete/, /attendance_record/get_attend_record_is_pay/, /attendance_record/query/all | create, delete, query, update |
| attendance_history_manage.html | attendance | 310 | /attendance_record/delete/, /attendance_record/get_attend_record_is_pay/, /attendance_record/query_history/all | create, delete, query, update |
| attendance_record_add.html | attendance | 115 | /attendance_record/create |  |
| attendance_record_edit.html | attendance | 119 | /attendance_record/edit |  |
| authority_detail_edit.html | authority | 84 | /authority/edit |  |
| authority_detail_manage.html | authority | 113 | /authority/query_by_user_type/ |  |
| authority_manage.html | authority | 93 | /static/api/user_type.json |  |
| candidate_add.html | candidate | 128 | /candidate/create |  |
| candidate_detail.html | candidate | 163 | /candidate/edit |  |
| candidate_edit.html | candidate | 226 | /candidate/accept/, /candidate/edit, /candidate/reject/ |  |
| candidate_interview.html | candidate | 162 | /candidate/accept/, /candidate/edit, /candidate/reject/, /staff/query/all |  |
| candidate_manage.html | candidate | 335 | /candidate/delete/, /candidate/query_by_name/all, /staff/query_by_staff_id/ | create, delete, query, update |
| dep_add.html | department | 85 | /depart/create |  |
| dep_edit.html | department | 91 | /depart/edit |  |
| dep_manage.html | department | 244 | /depart/del/, /depart/query/all | create, delete, query, update |
| example_add.html | example | 145 | /example/create, /example/parse_example_content |  |
| example_detail.html | example | 125 |  |  |
| example_doing.html | example | 206 | /example_score/create |  |
| example_edit.html | example | 102 | /example/edit |  |
| example_history.html | example | 113 | /example_score/query_by_name/all | query |
| example_manage.html | example | 263 | /example/delete/, /example/query/all | create, delete, query, update |
| index.html | shell | 251 | /account/quit |  |
| login.html | shell | 150 | /account/login, /company/query |  |
| normal_attendance_giving_manage.html | attendance | 322 | /attendance_record/delete/, /attendance_record/get_attend_record_is_pay/, /attendance_record/query/ | create, delete, query, update |
| normal_attendance_history_manage.html | attendance | 312 | /attendance_record/delete/, /attendance_record/get_attend_record_is_pay/, /attendance_record/query_history/ | create, delete, query, update |
| normal_attendance_record_add.html | attendance | 133 | /attendance_record/create |  |
| normal_candidate_edit.html | candidate | 219 | /candidate/accept/, /candidate/edit, /candidate/reject/ |  |
| normal_candidate_manage.html | candidate | 298 | /candidate/delete/, /candidate/query_by_staff_id/ | create, delete, query, update |
| normal_example_history.html | example | 126 | /example_score/query_by_staff_id/ | query |
| normal_notification_manage.html | notification | 261 | /notification/delete/, /notification/query/all | create, delete, query, update |
| normal_recruitment_manage.html | recruitment | 268 | /recruitment/delete/, /recruitment/query/all | create, delete, query, update |
| normal_salary_detail_manage.html | salary | 284 | /salary/delete/, /salary/query/ | create, delete, query, update |
| normal_salary_history_manage.html | salary | 295 | /salary/delete/, /salary_record/query_history/ | create, delete, query, update |
| normal_staff_edit.html | staff | 262 | /depart/query/all, /rank/query/all, /staff/edit, /staff/query/all |  |
| normal_staff_manage.html | staff | 344 | /staff/del/, /staff/query/ | create, delete, query, update |
| password_edit.html | account | 74 | /password/edit |  |
| password_manage.html | account | 143 | /password/query/all | query, update |
| rank_add.html | rank | 71 | /rank/create |  |
| rank_edit.html | rank | 83 | /rank/edit |  |
| rank_manage.html | rank | 191 | /rank/del/, /rank/query/all | create, delete, query, update |
| recruitment_add.html | recruitment | 127 | /recruitment/create |  |
| recruitment_detail.html | recruitment | 132 | /recruitment/edit |  |
| recruitment_edit.html | recruitment | 132 | /recruitment/edit |  |
| recruitment_manage.html | recruitment | 268 | /recruitment/delete/, /recruitment/query/all | create, delete, query, update |
| salary_detail_add.html | salary | 136 | /salary/create |  |
| salary_detail_edit.html | salary | 142 | /salary/edit |  |
| salary_detail_manage.html | salary | 270 | /salary/delete/, /salary/query/all | create, delete, query, update |
| salary_giving_detail.html | salary | 190 | /recruitment/edit |  |
| salary_giving_manage.html | salary | 331 | /salary_record/delete/, /salary_record/pay_salary_record_by_id/, /salary_record/query/all | create, delete, query, update |
| salary_history_manage.html | salary | 281 | /salary/delete/, /salary_record/query_history/all | create, delete, query, update |
| salary_record_detail_add.html | salary | 118 | /salary_record/create |  |
| salary_record_detail_edit.html | salary | 129 | /salary_record/edit |  |
| staff_add.html | staff | 266 | /depart/query/all, /rank/query/all, /staff/create, /staff/query/all |  |
| staff_edit.html | staff | 263 | /depart/query/all, /rank/query/all, /staff/edit, /staff/query/all |  |
| staff_manage.html | staff | 288 | /staff/del/, /staff/query/all | create, delete, query, update |
| staff_query.html | staff | 258 | /depart/query/all, /rank/query/all, /staff/edit, /staff/query/all |  |

## 全部接口（按引用页面数倒序）

| 接口 | 引用页面数 |
| --- | ---: |
| `/staff/query/all` | 8 |
| `/depart/query/all` | 5 |
| `/rank/query/all` | 5 |
| `/attendance_record/get_attend_record_is_pay/` | 5 |
| `/candidate/edit` | 4 |
| `/salary/delete/` | 4 |
| `/attendance_record/delete/` | 4 |
| `/recruitment/edit` | 3 |
| `/candidate/accept/` | 3 |
| `/candidate/reject/` | 3 |
| `/staff/edit` | 3 |
| `/staff/del/` | 3 |
| `/candidate/delete/` | 2 |
| `/notification/query/all` | 2 |
| `/recruitment/query/all` | 2 |
| `/notification/delete/` | 2 |
| `/recruitment/delete/` | 2 |
| `/notification/edit` | 2 |
| `/attendance_record/create` | 2 |
| `/rank/edit` | 1 |
| `/rank/del/` | 1 |
| `/staff/excel_export` | 1 |
| `/static/api/user_type.json` | 1 |
| `/recruitment/create` | 1 |
| `/staff/query/` | 1 |
| `/staff/query_by_staff_id/` | 1 |
| `/password/edit` | 1 |
| `/rank/create` | 1 |
| `/password/query/all` | 1 |
| `/staff/create` | 1 |
| `/salary/query/all` | 1 |
| `/salary/query/` | 1 |
| `/salary_record/edit` | 1 |
| `/salary_record/create` | 1 |
| `/salary_record/delete/` | 1 |
| `/salary_record/pay_salary_record_by_id/` | 1 |
| `/salary_record/query_history/` | 1 |
| `/salary_record/query_history/all` | 1 |
| `/salary/create` | 1 |
| `/salary/edit` | 1 |
| `/salary_record/query/all` | 1 |
| `/authority/edit` | 1 |
| `/attendance_record/query_history/all` | 1 |
| `/attendance_record/query_history/` | 1 |
| `/authority/query_by_user_type/` | 1 |
| `/candidate/create` | 1 |
| `/authority/set_normal/` | 1 |
| `/authority/set_admin/` | 1 |
| `/attendance_record/query/all` | 1 |
| `/attendance_record/approve/query/` | 1 |
| `/account/quit` | 1 |
| `/account/login` | 1 |
| `/attendance_record/approve_accept/` | 1 |
| `/attendance_record/query/` | 1 |
| `/attendance_record/edit` | 1 |
| `/attendance_record/approve_reject/` | 1 |
| `/example/query/all` | 1 |
| `/example/parse_example_content` | 1 |
| `/example/edit` | 1 |
| `/example_score/create` | 1 |
| `/notification/create` | 1 |
| `/example_score/query_by_staff_id/` | 1 |
| `/example_score/query_by_name/all` | 1 |
| `/example/delete/` | 1 |
| `/company/query` | 1 |
| `/candidate/query_by_staff_id/` | 1 |
| `/candidate/query_by_name/all` | 1 |
| `/depart/create` | 1 |
| `/example/create` | 1 |
| `/depart/edit` | 1 |
| `/depart/del/` | 1 |
