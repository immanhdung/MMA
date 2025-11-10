package com.demo.demo.dto;

import lombok.Data;

@Data
public class UpdateFaceRequest {
    private String email;
    private String faceImageUrl;
}
