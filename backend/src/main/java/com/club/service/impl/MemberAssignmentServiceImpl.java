package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.MemberAssignment;
import com.club.mapper.MemberAssignmentMapper;
import com.club.service.MemberAssignmentService;
import org.springframework.stereotype.Service;

@Service
public class MemberAssignmentServiceImpl extends ServiceImpl<MemberAssignmentMapper, MemberAssignment> implements MemberAssignmentService {
}
