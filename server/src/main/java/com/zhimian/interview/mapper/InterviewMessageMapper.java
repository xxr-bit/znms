package com.zhimian.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhimian.interview.entity.InterviewMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InterviewMessageMapper extends BaseMapper<InterviewMessage> {
}