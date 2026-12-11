package com.zhimian.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhimian.job.entity.JobApplication;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface JobApplicationMapper extends BaseMapper<JobApplication> {
}