package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ActivityBudget;
import com.club.mapper.ActivityBudgetMapper;
import com.club.service.ActivityBudgetService;
import org.springframework.stereotype.Service;

@Service
public class ActivityBudgetServiceImpl extends ServiceImpl<ActivityBudgetMapper, ActivityBudget> implements ActivityBudgetService {
}
