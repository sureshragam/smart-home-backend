package com.suresh.smarthome.inventory.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.suresh.smarthome.inventory.dto.request.CreatePurchaseRequest;
import com.suresh.smarthome.inventory.dto.response.PurchaseResponse;
import com.suresh.smarthome.inventory.service.IotPurchaseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory/purchases")
@RequiredArgsConstructor
@Tag(
        name = "IoT Purchases",
        description = "APIs for recording component purchases and updating inventory stock."
)
public class IotPurchaseController {

    private final IotPurchaseService purchaseService;

    @Operation(summary = "Create a draft purchase")
    @PostMapping
    public ResponseEntity<PurchaseResponse> createPurchase(
            @Valid @RequestBody CreatePurchaseRequest request) {

        PurchaseResponse response = purchaseService.createPurchase(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all purchases")
    @GetMapping
    public List<PurchaseResponse> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }

    @Operation(summary = "Get previously used stores")
    @GetMapping("/stores")
    public List<String> getStores() {
        return purchaseService.getStores();
    }

    @Operation(summary = "Get purchase by ID")
    @GetMapping("/{id}")
    public PurchaseResponse getPurchase(@PathVariable Long id) {
        return purchaseService.getPurchase(id);
    }

    @Operation(
            summary = "Complete a purchase",
            description = "Completes a draft purchase and records its quantities as stock movements."
    )
    @PostMapping("/{id}/complete")
    public PurchaseResponse completePurchase(@PathVariable Long id) {
        return purchaseService.completePurchase(id);
    }
}
