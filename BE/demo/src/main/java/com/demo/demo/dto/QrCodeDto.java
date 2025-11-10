package com.demo.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QrCodeDto {
    private long walletId;
    private String storeName;
    private String type = "STORE_PAYMENT";
}
