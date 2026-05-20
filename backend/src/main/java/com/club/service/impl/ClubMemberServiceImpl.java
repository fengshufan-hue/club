package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.ClubMember;
import com.club.mapper.ClubMemberMapper;
import com.club.service.ClubMemberService;
import org.springframework.stereotype.Service;

@Service
public class ClubMemberServiceImpl extends ServiceImpl<ClubMemberMapper, ClubMember> implements ClubMemberService {
}
