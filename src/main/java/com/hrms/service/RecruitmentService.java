package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.dto.RecruitmentCreateDTO;
import com.hrms.dto.RecruitmentEditDTO;
import com.hrms.entity.Recruitment;
import com.hrms.mapper.RecruitmentMapper;

import org.springframework.stereotype.Service;

/** 招聘业务，与 go 版 service/recruitment.go 对应。 */
@Service
public class RecruitmentService {

    private final RecruitmentMapper recruitmentMapper;

    public RecruitmentService(RecruitmentMapper recruitmentMapper) {
        this.recruitmentMapper = recruitmentMapper;
    }

    public record Page(int code, long total, List<Recruitment> rows) {
    }

    public void create(RecruitmentCreateDTO dto) {
        Recruitment r = new Recruitment();
        r.setRecruitmentId("recruitment_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        r.setJobName(dto.getJobName());
        r.setJobType(dto.getJobType());
        r.setBaseLocation(dto.getBaseLocation());
        r.setBaseSalary(dto.getBaseSalary());
        r.setEduLevel(dto.getEduLevel());
        r.setExperience(dto.getExperience());
        r.setDescribe(dto.getDescribe());
        r.setEmail(dto.getEmail());
        recruitmentMapper.insert(r);
    }

    public void edit(RecruitmentEditDTO dto) {
        recruitmentMapper.update(null, new UpdateWrapper<Recruitment>()
                .set("job_name", dto.getJobName())
                .set("job_type", dto.getJobType())
                .set("base_location", dto.getBaseLocation())
                .set("base_salary", dto.getBaseSalary())
                .set("edu_level", dto.getEduLevel())
                .set("experience", dto.getExperience())
                .set("describe", dto.getDescribe())
                .set("email", dto.getEmail())
                .eq("id", dto.getId()));
    }

    public void delete(String recruitmentId) {
        recruitmentMapper.update(null, new UpdateWrapper<Recruitment>()
                .set("deleted_at", LocalDate.now())
                .eq("recruitment_id", recruitmentId));
    }

    public Page query(String jobName, Integer page, Integer limit) {
        String filter = ("all".equals(jobName) || jobName == null || jobName.isBlank()) ? null : jobName;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<Recruitment> rows = recruitmentMapper.page(filter, offset, size);
        return new Page(2000, recruitmentMapper.total(filter), rows);
    }
}
