package exchange.easy.api.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class Requests {
    private Requests() {
    }

    public record Login(@NotBlank @Email String email, @NotBlank String password) {
    }

    public record VerifyOtp(@NotBlank @Email String email, @NotBlank @Size(min = 6, max = 6) String otp) {
    }

    public record NewCustomer(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank String phone,
            String email,
            boolean bvnOnFile
    ) {
    }

    public record FundExng(@NotNull @Min(1) Long amountMinor, String note) {
    }

    public record CardRequest() {
    }

    public record SpendAuth(@NotNull @Min(1) Long amountMinor) {
    }

    public record CreateCollect(
            @NotNull Long customerId,
            @NotNull @Min(1) Long amountMinor,
            @NotBlank String merchantName
    ) {
    }

    public record VerifyCollect(@NotBlank @Size(min = 6, max = 6) String otp) {
    }
}
