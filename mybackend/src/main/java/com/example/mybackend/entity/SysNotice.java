package com.example.mybackend.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SysNotice implements Serializable {

    public static final int UNREAD = 0;
    public static final int READ = 1;

    private Long id;
    private Long receiverId;
    private String title;
    private String content;
    private Integer isRead;
    private Long claimRecordId;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    private String receiverName;
}
