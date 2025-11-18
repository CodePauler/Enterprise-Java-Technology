package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private String name;
    private String imageUrl;
    private LocalDateTime createTime;
}
