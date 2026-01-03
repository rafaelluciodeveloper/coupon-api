package com.rafaellucio.coupon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateCouponRequest(
        @NotBlank(message = "Código é obrigatório")
        String code,

        @NotBlank(message = "Descrição é obrigatória")
        String description,

        @NotNull(message = "Valor de desconto é obrigatório")
        BigDecimal discountValue,

        @NotBlank(message = "Data de expiração é obrigatória")
        String expirationDate,

        Boolean published
) {
}
