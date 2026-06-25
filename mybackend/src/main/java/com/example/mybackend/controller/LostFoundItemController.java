package com.example.mybackend.controller;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.common.Result;
import com.example.mybackend.entity.LostFoundItem;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.service.LostFoundItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/items")
public class LostFoundItemController {

    private final LostFoundItemService lostFoundItemService;

    public LostFoundItemController(LostFoundItemService lostFoundItemService) {
        this.lostFoundItemService = lostFoundItemService;
    }

    @GetMapping
    public Result<PageResult<LostFoundItem>> page(LostFoundItem query, PageParam pageParam) {
        return Result.ok(lostFoundItemService.page(query, pageParam));
    }

    @GetMapping("/{id}")
    public Result<LostFoundItem> detail(@PathVariable Long id) {
        return Result.ok(lostFoundItemService.detail(id));
    }

    @PostMapping
    public Result<LostFoundItem> create(HttpServletRequest request, @Valid @RequestBody LostFoundItem item) {
        SysUser user = currentUser(request);
        return Result.ok(lostFoundItemService.create(user, item));
    }

    @PutMapping("/{id}")
    public Result<LostFoundItem> update(HttpServletRequest request,
                                        @PathVariable Long id,
                                        @Valid @RequestBody LostFoundItem item) {
        SysUser user = currentUser(request);
        return Result.ok(lostFoundItemService.update(user, id, item));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        SysUser user = currentUser(request);
        lostFoundItemService.delete(user, id);
        return Result.ok();
    }

    @GetMapping("/expired")
    public Result<List<LostFoundItem>> expired(@RequestParam(defaultValue = "30") int days) {
        LocalDateTime expireBefore = LocalDateTime.now().minusDays(days);
        return Result.ok(lostFoundItemService.listExpired(expireBefore));
    }

    @GetMapping("/recommend")
    public Result<List<LostFoundItem>> recommend(HttpServletRequest request) {
        SysUser user = currentUser(request);
        return Result.ok(lostFoundItemService.recent(user.getId(), 20));
    }

    private SysUser currentUser(HttpServletRequest request) {
        SysUser user = new SysUser();
        user.setId((Long) request.getAttribute("userId"));
        user.setUsername((String) request.getAttribute("username"));
        user.setRole((Integer) request.getAttribute("role"));
        user.setRealName((String) request.getAttribute("realName"));
        return user;
    }
}
