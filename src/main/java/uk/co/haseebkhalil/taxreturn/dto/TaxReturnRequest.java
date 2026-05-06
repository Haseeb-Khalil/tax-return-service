package uk.co.haseebkhalil.taxreturn.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.co.haseebkhalil.taxreturn.model.TaxReturnStatus;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxReturnRequest {

    @NotBlank(message = "taxpayerRef is required")
    @Pattern(regexp = "^[A-Z]{2}[0-9]{6}[A-Z]$",
             message = "taxpayerRef must match HMRC NINO style: 2 letters, 6 digits, 1 letter")
    private String taxpayerRef;

    @NotBlank(message = "taxYear is required")
    @Pattern(regexp = "^[0-9]{4}/[0-9]{2}$",
             message = "taxYear must be in format YYYY/YY, e.g. 2025/26")
    private String taxYear;

    @NotNull(message = "totalIncome is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "totalIncome cannot be negative")
    private BigDecimal totalIncome;

    @NotNull(message = "taxDue is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "taxDue cannot be negative")
    private BigDecimal taxDue;

    @NotNull(message = "status is required")
    private TaxReturnStatus status;
}
