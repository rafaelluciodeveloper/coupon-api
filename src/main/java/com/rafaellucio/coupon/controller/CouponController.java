package com.rafaellucio.coupon.controller;

import com.rafaellucio.coupon.domain.Coupon;
import com.rafaellucio.coupon.dto.CreateCouponRequest;
import com.rafaellucio.coupon.dto.CouponResponse;
import com.rafaellucio.coupon.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/coupon")
@Tag(name = "coupon", description = "Coupon API")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @PostMapping
    @Operation(summary = "Create a new coupon")
    @ApiResponse(responseCode = "201", description = "Coupon created successfully")
    public ResponseEntity<CouponResponse> createCoupon(@Valid @RequestBody CreateCouponRequest request) {
        Coupon coupon = couponService.createCoupon(request);
        CouponResponse response = CouponResponse.from(coupon);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a coupon by ID")
    @ApiResponse(responseCode = "200", description = "Coupon found successfully")
    @ApiResponse(responseCode = "404", description = "Coupon not found")
    public ResponseEntity<CouponResponse> getCouponById(@PathVariable UUID id) {
        Coupon coupon = couponService.getCouponById(id);
        CouponResponse response = CouponResponse.from(coupon);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon (soft delete)")
    @ApiResponse(responseCode = "204", description = "Coupon deleted successfully")
    public ResponseEntity<Void> deleteCoupon(@PathVariable UUID id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.noContent().build();
    }
}
