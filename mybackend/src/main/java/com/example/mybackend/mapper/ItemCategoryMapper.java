package com.example.mybackend.mapper;

import com.example.mybackend.entity.ItemCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ItemCategoryMapper {

    List<ItemCategory> selectAll();

    ItemCategory selectById(@Param("id") Long id);

    int insert(ItemCategory category);

    int update(ItemCategory category);

    int deleteById(@Param("id") Long id);
}
