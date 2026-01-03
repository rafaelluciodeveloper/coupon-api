package com.rafaellucio.coupon.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coupon")
public class Coupon {

    @Id
    private UUID id;

    @Column(nullable = false, length = 6)
    private String code;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(name = "expiration_date", nullable = false)
    private Instant expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CouponStatus status;

    @Column(nullable = false)
    private Boolean published;

    @Column(nullable = false)
    private Boolean redeemed;

    protected Coupon() {
    }

    private Coupon(String code, String description, BigDecimal discountValue, Instant expirationDate, Boolean published) {
        this.id = UUID.randomUUID();
        this.code = sanitizeCode(code);
        this.description = description;
        this.discountValue = discountValue;
        this.expirationDate = expirationDate;
        this.status = CouponStatus.ACTIVE;
        this.published = published != null ? published : false;
        this.redeemed = false;
        validate();
    }

    public static Coupon create(String code, String description, BigDecimal discountValue, Instant expirationDate, Boolean published) {
        return new Coupon(code, description, discountValue, expirationDate, published);
    }

    private String sanitizeCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Código não pode ser nulo");
        }
        String sanitized = code.replaceAll("[^a-zA-Z0-9]", "");
        if (sanitized.length() != 6) {
            throw new IllegalArgumentException("Código deve ter exatamente 6 caracteres alfanuméricos após remover caracteres especiais");
        }
        return sanitized;
    }

    private void validate() {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Descrição não pode ser nula ou vazia");
        }
        if (discountValue == null) {
            throw new IllegalArgumentException("Valor de desconto não pode ser nulo");
        }
        if (discountValue.compareTo(new BigDecimal("0.5")) < 0) {
            throw new IllegalArgumentException("Valor de desconto deve ser no mínimo 0.5");
        }
        if (expirationDate == null) {
            throw new IllegalArgumentException("Data de expiração não pode ser nula");
        }
        if (expirationDate.isBefore(Instant.now())) {
            throw new IllegalArgumentException("Data de expiração não pode estar no passado");
        }
    }

    public void delete() {
        if (this.status == CouponStatus.DELETED) {
            throw new IllegalStateException("Cupom já está deletado");
        }
        this.status = CouponStatus.DELETED;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public Instant getExpirationDate() {
        return expirationDate;
    }

    public CouponStatus getStatus() {
        return status;
    }

    public Boolean getPublished() {
        return published;
    }

    public Boolean getRedeemed() {
        return redeemed;
    }
}
