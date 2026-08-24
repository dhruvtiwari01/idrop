package com.idrop.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotBlank String pickupAddress,
        double pickupLat,
        double pickupLng,
        @NotBlank String dropAddress,
        double dropLat,
        double dropLng,
        @NotNull @DecimalMin("1.0") BigDecimal amount,
        @Min(1) int itemCount) { }
