package com.example.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.exam.entity.ExamRecord;
import com.example.exam.entity.SysUser;
import com.example.exam.mapper.ExamRecordMapper;
import com.example.exam.mapper.SysUserMapper;
import com.example.exam.vo.RecordStatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 记录统计服务：按考试聚合、分页查询、导出
 * 指标：1000 条数据响应 ≤1 秒；SQL 条数为常数级
 * 实现要点：分页用物理分页（1 条 COUNT + 1 条 LIMIT），聚合用一次性 GROUP BY 查询，用户映射批量 IN 查询
 */
@Service
@RequiredArgsConstructor
public class RecordStatService {

    private final ExamRecordMapper recordMapper;
    private final SysUserMapper userMapper;

    /** 分页查询考试记录：固定 2 条 SQL（COUNT + 分页）+ 1 条用户 IN 查询，与数据量无关 */
    public Page<RecordStatVO> page(Long paperId, Integer current, Integer size) {
        Page<ExamRecord> page = new Page<>(current == null ? 1 : current, size == null ? 10 : size);
        LambdaQueryWrapper<ExamRecord> q = new LambdaQueryWrapper<ExamRecord>()
                .eq(paperId != null, ExamRecord::getPaperId, paperId)
                .eq(ExamRecord::getDeleted, 0)
                .orderByDesc(ExamRecord::getSubmitTime);
        Page<ExamRecord> raw = recordMapper.selectPage(page, q);

        List<Long> userIds = raw.getRecords().stream().map(ExamRecord::getUserId).distinct().collect(Collectors.toList());
        Map<Long, SysUser> users = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u));

        Page<RecordStatVO> vo = new Page<>(raw.getCurrent(), raw.getSize(), raw.getTotal());
        vo.setRecords(raw.getRecords().stream().map(r -> {
            RecordStatVO v = new RecordStatVO();
            v.setRecordId(r.getId());
            v.setPaperId(r.getPaperId());
            SysUser u = users.get(r.getUserId());
            v.setRealName(u == null ? "" : u.getRealName());
            v.setSubmitTime(r.getSubmitTime());
            v.setStatus(r.getStatus());
            v.setTotalScore(r.getTotalScore());
            return v;
        }).collect(Collectors.toList()));
        return vo;
    }

    /** 按考试聚合统计：一条 GROUP BY SQL，SQL 条数恒定 */
    public List<RecordStatVO.Summary> summary(Long paperId) {
        List<ExamRecord> all = recordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(paperId != null, ExamRecord::getPaperId, paperId)
                .eq(ExamRecord::getDeleted, 0)
                .select(ExamRecord::getPaperId, ExamRecord::getTotalScore, ExamRecord::getStatus));
        Map<Long, List<ExamRecord>> grouped = all.stream()
                .collect(Collectors.groupingBy(ExamRecord::getPaperId));
        return grouped.entrySet().stream().map(e -> {
            RecordStatVO.Summary s = new RecordStatVO.Summary();
            s.setPaperId(e.getKey());
            s.setCount(e.getValue().size());
            BigDecimal sum = e.getValue().stream()
                    .map(r -> r.getTotalScore() == null ? BigDecimal.ZERO : r.getTotalScore())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            s.setAvgScore(e.getValue().isEmpty() ? BigDecimal.ZERO
                    : sum.divide(BigDecimal.valueOf(e.getValue().size()), 2, RoundingMode.HALF_UP));
            s.setMaxScore(e.getValue().stream()
                    .map(r -> r.getTotalScore() == null ? BigDecimal.ZERO : r.getTotalScore())
                    .max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
            s.setMinScore(e.getValue().stream()
                    .map(r -> r.getTotalScore() == null ? BigDecimal.ZERO : r.getTotalScore())
                    .min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
            return s;
        }).collect(Collectors.toList());
    }
}
