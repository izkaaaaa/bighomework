package com.example.mybackend.controller;

import com.example.mybackend.common.PageParam;
import com.example.mybackend.common.PageResult;
import com.example.mybackend.common.Result;
import com.example.mybackend.entity.SysNotice;
import com.example.mybackend.service.SysNoticeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notices")
public class SysNoticeController {

    private final SysNoticeService sysNoticeService;

    public SysNoticeController(SysNoticeService sysNoticeService) {
        this.sysNoticeService = sysNoticeService;
    }

    @GetMapping("/me")
    public Result<PageResult<SysNotice>> myNotices(HttpServletRequest request, PageParam pageParam) {
        Long receiverId = (Long) request.getAttribute("userId");
        return Result.ok(sysNoticeService.pageByReceiver(receiverId, pageParam));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        sysNoticeService.markRead(id);
        return Result.ok();
    }
}
