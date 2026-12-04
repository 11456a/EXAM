package com.example.exam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.exam.entity.QuestionCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface QuestionCategoryMapper extends BaseMapper<QuestionCategory> {
}
