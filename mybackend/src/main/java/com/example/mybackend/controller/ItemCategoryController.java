package com.example.mybackend.controller;

import com.example.mybackend.common.Result;
import com.example.mybackend.entity.ItemCategory;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.exception.BusinessException;
import com.example.mybackend.service.ItemCategoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class ItemCategoryController {

    private final ItemCategoryService categoryService;

    public ItemCategoryController(ItemCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public Result<List<ItemCategory>> list() {
        return Result.ok(categoryService.listAll());
    }

    @GetMapping("/{id}")
    public Result<ItemCategory> get(@PathVariable Long id) {
        return Result.ok(categoryService.getById(id));
    }

    @PostMapping
    public Result<ItemCategory> create(HttpServletRequest request, @RequestBody ItemCategory category) {
        SysUser user = currentUser(request);
        if (!user.isAdmin()) {
            throw new BusinessException(403, "无权限");
        }
        return Result.ok(categoryService.create(category));
    }

    @PutMapping("/{id}")
    public Result<ItemCategory> update(HttpServletRequest request,
                                       @PathVariable Long id,
                                       @RequestBody ItemCategory category) {
        SysUser user = currentUser(request);
        if (!user.isAdmin()) {
            throw new BusinessException(403, "无权限");
        }
        return Result.ok(categoryService.update(id, category));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        SysUser user = currentUser(request);
        if (!user.isAdmin()) {
            throw new BusinessException(403, "无权限");
        }
        categoryService.delete(id);
        return Result.ok();
    }

    private SysUser currentUser(HttpServletRequest request) {
        SysUser user = new SysUser();
        user.setId((Long) request.getAttribute("userId"));
        user.setRole((Integer) request.getAttribute("role"));
        return user;
    }
}
