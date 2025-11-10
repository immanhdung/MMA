package com.demo.demo.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class RegisterResponseDto {
    private long id;
    private long accountId;
    private long eventId;
    private Date checkInTime;
    private List<String> images;
}
