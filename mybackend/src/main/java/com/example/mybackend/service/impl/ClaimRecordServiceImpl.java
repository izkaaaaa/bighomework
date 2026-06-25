package com.example.mybackend.service.impl;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.common.ResultCode;
import com.example.mybackend.entity.ClaimRecord;
import com.example.mybackend.entity.LostFoundItem;
import com.example.mybackend.entity.SysNotice;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.exception.BusinessException;
import com.example.mybackend.mapper.ClaimRecordMapper;
import com.example.mybackend.mapper.LostFoundItemMapper;
import com.example.mybackend.mapper.SysNoticeMapper;
import com.example.mybackend.service.ClaimRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClaimRecordServiceImpl implements ClaimRecordService {

    private final ClaimRecordMapper claimRecordMapper;
    private final LostFoundItemMapper lostFoundItemMapper;
    private final SysNoticeMapper sysNoticeMapper;

    public ClaimRecordServiceImpl(ClaimRecordMapper claimRecordMapper,
                                   LostFoundItemMapper lostFoundItemMapper,
                                   SysNoticeMapper sysNoticeMapper) {
        this.claimRecordMapper = claimRecordMapper;
        this.lostFoundItemMapper = lostFoundItemMapper;
        this.sysNoticeMapper = sysNoticeMapper;
    }

    @Override
    public PageResult<ClaimRecord> pageByItem(Long itemId, PageParam page) {
        ClaimRecord query = new ClaimRecord();
        query.setItemId(itemId);
        List<ClaimRecord> list = claimRecordMapper.selectPage(query, page);
        Long total = claimRecordMapper.countPendingByItem(itemId);
        return PageResult.build(list, total, page.getPageNum(), page.getPageSize());
    }

    @Override
    public PageResult<ClaimRecord> pageByClaimant(Long claimantId, PageParam page) {
        ClaimRecord query = new ClaimRecord();
        query.setClaimantId(claimantId);
        List<ClaimRecord> list = claimRecordMapper.selectPage(query, page);
        for (ClaimRecord record : list) {
            SysNotice notice = sysNoticeMapper.selectByClaimRecordId(record.getId());
            if (notice != null) {
                record.setNoticeContent(notice.getContent());
            }
        }
        Long total = claimRecordMapper.countByClaimant(claimantId);
        return PageResult.build(list, total, page.getPageNum(), page.getPageSize());
    }

    @Override
    public PageResult<ClaimRecord> pagePending(PageParam page) {
        List<ClaimRecord> list = claimRecordMapper.selectPendingPage(page);
        Long total = claimRecordMapper.countAllPending();
        return PageResult.build(list, total, page.getPageNum(), page.getPageSize());
    }

    @Override
    @Transactional
    public ClaimRecord apply(SysUser user, Long itemId, String proof) {
        LostFoundItem item = lostFoundItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "物品信息不存在");
        }
        if (item.getStatus() != LostFoundItem.STATUS_PENDING) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该物品当前状态不允许申请认领");
        }
        if (item.getUserId().equals(user.getId())) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "不能认领自己发布的物品");
        }
        List<ClaimRecord> existingList = claimRecordMapper.selectByItemAndClaimant(itemId, user.getId(), null);
        if (existingList != null && !existingList.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "您已提交过认领申请，请勿重复提交");
        }
        ClaimRecord record = new ClaimRecord();
        record.setItemId(itemId);
        record.setClaimantId(user.getId());
        record.setProof(proof);
        record.setStatus(ClaimRecord.STATUS_PENDING);
        claimRecordMapper.insert(record);
        return claimRecordMapper.selectById(record.getId());
    }

    @Override
    public ClaimRecord approve(Long adminId, Long id) {
        SysUser admin = new SysUser();
        admin.setId(adminId);
        admin.setRole(1);
        return audit(admin, id, ClaimRecord.STATUS_APPROVED);
    }

    @Override
    @Transactional
    public ClaimRecord audit(SysUser user, Long id, Integer status) {
        return audit(user, id, status, null);
    }

    @Override
    @Transactional
    public ClaimRecord audit(SysUser user, Long id, Integer status, String reason) {
        if (!user.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅管理员可执行审核操作");
        }
        ClaimRecord record = claimRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "认领记录不存在");
        }
        if (record.getStatus() != ClaimRecord.STATUS_PENDING) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "该申请已被审核，请勿重复操作");
        }
        record.setStatus(status);
        record.setAuditTime(LocalDateTime.now());
        claimRecordMapper.update(record);

        LostFoundItem item = lostFoundItemMapper.selectById(record.getItemId());

        if (status == ClaimRecord.STATUS_APPROVED) {
            item.setStatus(LostFoundItem.STATUS_CLAIMED);
            lostFoundItemMapper.update(item);
        }

        String noticeTitle = status == ClaimRecord.STATUS_APPROVED ? "认领申请已通过" : "认领申请已被驳回";
        String noticeContent;
        if (status == ClaimRecord.STATUS_APPROVED) {
            noticeContent = "恭喜！您对物品「" + item.getTitle() + "」的认领申请已通过。" +
                    "发布者联系方式：" + (item.getPublisherPhone() != null ? item.getPublisherPhone() : "暂无") +
                    "，请及时联系发布者完成交接。";
        } else {
            noticeContent = "抱歉！您对物品「" + item.getTitle() + "」的认领申请已被驳回。" +
                    (reason != null && !reason.isBlank() ? " 驳回原因：" + reason : "");
        }
        SysNotice claimantNotice = buildNotice(record.getClaimantId(), noticeTitle, noticeContent);
        claimantNotice.setClaimRecordId(record.getId());
        sysNoticeMapper.insert(claimantNotice);

        if (status == ClaimRecord.STATUS_APPROVED) {
            SysNotice publisherNotice = buildPublisherNotice(
                    item,
                    "物品已被认领",
                    "您发布的「" + item.getTitle() + "」已有认领申请通过，请及时与认领人完成交接。"
            );
            publisherNotice.setClaimRecordId(record.getId());
            sysNoticeMapper.insert(publisherNotice);
        }

        return claimRecordMapper.selectById(id);
    }

    @Override
    public SysNotice buildNotice(Long receiverId, String title, String content) {
        SysNotice notice = new SysNotice();
        notice.setReceiverId(receiverId);
        notice.setTitle(title);
        notice.setContent(content);
        notice.setIsRead(SysNotice.UNREAD);
        return notice;
    }

    private SysNotice buildPublisherNotice(LostFoundItem item, String title, String content) {
        return buildNotice(item.getUserId(), title, content);
    }
}
