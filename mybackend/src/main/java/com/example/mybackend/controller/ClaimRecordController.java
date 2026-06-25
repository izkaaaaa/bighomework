package com.example.mybackend.controller;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.common.Result;
import com.example.mybackend.entity.ClaimRecord;
import com.example.mybackend.entity.SysUser;
import com.example.mybackend.service.ClaimRecordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimRecordController {

    private final ClaimRecordService claimRecordService;

    public ClaimRecordController(ClaimRecordService claimRecordService) {
        this.claimRecordService = claimRecordService;
    }

    @GetMapping("/item/{itemId}")
    public Result<PageResult<ClaimRecord>> itemClaims(@PathVariable Long itemId, PageParam pageParam) {
        return Result.ok(claimRecordService.pageByItem(itemId, pageParam));
    }

    @GetMapping("/pending")
    public Result<PageResult<ClaimRecord>> pendingClaims(PageParam pageParam) {
        return Result.ok(claimRecordService.pagePending(pageParam));
    }

    @GetMapping("/my")
    public Result<PageResult<ClaimRecord>> myClaims(HttpServletRequest request, PageParam pageParam) {
        SysUser user = currentUser(request);
        return Result.ok(claimRecordService.pageByClaimant(user.getId(), pageParam));
    }

    @PostMapping
    public Result<ClaimRecord> apply(HttpServletRequest request, @Valid @RequestBody ClaimRequest requestBody) {
        SysUser user = currentUser(request);
        return Result.ok(claimRecordService.apply(user, requestBody.itemId(), requestBody.proof()));
    }

    @PutMapping("/{id}/approve")
    public Result<ClaimRecord> approve(HttpServletRequest request, @PathVariable Long id) {
        SysUser user = currentUser(request);
        return Result.ok(claimRecordService.audit(user, id, ClaimRecord.STATUS_APPROVED));
    }

    @PutMapping("/{id}/reject")
    public Result<ClaimRecord> reject(HttpServletRequest request,
                                       @PathVariable Long id,
                                       @RequestBody(required = false) RejectRequest body) {
        SysUser user = currentUser(request);
        String reason = body != null ? body.reason() : null;
        return Result.ok(claimRecordService.audit(user, id, ClaimRecord.STATUS_REJECTED, reason));
    }

    public record ClaimRequest(@NotBlank(message = "证明材料不能为空") String proof,
                               @NotNull(message = "物品ID不能为空") Long itemId) {}

    public record RejectRequest(String reason) {}

    private SysUser currentUser(HttpServletRequest request) {
        SysUser user = new SysUser();
        user.setId((Long) request.getAttribute("userId"));
        user.setUsername((String) request.getAttribute("username"));
        user.setRole((Integer) request.getAttribute("role"));
        return user;
    }
}
