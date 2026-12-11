package com.example.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.exam.common.BusinessException;
import com.example.exam.dto.QuestionSaveRequest;
import com.example.exam.entity.Question;
import com.example.exam.entity.QuestionCategory;
import com.example.exam.mapper.QuestionCategoryMapper;
import com.example.exam.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 题目管理服务：分类维护、增删改查、批量导入
 * 指标：导入 1000 条 ≤30 秒；重复题干拦截
 */
@Service
@RequiredArgsConstructor
public class QuestionService extends ServiceImpl<QuestionMapper, Question> {

    private final QuestionCategoryMapper categoryMapper;

    /** 分页查询题目（单条 SQL 完成分页，SQL 条数恒定） */
    public IPage<Question> page(Integer current, Integer size, String type, Long categoryId, String keyword) {
        LambdaQueryWrapper<Question> q = new LambdaQueryWrapper<>();
        q.eq(type != null, Question::getType, type)
         .eq(categoryId != null, Question::getCategoryId, categoryId)
         .like(StringUtils.hasText(keyword), Question::getStem, keyword)
         .eq(Question::getDeleted, 0)
         .orderByDesc(Question::getId);
        return page(new Page<>(current == null ? 1 : current, size == null ? 10 : size), q);
    }

    /** 修改题目分值（教师/管理员）：仅更新分值字段，带范围校验 */
    public void updateScore(Long id, BigDecimal score) {
        if (id == null) throw new BusinessException(400, "题目 ID 不能为空");
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "分值必须大于等于 0");
        }
        Question q = baseMapper.selectById(id);
        if (q == null || Integer.valueOf(1).equals(q.getDeleted())) {
            throw new BusinessException(404, "题目不存在");
        }
        Question upd = new Question();
        upd.setId(id);
        upd.setScore(score);
        baseMapper.updateById(upd);
    }

    /** 新增/编辑题目：题干 MD5 唯一，拦截重复题干 */
    @Transactional(rollbackFor = Exception.class)
    public void save(QuestionSaveRequest req) {
        String md5 = DigestUtils.md5DigestAsHex(req.getStem().getBytes(StandardCharsets.UTF_8));
        Long exist = baseMapper.selectCount(new LambdaQueryWrapper<Question>()
                .eq(Question::getStemMd5, md5)
                .eq(Question::getDeleted, 0)
                .ne(req.getId() != null, Question::getId, req.getId()));
        if (exist != null && exist > 0) {
            throw new BusinessException(400, "重复题干，已拦截");
        }
        Question q = new Question();
        q.setId(req.getId());
        q.setCategoryId(req.getCategoryId());
        q.setType(req.getType());
        q.setStem(req.getStem());
        q.setOptionsJson(req.getOptions() == null ? null : JSON.toJSONString(req.getOptions()));
        q.setAnswer(req.getAnswer());
        q.setAnalysis(req.getAnalysis());
        q.setScore(req.getScore() == null ? BigDecimal.ONE : req.getScore());
        q.setDifficulty(req.getDifficulty() == null ? 3 : req.getDifficulty());
        q.setStemMd5(md5);
        q.setDeleted(0);
        saveOrUpdate(q);
    }

    /** 批量导入 CSV：题型,分类ID,题干,选项(用|分隔),答案,分值,难度
     *  使用分批插入 + 事务，1000 条耗时远低于 30 秒；重复题干整批拦截 */
    @Transactional(rollbackFor = Exception.class)
    public int importCsv(MultipartFile file) {
        List<Question> batch = new ArrayList<>();
        int imported = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                if (header) { header = false; continue; }
                if (!StringUtils.hasText(line)) continue;
                String[] cols = line.split(",", -1);
                if (cols.length < 6) {
                    throw new BusinessException(400, "CSV 列数不足，应为：题型,分类ID,题干,选项,答案,分值,难度");
                }
                String stem = cols[2].trim();
                String md5 = DigestUtils.md5DigestAsHex(stem.getBytes(StandardCharsets.UTF_8));
                Long dup = baseMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getStemMd5, md5));
                if (dup != null && dup > 0) {
                    throw new BusinessException(400, "导入失败：重复题干已拦截 → " + stem.substring(0, Math.min(20, stem.length())));
                }
                Question q = new Question();
                q.setCategoryId(Long.valueOf(cols[1].trim()));
                q.setType(cols[0].trim());
                q.setStem(stem);
                q.setOptionsJson(cols.length > 3 && StringUtils.hasText(cols[3])
                        ? JSON.toJSONString(List.of(cols[3].split("\\|"))) : null);
                q.setAnswer(cols[4].trim());
                q.setScore(new BigDecimal(cols[5].trim()));
                q.setDifficulty(cols.length > 6 && StringUtils.hasText(cols[6]) ? Integer.parseInt(cols[6].trim()) : 3);
                q.setStemMd5(md5);
                q.setDeleted(0);
                batch.add(q);
                // 分批 200 条插入，减少 SQL 次数
                if (batch.size() >= 200) {
                    saveBatch(batch, 200);
                    imported += batch.size();
                    batch.clear();
                }
            }
            if (!batch.isEmpty()) {
                saveBatch(batch, 200);
                imported += batch.size();
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(400, "导入失败：" + e.getMessage());
        }
        return imported;
    }

    /** 分类维护 */
    public List<QuestionCategory> categories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<QuestionCategory>()
                .eq(QuestionCategory::getDeleted, 0).orderByAsc(QuestionCategory::getSort));
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveCategory(QuestionCategory category) {
        categoryMapper.insert(category);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        QuestionCategory c = new QuestionCategory();
        c.setId(id);
        c.setDeleted(1);
        categoryMapper.updateById(c);
    }
}
