package com.example.mybackend.service;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.entity.SysNotice;

public interface SysNoticeService {

    PageResult<SysNotice> pageByReceiver(Long receiverId, PageParam page);

    void markRead(Long id);
}
