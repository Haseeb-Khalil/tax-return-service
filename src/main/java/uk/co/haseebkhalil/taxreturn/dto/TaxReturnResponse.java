package uk.co.haseebkhalil.taxreturn.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.co.haseebkhalil.taxreturn.model.TaxReturn;
import uk.co.haseebkhalil.taxreturn.model.TaxReturnStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxReturnResponse {

    private Long id;
    private String taxpayerRef;
    private String taxYear;
    private BigDecimal totalIncome;
    private BigDecimal taxDue;
    private TaxReturnStatus status;
    private Instant submittedAt;

    public static TaxReturnResponse fromEntity(TaxReturn entity) {
        return TaxReturnResponse.builder()
                .id(entity.getId())
                .taxpayerRef(entity.getTaxpayerRef())
                .taxYear(entity.getTaxYear())
                .totalIncome(entity.getTotalIncome())
                .taxDue(entity.getTaxDue())
                .status(entity.getStatus())
                .submittedAt(entity.getSubmittedAt())
                .build();
    }
}
