package com.pro100user.task.bet_on_wheels.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record BetRequest(
        @NotBlank(message = "Car must be provided")
        String car,

        @Positive(message = "Amount must be positive")
        int amount
) {
}
