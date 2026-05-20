package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.Advisor;
import com.club.mapper.AdvisorMapper;
import com.club.service.AdvisorService;
import org.springframework.stereotype.Service;

@Service
public class AdvisorServiceImpl extends ServiceImpl<AdvisorMapper, Advisor> implements AdvisorService {
}
