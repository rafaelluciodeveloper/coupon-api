package com.rafaellucio.coupon.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class CouponTest {

    @Test
    @DisplayName("Should create a valid coupon with all required fields")
    void shouldCreateValidCoupon() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Boolean published = true;

        // Act
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, published);

        // Assert
        assertNotNull(coupon.getId());
        assertEquals("ABC123", coupon.getCode());
        assertEquals(description, coupon.getDescription());
        assertEquals(discountValue, coupon.getDiscountValue());
        assertEquals(expirationDate, coupon.getExpirationDate());
        assertEquals(CouponStatus.ACTIVE, coupon.getStatus());
        assertTrue(coupon.getPublished());
        assertFalse(coupon.getRedeemed());
    }

    @Test
    @DisplayName("Should sanitize code by removing special characters")
    void shouldSanitizeCodeRemovingSpecialCharacters() {
        // Arrange
        String code = "AB-C12@3";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, false);

        // Assert
        assertEquals("ABC123", coupon.getCode());
    }

    @Test
    @DisplayName("Should throw exception when code has less than 6 alphanumeric characters")
    void shouldThrowExceptionWhenCodeHasLessThan6Characters() {
        // Arrange
        String code = "ABC12";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, description, discountValue, expirationDate, false)
        );
    }

    @Test
    @DisplayName("Should throw exception when code has more than 6 alphanumeric characters after sanitization")
    void shouldThrowExceptionWhenCodeHasMoreThan6Characters() {
        // Arrange
        String code = "ABCD1234";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, description, discountValue, expirationDate, false)
        );
    }

    @Test
    @DisplayName("Should throw exception when discount value is less than 0.5")
    void shouldThrowExceptionWhenDiscountValueIsLessThanMinimum() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("0.49");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, description, discountValue, expirationDate, false)
        );
    }

    @Test
    @DisplayName("Should accept discount value of exactly 0.5")
    void shouldAcceptDiscountValueOfExactlyHalf() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("0.5");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, false);

        // Assert
        assertNotNull(coupon);
        assertEquals(new BigDecimal("0.5"), coupon.getDiscountValue());
    }

    @Test
    @DisplayName("Should throw exception when expiration date is in the past")
    void shouldThrowExceptionWhenExpirationDateIsInThePast() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().minus(1, ChronoUnit.DAYS);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, description, discountValue, expirationDate, false)
        );
    }

    @Test
    @DisplayName("Should throw exception when code is null")
    void shouldThrowExceptionWhenCodeIsNull() {
        // Arrange
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(null, description, discountValue, expirationDate, false)
        );
    }

    @Test
    @DisplayName("Should throw exception when description is null or empty")
    void shouldThrowExceptionWhenDescriptionIsNullOrEmpty() {
        // Arrange
        String code = "ABC123";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, null, discountValue, expirationDate, false)
        );
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, "", discountValue, expirationDate, false)
        );
        assertThrows(IllegalArgumentException.class, () ->
            Coupon.create(code, "   ", discountValue, expirationDate, false)
        );
    }

    @Test
    @DisplayName("Should set published to false when null is provided")
    void shouldSetPublishedToFalseWhenNullProvided() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, null);

        // Assert
        assertFalse(coupon.getPublished());
    }

    @Test
    @DisplayName("Should delete coupon successfully")
    void shouldDeleteCouponSuccessfully() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, false);

        // Act
        coupon.delete();

        // Assert
        assertEquals(CouponStatus.DELETED, coupon.getStatus());
    }

    @Test
    @DisplayName("Should throw exception when trying to delete an already deleted coupon")
    void shouldThrowExceptionWhenDeletingAlreadyDeletedCoupon() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, false);
        coupon.delete();

        // Act & Assert
        assertThrows(IllegalStateException.class, coupon::delete);
    }

    @Test
    @DisplayName("Should initialize redeemed as false")
    void shouldInitializeRedeemedAsFalse() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, true);

        // Assert
        assertFalse(coupon.getRedeemed());
    }

    @Test
    @DisplayName("Should initialize status as ACTIVE")
    void shouldInitializeStatusAsActive() {
        // Arrange
        String code = "ABC123";
        String description = "Test coupon";
        BigDecimal discountValue = new BigDecimal("10.50");
        Instant expirationDate = Instant.now().plus(30, ChronoUnit.DAYS);

        // Act
        Coupon coupon = Coupon.create(code, description, discountValue, expirationDate, false);

        // Assert
        assertEquals(CouponStatus.ACTIVE, coupon.getStatus());
    }
}
