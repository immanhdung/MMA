package com.demo.demo.dto;

import lombok.Data;

@Data
public class PaymentRequestDto {
    private long toWalletId; // The wallet ID from the scanned QR code
    private float amount;
}
