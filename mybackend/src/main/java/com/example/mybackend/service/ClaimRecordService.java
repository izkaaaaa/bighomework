package com.example.mybackend.service;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.entity.ClaimRecord;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.entity.SysNotice;

public interface ClaimRecordService {

    PageResult<ClaimRecord> pageByItem(Long itemId, PageParam page);

    PageResult<ClaimRecord> pageByClaimant(Long claimantId, PageParam page);

    PageResult<ClaimRecord> pagePending(PageParam page);

    ClaimRecord apply(SysUser user, Long itemId, String proof);

    ClaimRecord approve(Long adminId, Long id);

    ClaimRecord audit(SysUser user, Long id, Integer status);

    ClaimRecord audit(SysUser user, Long id, Integer status, String reason);

    SysNotice buildNotice(Long receiverId, String title, String content);
}
