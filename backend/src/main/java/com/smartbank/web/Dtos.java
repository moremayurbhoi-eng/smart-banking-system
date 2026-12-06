package com.smartbank.web;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class Dtos {
    public record RegisterReq(@NotBlank(message = "Full name is required") String fullName,
                              @Email(message = "Enter a valid email") @NotBlank(message = "Email is required") String email,
                              @Size(min = 8, message = "Password must be at least 8 characters") String password) {}
    public record LoginReq(@NotBlank String email, @NotBlank String password) {}
    public record OpenAccountReq(@Pattern(regexp = "SAVINGS|CURRENT", message = "Type must be SAVINGS or CURRENT") String type) {}
    public record DepositReq(@NotNull @DecimalMin(value = "1", message = "Minimum deposit is 1") @DecimalMax(value = "1000000", message = "Maximum deposit is 10,00,000") BigDecimal amount) {}
    public record TransferReq(@NotBlank(message = "Choose a source account") String fromAccount,
                              @NotBlank(message = "Enter the recipient account number") String toAccount,
                              @NotNull @DecimalMin(value = "1", message = "Minimum transfer is 1") BigDecimal amount,
                              @Size(max = 140) String note) {}
    public record StatusReq(@Pattern(regexp = "ACTIVE|FROZEN") String status) {}
}
