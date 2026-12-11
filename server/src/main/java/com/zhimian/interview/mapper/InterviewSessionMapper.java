package com.zhimian.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhimian.interview.entity.InterviewSession;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InterviewSessionMapper extends BaseMapper<InterviewSession> {
}