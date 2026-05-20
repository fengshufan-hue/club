package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ClubInfo;
import com.club.mapper.ClubInfoMapper;
import com.club.service.ClubInfoService;
import org.springframework.stereotype.Service;

@Service
public class ClubInfoServiceImpl extends ServiceImpl<ClubInfoMapper, ClubInfo> implements ClubInfoService {
}
