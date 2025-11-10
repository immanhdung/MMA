package com.demo.demo.api;

import com.demo.demo.dto.QrCodeDto;
import com.demo.demo.dto.StoreDto;
import com.demo.demo.service.StoreService;
import com.demo.demo.service.WalletService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "api")
public class StoreController {
    private final StoreService storeService;
    private final WalletService walletService;

    @Autowired
    public StoreController(StoreService storeService, WalletService walletService) {
        this.storeService = storeService;
        this.walletService = walletService;
    }

    /**
     * POST /api/stores
     * Create a new store and associate it with an event.
     */
    @PostMapping("/stores")
    public ResponseEntity<StoreDto> createStore(@RequestBody StoreDto storeDto) {
        StoreDto createdStore = storeService.createStore(storeDto);
        return new ResponseEntity<>(createdStore, HttpStatus.CREATED);
    }

    /**
     * GET /api/stores/{id}
     * Get a single store by its ID.
     */
    @GetMapping("/stores/{id}")
    public ResponseEntity<StoreDto> getStoreById(@PathVariable("id") Long id) {
        StoreDto storeDto = storeService.getStoreById(id);
        return ResponseEntity.ok(storeDto);
    }

    /**
     * GET /api/events/{eventId}/stores
     * Get all stores associated with a specific event.
     */
    @GetMapping("/events/{eventId}/stores")
    public ResponseEntity<List<StoreDto>> getStoresByEvent(@PathVariable("eventId") Long eventId) {
        List<StoreDto> stores = storeService.getStoresByEventId(eventId);
        return ResponseEntity.ok(stores);
    }

    /**
     * PUT /api/stores/{id}
     * Update an existing store's details.
     */
    @PutMapping("/stores/{id}")
    public ResponseEntity<StoreDto> updateStore(@PathVariable("id") Long id, @RequestBody StoreDto storeDto) {
        StoreDto updatedStore = storeService.updateStore(id, storeDto);
        return ResponseEntity.ok(updatedStore);
    }

    /**
     * DELETE /api/stores/{id}
     * Delete a store by its ID.
     */
    @DeleteMapping("/stores/{id}")
    public ResponseEntity<Void> deleteStore(@PathVariable("id") Long id) {
        storeService.deleteStore(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT); // Standard response for successful deletion
    }

    @GetMapping("/{storeId}/qr-code")
    public ResponseEntity<QrCodeDto> getStoreQrCode(@PathVariable Long storeId) {
        QrCodeDto qrCodeData = walletService.createQrCodeData(storeId);
        return ResponseEntity.ok(qrCodeData);
    }
}
