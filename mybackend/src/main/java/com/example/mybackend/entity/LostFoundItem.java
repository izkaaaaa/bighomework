package com.example.mybackend.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class LostFoundItem implements Serializable {

    public static final int TYPE_LOST = 0;
    public static final int TYPE_FOUND = 1;

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_CLAIMED = 1;
    public static final int STATUS_EXPIRED = 2;

    private Long id;
    private Long userId;
    private Long categoryId;
    private String title;
    private String description;
    private String location;
    private String imagePath;
    private Integer type;
    private Integer status;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishTime;

    private String publisherName;
    private String publisherPhone;
    private String categoryName;
    private Integer claimCount;
}
