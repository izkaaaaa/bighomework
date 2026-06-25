package com.example.mybackend.service.impl;

import com.example.mybackend.common.ResultCode;
import com.example.mybackend.entity.ItemCategory;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.exception.BusinessException;
import com.example.mybackend.mapper.ItemCategoryMapper;
import com.example.mybackend.service.ItemCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemCategoryServiceImpl implements ItemCategoryService {

    private final ItemCategoryMapper categoryMapper;

    public ItemCategoryServiceImpl(ItemCategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<ItemCategory> listAll() {
        return categoryMapper.selectAll();
    }

    @Override
    public ItemCategory getById(Long id) {
        ItemCategory cat = categoryMapper.selectById(id);
        if (cat == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "分类不存在");
        }
        return cat;
    }

    @Override
    @Transactional
    public ItemCategory create(ItemCategory category) {
        categoryMapper.insert(category);
        return categoryMapper.selectById(category.getId());
    }

    @Override
    @Transactional
    public ItemCategory update(Long id, ItemCategory category) {
        if (categoryMapper.selectById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "分类不存在");
        }
        category.setId(id);
        categoryMapper.update(category);
        return categoryMapper.selectById(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (categoryMapper.selectById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "分类不存在");
        }
        categoryMapper.deleteById(id);
    }
}
