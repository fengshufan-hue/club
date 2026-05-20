package com.club.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.club.entity.AttendanceRecord;
import com.club.mapper.AttendanceRecordMapper;
import com.club.service.AttendanceRecordService;
import org.springframework.stereotype.Service;

@Service
public class AttendanceRecordServiceImpl extends ServiceImpl<AttendanceRecordMapper, AttendanceRecord> implements AttendanceRecordService {
}
