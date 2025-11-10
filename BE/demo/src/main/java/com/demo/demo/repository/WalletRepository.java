package com.demo.demo.repository;

import com.demo.demo.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByStoreId(Long storeId);
    Optional<Wallet> findByAccountId(Long accountId);
}
