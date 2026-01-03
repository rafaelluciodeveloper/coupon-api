package com.rafaellucio.coupon.dto;

import com.rafaellucio.coupon.domain.Coupon;
import com.rafaellucio.coupon.domain.CouponStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record CouponResponse(
        UUID id,
        String code,
        String description,
        BigDecimal discountValue,
        String expirationDate,
        CouponStatus status,
        Boolean published,
        Boolean redeemed
) {
    public static CouponResponse from(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountValue(),
                coupon.getExpirationDate().toString(),
                coupon.getStatus(),
                coupon.getPublished(),
                coupon.getRedeemed()
        );
    }
}
