package com.example.mybackend.service.impl;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.entity.SysNotice;
import com.example.mybackend.mapper.SysNoticeMapper;
import com.example.mybackend.service.SysNoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysNoticeServiceImpl implements SysNoticeService {

    private final SysNoticeMapper sysNoticeMapper;

    public SysNoticeServiceImpl(SysNoticeMapper sysNoticeMapper) {
        this.sysNoticeMapper = sysNoticeMapper;
    }

    @Override
    public PageResult<SysNotice> pageByReceiver(Long receiverId, PageParam page) {
        List<SysNotice> list = sysNoticeMapper.selectPage(receiverId, page);
        Long total = sysNoticeMapper.countByReceiver(receiverId);
        return PageResult.build(list, total, page.getPageNum(), page.getPageSize());
    }

    @Override
    public void markRead(Long id) {
        sysNoticeMapper.updateReadStatus(id, SysNotice.READ);
    }
}
