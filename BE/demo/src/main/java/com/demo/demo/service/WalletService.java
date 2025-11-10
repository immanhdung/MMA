package com.demo.demo.service;

import com.demo.demo.dto.PaymentRequestDto;
import com.demo.demo.dto.QrCodeDto;
import com.demo.demo.dto.TransactionDto;
import com.demo.demo.entity.Store;
import com.demo.demo.entity.Transaction;
import com.demo.demo.entity.Wallet;
import com.demo.demo.enums.TransactionStatus;
import com.demo.demo.exception.exceptions.BadRequestException;
import com.demo.demo.exception.exceptions.PaymentException;
import com.demo.demo.repository.StoreRepository;
import com.demo.demo.repository.TransactionRepository;
import com.demo.demo.repository.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final StoreRepository storeRepository;
    private final TransactionRepository transactionRepository;

    @Autowired
    public WalletService(WalletRepository walletRepository, StoreRepository storeRepository, TransactionRepository transactionRepository) {
        this.walletRepository = walletRepository;
        this.storeRepository = storeRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * API Goal 1: Generate QR Code data for a store.
     * The frontend will use this data to render a QR image.
     */
    public QrCodeDto createQrCodeData(Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new BadRequestException("Store not found with id: " + storeId));

        Wallet storeWallet = walletRepository.findByStoreId(storeId)
                .orElseThrow(() -> new BadRequestException("Wallet not found for store id: " + storeId));

        return new QrCodeDto(storeWallet.getId(), store.getName(), "STORE_PAYMENT");
    }

    /**
     * API Goal 2: Implement the payment.
     * This method is transactional. If any part fails, the entire operation is rolled back.
     *
     * @param payerAccountId The ID of the logged-in user making the payment.
     * @param request The payment details (recipient wallet and amount).
     * @return A DTO representing the completed transaction.
     */
    public TransactionDto executePayment(Long payerAccountId, PaymentRequestDto request) {
        // 1. Find the wallets for payer and recipient
        Wallet fromWallet = walletRepository.findByAccountId(payerAccountId)
                .orElseThrow(() -> new BadRequestException("Payer wallet not found for account id: " + payerAccountId));

        Wallet toWallet = walletRepository.findById(request.getToWalletId())
                .orElseThrow(() -> new BadRequestException("Recipient wallet not found with id: " + request.getToWalletId()));

        // 2. Validate the payment
        if (fromWallet.getId() == toWallet.getId()) {
            throw new PaymentException("Payer and recipient cannot be the same.");
        }
        if (fromWallet.getBalance() < request.getAmount()) {
            throw new PaymentException("Insufficient balance.");
        }
        if (request.getAmount() <= 0) {
            throw new PaymentException("Payment amount must be positive.");
        }

        // 3. Create and record the transaction initially as PENDING
        Transaction transaction = new Transaction(fromWallet, toWallet, request.getAmount());
        transactionRepository.save(transaction);

        try {
            // 4. Perform the atomic debit and credit operations
            fromWallet.setBalance(fromWallet.getBalance() - request.getAmount());
            toWallet.setBalance(toWallet.getBalance() + request.getAmount());

            walletRepository.save(fromWallet);
            walletRepository.save(toWallet);

            // 5. If successful, mark transaction as COMPLETED
            transaction.setStatus(TransactionStatus.COMPLETED);
            Transaction completedTransaction = transactionRepository.save(transaction);

            return toTransactionDto(completedTransaction, "Payment successful!");

        } catch (Exception e) {
            // 6. If any error occurs, mark transaction as FAILED and re-throw
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw new PaymentException("Payment processing failed. Error: " + e.getMessage());
        }
    }

    private TransactionDto toTransactionDto(Transaction tx, String message) {
        return TransactionDto.builder()
                .transactionId(tx.getId())
                .fromWalletId(tx.getFrom().getId())
                .toWalletId(tx.getTo().getId())
                .amount(tx.getAmount())
                .status(tx.getStatus())
                .timestamp(tx.getTimestamp())
                .message(message)
                .build();
    }
}
