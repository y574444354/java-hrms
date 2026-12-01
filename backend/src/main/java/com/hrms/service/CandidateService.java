package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.common.PageResult;
import com.hrms.common.BizException;
import com.hrms.common.QueryFailException;
import com.hrms.dto.CandidateCreateDTO;
import com.hrms.dto.CandidateEditDTO;
import com.hrms.entity.Candidate;
import com.hrms.mapper.CandidateMapper;

import org.springframework.stereotype.Service;

/** 候选人业务，与 go 版 service/candidate.go 对应。状态：0 面试中 / 1 拒绝 / 2 录取。 */
@Service
public class CandidateService {

    private final CandidateMapper candidateMapper;

    public CandidateService(CandidateMapper candidateMapper) {
        this.candidateMapper = candidateMapper;
    }

    public void create(CandidateCreateDTO dto) {
        Candidate c = new Candidate();
        c.setCandidateId("candidate_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        c.setStaffId(dto.getStaffId());
        c.setName(dto.getName());
        c.setJobName(dto.getJobName());
        c.setEduLevel(dto.getEduLevel());
        c.setMajor(dto.getMajor());
        c.setExperience(dto.getExperience());
        c.setDescribe(dto.getDescribe());
        c.setEmail(dto.getEmail());
        c.setStatus(0L);
        candidateMapper.insert(c);
    }

    public void edit(CandidateEditDTO dto) {
        candidateMapper.update(null, new UpdateWrapper<Candidate>()
                .set("staff_id", dto.getStaffId())
                .set("name", dto.getName())
                .set("job_name", dto.getJobName())
                .set("edu_level", dto.getEduLevel())
                .set("major", dto.getMajor())
                .set("experience", dto.getExperience())
                .set("describe", dto.getDescribe())
                .set("email", dto.getEmail())
                .set("evaluation", dto.getEvaluation())
                .eq("id", dto.getId()));
    }

    public void delete(String candidateId) {
        candidateMapper.update(null, new UpdateWrapper<Candidate>()
                .set("deleted_at", LocalDate.now())
                .eq("candidate_id", candidateId));
    }

    public PageResult<Candidate> queryByName(String name, Integer page, Integer limit) {
        String filter = ("all".equals(name) || name == null || name.isBlank()) ? null : name;
        return page(filter, null, page, limit);
    }

    public PageResult<Candidate> queryByStaffId(String staffId, Integer page, Integer limit) {
        String filter = ("all".equals(staffId) || staffId == null || staffId.isBlank()) ? null : staffId;
        return page(null, filter, page, limit);
    }

    /** 拒绝：面试中 → 已拒绝。 */
    public void reject(Long id) {
        decide(id, CandidateStatus.REJECTED);
    }

    /** 录取：面试中 → 已录取。 */
    public void accept(Long id) {
        decide(id, CandidateStatus.HIRED);
    }

    /** 状态机守卫：只有面试中的候选人可以被处理。 */
    private void decide(Long id, CandidateStatus target) {
        Candidate candidate = candidateMapper.selectById(id);
        if (candidate == null) {
            throw new QueryFailException("候选人不存在: " + id);
        }
        if (!CandidateStatus.from(candidate.getStatus()).canDecide()) {
            throw new BizException("该候选人已处理，不能重复操作");
        }
        candidateMapper.update(null, new UpdateWrapper<Candidate>()
                .set("status", target.code())
                .eq("id", id)
                .eq("status", CandidateStatus.INTERVIEWING.code()));
    }

    private PageResult<Candidate> page(String name, String staffId, Integer page, Integer limit) {
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<Candidate> rows = candidateMapper.page(name, staffId, offset, size);
        return PageResult.emptyAs2000(rows, candidateMapper.total(name, staffId));
    }
}
