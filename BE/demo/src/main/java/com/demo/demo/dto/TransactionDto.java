package com.demo.demo.dto;

import com.demo.demo.enums.TransactionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TransactionDto {
    private long transactionId;
    private long fromWalletId;
    private long toWalletId;
    private float amount;
    private TransactionStatus status;
    private LocalDateTime timestamp;
    private String message;
}
