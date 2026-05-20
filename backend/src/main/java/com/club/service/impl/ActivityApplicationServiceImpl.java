package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ActivityApplication;
import com.club.mapper.ActivityApplicationMapper;
import com.club.service.ActivityApplicationService;
import org.springframework.stereotype.Service;

@Service
public class ActivityApplicationServiceImpl extends ServiceImpl<ActivityApplicationMapper, ActivityApplication> implements ActivityApplicationService {
}
