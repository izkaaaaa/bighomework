package com.example.mybackend.service;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.entity.LostFoundItem;
import com.example.mybackend.entity.SysUser;

import java.time.LocalDateTime;
import java.util.List;

public interface LostFoundItemService {

    PageResult<LostFoundItem> page(LostFoundItem query, PageParam page);

    LostFoundItem detail(Long id);

    LostFoundItem create(SysUser user, LostFoundItem item);

    LostFoundItem update(SysUser user, Long id, LostFoundItem item);

    void delete(SysUser user, Long id);

    List<LostFoundItem> listExpired(LocalDateTime expireBefore);

    List<LostFoundItem> recent(Long userId, int limit);

    int expireBefore(LocalDateTime expireBefore);
}
