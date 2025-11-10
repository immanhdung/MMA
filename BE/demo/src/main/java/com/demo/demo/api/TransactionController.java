package com.demo.demo.api;

import com.demo.demo.dto.PaymentRequestDto;
import com.demo.demo.dto.TransactionDto;
import com.demo.demo.service.WalletService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "api")
public class TransactionController {
    private final WalletService walletService;

    @Autowired
    public TransactionController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/pay")
    public ResponseEntity<TransactionDto> makePayment(
            @RequestBody PaymentRequestDto paymentRequest,
            @AuthenticationPrincipal /* MyUserDetails */ Long currentUserId) { // <-- Get user from security context

        // In a real app, you get the user ID from the JWT token or session.
        // For demonstration, let's hardcode a payer ID.
        // REMOVE THIS IN PRODUCTION:
        if (currentUserId == null) {
            currentUserId = 1L; // Assuming user with Account ID 1 is paying.
        }

        TransactionDto result = walletService.executePayment(currentUserId, paymentRequest);
        return ResponseEntity.ok(result);
    }
}
