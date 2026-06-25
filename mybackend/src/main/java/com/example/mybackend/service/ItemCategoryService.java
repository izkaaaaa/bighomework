package com.example.mybackend.service;

import com.example.mybackend.entity.ItemCategory;

import java.util.List;

public interface ItemCategoryService {

    List<ItemCategory> listAll();

    ItemCategory getById(Long id);

    ItemCategory create(ItemCategory category);

    ItemCategory update(Long id, ItemCategory category);

    void delete(Long id);
}
