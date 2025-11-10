package com.demo.demo.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostImageRequestDto {
    private List<String> imageUrls;
}
