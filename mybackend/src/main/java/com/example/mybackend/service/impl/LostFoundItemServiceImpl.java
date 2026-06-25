package com.example.mybackend.service.impl;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.common.ResultCode;
import com.example.mybackend.entity.LostFoundItem;
import com.example.mybackend.entity.SysNotice;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.exception.BusinessException;
import com.example.mybackend.mapper.LostFoundItemMapper;
import com.example.mybackend.mapper.SysNoticeMapper;
import com.example.mybackend.service.LostFoundItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LostFoundItemServiceImpl implements LostFoundItemService {

    private final LostFoundItemMapper lostFoundItemMapper;
    private final SysNoticeMapper sysNoticeMapper;

    public LostFoundItemServiceImpl(LostFoundItemMapper lostFoundItemMapper, SysNoticeMapper sysNoticeMapper) {
        this.lostFoundItemMapper = lostFoundItemMapper;
        this.sysNoticeMapper = sysNoticeMapper;
    }

    @Override
    public PageResult<LostFoundItem> page(LostFoundItem query, PageParam page) {
        List<LostFoundItem> list = lostFoundItemMapper.selectPage(query, page);
        long total = lostFoundItemMapper.countByItem(query);
        return PageResult.build(list, total, page.getPageNum(), page.getPageSize());
    }

    @Override
    public LostFoundItem detail(Long id) {
        LostFoundItem item = lostFoundItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "物品信息不存在");
        }
        return item;
    }

    @Override
    @Transactional
    public LostFoundItem create(SysUser user, LostFoundItem item) {
        Long dup = lostFoundItemMapper.countByTitleAndUser(item.getTitle(), user.getId());
        if (dup != null && dup > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "您已发布过相同标题的物品，请勿重复发布");
        }
        item.setUserId(user.getId());
        item.setStatus(LostFoundItem.STATUS_PENDING);
        lostFoundItemMapper.insert(item);
        return lostFoundItemMapper.selectById(item.getId());
    }

    @Override
    @Transactional
    public LostFoundItem update(SysUser user, Long id, LostFoundItem item) {
        LostFoundItem existing = lostFoundItemMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "物品信息不存在");
        }
        if (!existing.getUserId().equals(user.getId()) && !user.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权修改他人发布的物品");
        }
        if (existing.getStatus() == LostFoundItem.STATUS_CLAIMED) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "已认领的物品不允许修改");
        }
        item.setId(id);
        item.setUserId(existing.getUserId());
        lostFoundItemMapper.update(item);
        return lostFoundItemMapper.selectById(id);
    }

    @Override
    @Transactional
    public void delete(SysUser user, Long id) {
        LostFoundItem existing = lostFoundItemMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "物品信息不存在");
        }
        if (!existing.getUserId().equals(user.getId()) && !user.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "无权删除他人发布的物品");
        }
        lostFoundItemMapper.deleteById(id);
    }

    @Override
    public List<LostFoundItem> listExpired(LocalDateTime expireBefore) {
        return lostFoundItemMapper.selectExpiredItems(expireBefore);
    }

    @Override
    public List<LostFoundItem> recent(Long userId, int limit) {
        LostFoundItem query = new LostFoundItem();
        query.setStatus(LostFoundItem.STATUS_PENDING);
        PageParam page = new PageParam();
        page.setPageNum(1);
        page.setPageSize(limit);
        return lostFoundItemMapper.selectPage(query, page);
    }

    @Override
    @Transactional
    public int expireBefore(LocalDateTime expireBefore) {
        List<LostFoundItem> expired = lostFoundItemMapper.selectExpiredItems(expireBefore);
        int count = 0;
        for (LostFoundItem item : expired) {
            LostFoundItem update = new LostFoundItem();
            update.setId(item.getId());
            update.setStatus(LostFoundItem.STATUS_EXPIRED);
            lostFoundItemMapper.update(update);

            SysNotice notice = new SysNotice();
            notice.setReceiverId(item.getUserId());
            if (item.getUserId() == null) {
                continue;
            }
            notice.setTitle("物品已自动下架");
            notice.setContent("您发布的「" + item.getTitle() + "」已超过 30 天未被人认领，已自动下架。如需重新发布请前往大厅操作。");
            notice.setIsRead(SysNotice.UNREAD);
            sysNoticeMapper.insert(notice);

            count++;
        }
        return count;
    }
}
