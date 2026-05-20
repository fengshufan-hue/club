package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ClubType;
import com.club.mapper.ClubTypeMapper;
import com.club.service.ClubTypeService;
import org.springframework.stereotype.Service;

@Service
public class ClubTypeServiceImpl extends ServiceImpl<ClubTypeMapper, ClubType> implements ClubTypeService {
}
