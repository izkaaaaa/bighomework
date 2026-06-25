package com.example.mybackend.config;

import com.example.mybackend.service.LostFoundItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@EnableScheduling
public class ItemExpiryJob {

    private final LostFoundItemService lostFoundItemService;

    public ItemExpiryJob(LostFoundItemService lostFoundItemService) {
        this.lostFoundItemService = lostFoundItemService;
    }

    /**
     * 每次有用户登录时检查一次，将发布超过 30 天仍未被认领的物品自动标记为已过期
     */
    @Scheduled(cron = "0 0 2 * * ?")  // 保留注解，防止后续需要恢复为定时任务
    public void expireItems() {
        log.info("开始执行物品过期检查任务...");
        int count = lostFoundItemService.expireBefore(LocalDateTime.now().minusDays(30));
        log.info("物品过期检查完成，共下架 {} 条记录", count);
    }
}
