package com.example.mybackend.mapper;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.entity.LostFoundItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LostFoundItemMapper {

    List<LostFoundItem> selectPage(@Param("item") LostFoundItem item, @Param("page") PageParam page);

    LostFoundItem selectById(@Param("id") Long id);

    int insert(LostFoundItem item);

    int update(LostFoundItem item);

    int deleteById(@Param("id") Long id);

    List<LostFoundItem> selectExpiredItems(@Param("expireBefore") java.time.LocalDateTime expireBefore);

    Long countByItem(@Param("item") LostFoundItem item);

    Long countByTitleAndUser(@Param("title") String title, @Param("userId") Long userId);

    List<LostFoundItem> selectList(@Param("item") LostFoundItem item);

}
