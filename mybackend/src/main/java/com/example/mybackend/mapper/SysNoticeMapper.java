package com.example.mybackend.mapper;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.entity.SysNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysNoticeMapper {

    List<SysNotice> selectPage(@Param("receiverId") Long receiverId, @Param("page") PageParam page);

    Long countByReceiver(@Param("receiverId") Long receiverId);

    SysNotice selectById(@Param("id") Long id);

    SysNotice selectByClaimRecordId(@Param("claimRecordId") Long claimRecordId);

    int insert(SysNotice notice);

    int updateReadStatus(@Param("id") Long id, @Param("isRead") Integer isRead);

    int deleteById(@Param("id") Long id);
}
