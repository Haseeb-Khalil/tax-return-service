package uk.co.haseebkhalil.taxreturn.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "tax_returns")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 16)
    private String taxpayerRef;

    @Column(nullable = false, length = 9)
    private String taxYear;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalIncome;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal taxDue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TaxReturnStatus status;

    @Column(nullable = false, updatable = false)
    private Instant submittedAt;
}
