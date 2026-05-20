package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ActivityResult;
import com.club.mapper.ActivityResultMapper;
import com.club.service.ActivityResultService;
import org.springframework.stereotype.Service;

@Service
public class ActivityResultServiceImpl extends ServiceImpl<ActivityResultMapper, ActivityResult> implements ActivityResultService {
}
