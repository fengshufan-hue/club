package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ClubAdmin;
import com.club.mapper.ClubAdminMapper;
import com.club.service.ClubAdminService;
import org.springframework.stereotype.Service;

@Service
public class ClubAdminServiceImpl extends ServiceImpl<ClubAdminMapper, ClubAdmin> implements ClubAdminService {
}
