package com.rafaellucio.coupon.service;

import com.rafaellucio.coupon.domain.Coupon;
import com.rafaellucio.coupon.domain.CouponStatus;
import com.rafaellucio.coupon.dto.CreateCouponRequest;
import com.rafaellucio.coupon.exception.CouponNotFoundException;
import com.rafaellucio.coupon.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CouponServiceTest {

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CouponService couponService;

    private Instant futureDate;

    @BeforeEach
    void setUp() {
        couponRepository.deleteAll();
        futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
    }

    @Test
    @DisplayName("Deve criar cupom com sucesso")
    void shouldCreateCouponSuccessfully() {
        // Arrange
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                "Cupom de teste",
                new BigDecimal("10.50"),
                futureDate.toString(),
                false
        );

        // Act
        Coupon result = couponService.createCoupon(request);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("ABC123", result.getCode());
        assertEquals("Cupom de teste", result.getDescription());
        assertEquals(new BigDecimal("10.50"), result.getDiscountValue());
        assertEquals(CouponStatus.ACTIVE, result.getStatus());
        assertFalse(result.getPublished());
        assertFalse(result.getRedeemed());

        // Verifica persistência no banco
        Coupon savedCoupon = couponRepository.findById(result.getId()).orElseThrow();
        assertEquals(result.getId(), savedCoupon.getId());
    }

    @Test
    @DisplayName("Deve criar cupom publicado quando published é true")
    void shouldCreatePublishedCoupon() {
        // Arrange
        CreateCouponRequest request = new CreateCouponRequest(
                "XYZ789",
                "Cupom publicado",
                new BigDecimal("20.00"),
                futureDate.toString(),
                true
        );

        // Act
        Coupon result = couponService.createCoupon(request);

        // Assert
        assertTrue(result.getPublished());

        // Verifica persistência no banco
        Coupon savedCoupon = couponRepository.findById(result.getId()).orElseThrow();
        assertTrue(savedCoupon.getPublished());
    }

    @Test
    @DisplayName("Deve sanitizar código com caracteres especiais ao criar cupom")
    void shouldSanitizeCodeWithSpecialCharacters() {
        // Arrange
        CreateCouponRequest request = new CreateCouponRequest(
                "AB-C12@3",
                "Cupom de teste",
                new BigDecimal("10.50"),
                futureDate.toString(),
                false
        );

        // Act
        Coupon result = couponService.createCoupon(request);

        // Assert
        assertEquals("ABC123", result.getCode());

        // Verifica persistência no banco
        Coupon savedCoupon = couponRepository.findById(result.getId()).orElseThrow();
        assertEquals("ABC123", savedCoupon.getCode());
    }

    @Test
    @DisplayName("Deve lançar exceção quando valor de desconto está abaixo do mínimo")
    void shouldThrowExceptionWhenDiscountValueBelowMinimum() {
        // Arrange
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                "Cupom de teste",
                new BigDecimal("0.49"),
                futureDate.toString(),
                false
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            couponService.createCoupon(request)
        );

        // Verifica que nada foi salvo no banco
        assertEquals(0, couponRepository.count());
    }

    @Test
    @DisplayName("Deve lançar exceção quando data de expiração está no passado")
    void shouldThrowExceptionWhenExpirationDateInPast() {
        // Arrange
        Instant pastDate = Instant.now().minus(1, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                "Cupom de teste",
                new BigDecimal("10.50"),
                pastDate.toString(),
                false
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            couponService.createCoupon(request)
        );

        // Verifica que nada foi salvo no banco
        assertEquals(0, couponRepository.count());
    }

    @Test
    @DisplayName("Deve buscar cupom por ID com sucesso")
    void shouldGetCouponByIdSuccessfully() {
        // Arrange
        Coupon createdCoupon = Coupon.create(
                "ABC123",
                "Cupom de teste",
                new BigDecimal("10.50"),
                futureDate,
                false
        );
        createdCoupon = couponRepository.save(createdCoupon);

        // Act
        Coupon result = couponService.getCouponById(createdCoupon.getId());

        // Assert
        assertNotNull(result);
        assertEquals(createdCoupon.getId(), result.getId());
        assertEquals("ABC123", result.getCode());
        assertEquals("Cupom de teste", result.getDescription());
    }

    @Test
    @DisplayName("Deve lançar CouponNotFoundException ao buscar cupom inexistente")
    void shouldThrowExceptionWhenGettingNonExistentCoupon() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        assertThrows(CouponNotFoundException.class, () ->
            couponService.getCouponById(nonExistentId)
        );
    }

    @Test
    @DisplayName("Deve deletar cupom com sucesso")
    void shouldDeleteCouponSuccessfully() {
        // Arrange
        Coupon createdCoupon = Coupon.create(
                "ABC123",
                "Cupom de teste",
                new BigDecimal("10.50"),
                futureDate,
                false
        );
        createdCoupon = couponRepository.save(createdCoupon);
        UUID couponId = createdCoupon.getId();

        // Act
        couponService.deleteCoupon(couponId);

        // Assert
        Coupon deletedCoupon = couponRepository.findById(couponId).orElseThrow();
        assertEquals(CouponStatus.DELETED, deletedCoupon.getStatus());
    }

    @Test
    @DisplayName("Deve lançar CouponNotFoundException ao deletar cupom inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentCoupon() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        assertThrows(CouponNotFoundException.class, () ->
            couponService.deleteCoupon(nonExistentId)
        );
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar deletar cupom já deletado")
    void shouldThrowExceptionWhenDeletingAlreadyDeletedCoupon() {
        // Arrange
        Coupon createdCoupon = Coupon.create(
                "ABC123",
                "Cupom de teste",
                new BigDecimal("10.50"),
                futureDate,
                false
        );
        createdCoupon.delete();
        createdCoupon = couponRepository.save(createdCoupon);
        UUID couponId = createdCoupon.getId();

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
            couponService.deleteCoupon(couponId)
        );
    }
}
