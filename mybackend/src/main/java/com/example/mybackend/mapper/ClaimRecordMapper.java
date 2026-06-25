package com.example.mybackend.mapper;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.entity.ClaimRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClaimRecordMapper {

    List<ClaimRecord> selectPage(@Param("record") ClaimRecord record, @Param("page") PageParam page);

    ClaimRecord selectById(@Param("id") Long id);

    List<ClaimRecord> selectByItemAndClaimant(@Param("itemId") Long itemId,
                                        @Param("claimantId") Long claimantId,
                                        @Param("excludeStatus") Integer excludeStatus);

    int insert(ClaimRecord record);

    int update(ClaimRecord record);

    int deleteById(@Param("id") Long id);

    Long countPendingByItem(@Param("itemId") Long itemId);

    Long countByClaimant(@Param("claimantId") Long claimantId);

    List<ClaimRecord> selectPendingPage(@Param("page") PageParam page);

    Long countAllPending();
}
