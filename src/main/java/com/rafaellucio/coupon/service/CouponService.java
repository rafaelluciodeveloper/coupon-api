package com.rafaellucio.coupon.service;

import com.rafaellucio.coupon.domain.Coupon;
import com.rafaellucio.coupon.dto.CreateCouponRequest;
import com.rafaellucio.coupon.exception.CouponNotFoundException;
import com.rafaellucio.coupon.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional
    public Coupon createCoupon(CreateCouponRequest request) {
        Instant expirationDate = Instant.parse(request.expirationDate());

        Coupon coupon = Coupon.create(
                request.code(),
                request.description(),
                request.discountValue(),
                expirationDate,
                request.published()
        );

        return couponRepository.save(coupon);
    }

    @Transactional(readOnly = true)
    public Coupon getCouponById(UUID id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException(id));
    }

    @Transactional
    public void deleteCoupon(UUID id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException(id));

        coupon.delete();
        couponRepository.save(coupon);
    }
}
