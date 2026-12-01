# 端点覆盖矩阵

> 由 `scripts/coverage-matrix.mjs` 生成，勿手改。

| 端点 | 后端 e2e | 前端 e2e | 差分 |
| --- | :---: | :---: | :---: |
| `POST /account/login` | Y | - | Y |
| `POST /account/quit` | - | - | - |
| `POST /attendance_record/create` | Y | - | Y |
| `POST /attendance_record/edit` | - | - | Y |
| `DELETE /attendance_record/delete/{attendanceId}` | - | - | Y |
| `GET /attendance_record/query_history/{staffId}` | - | - | - |
| `GET /attendance_record/query_history_by_name/{staffName}` | - | - | - |
| `GET /attendance_record/get_attend_record_is_pay/{staffId}/{date}` | - | - | - |
| `GET /attendance_record/approve/query/{leaderStaffId}` | Y | - | - |
| `GET /attendance_record/approve_accept/{attendId}` | Y | - | Y |
| `GET /attendance_record/approve_reject/{attendId}` | Y | - | Y |
| `POST /authority/create` | Y | - | - |
| `POST /authority/edit` | - | - | - |
| `GET /authority/query_by_user_type/{userType}` | - | - | - |
| `POST /authority/query_by_user_type_and_model` | Y | - | - |
| `POST /authority/set_admin/{staffId}` | Y | - | - |
| `POST /authority/set_normal/{staffId}` | Y | - | - |
| `POST /candidate/create` | Y | - | Y |
| `POST /candidate/edit` | - | - | - |
| `DELETE /candidate/delete/{candidateId}` | - | - | - |
| `GET /candidate/query_by_name/{name}` | Y | - | Y |
| `GET /candidate/query_by_staff_id/{staffId}` | - | - | - |
| `GET /candidate/reject/{id}` | Y | - | Y |
| `GET /candidate/accept/{id}` | Y | - | Y |
| `GET /company/query` | Y | - | - |
| `POST /depart/create` | Y | - | Y |
| `POST /depart/edit` | - | - | Y |
| `DELETE /depart/del/{depId}` | Y | - | Y |
| `POST /example/parse_example_content` | Y | - | - |
| `GET /example/render_example/{id}` | Y | - | - |
| `POST /example/create` | Y | Y | - |
| `POST /example/edit` | - | - | - |
| `DELETE /example/delete/{exampleId}` | - | - | - |
| `POST /example_score/create` | Y | - | - |
| `GET /example_score/query_by_name/{name}` | - | - | - |
| `GET /example_score/query_by_staff_id/{staffId}` | Y | - | - |
| `GET /message/query/{staffId}` | Y | - | - |
| `GET /message/unread_count/{staffId}` | Y | - | - |
| `POST /message/read/{id}` | Y | - | - |
| `POST /message/read_all/{staffId}` | Y | - | - |
| `POST /notification/create` | Y | Y | Y |
| `POST /notification/edit` | Y | - | Y |
| `DELETE /notification/delete/{noticeId}` | Y | - | Y |
| `POST /password/edit` | Y | - | - |
| `GET /ping` | - | - | - |
| `POST /rank/create` | Y | - | Y |
| `POST /rank/edit` | - | - | - |
| `DELETE /rank/del/{rankId}` | Y | - | Y |
| `POST /recruitment/create` | - | - | - |
| `POST /recruitment/edit` | - | - | - |
| `DELETE /recruitment/delete/{recruitmentId}` | - | - | - |
| `POST /salary/create` | Y | - | Y |
| `POST /salary/edit` | - | - | - |
| `DELETE /salary/delete/{salaryId}` | - | - | - |
| `GET /salary_record/query_history/{staffId}` | - | - | - |
| `GET /salary_record/get_salary_record_is_pay_by_id/{id}` | Y | - | Y |
| `GET /salary_record/pay_salary_record_by_id/{id}` | Y | - | Y |
| `POST /staff/create` | Y | Y | Y |
| `POST /staff/edit` | Y | - | Y |
| `DELETE /staff/del/{staffId}` | Y | - | Y |
| `GET /staff/query_by_name/{staffName}` | Y | - | - |
| `GET /staff/query_by_dep/{depName}` | - | - | - |
| `GET /staff/query_by_staff_id/{staffId}` | Y | - | Y |

## 汇总

- 端点总数：63
- 有后端 e2e：39
- 有前端 e2e：3
- 有差分用例：25
