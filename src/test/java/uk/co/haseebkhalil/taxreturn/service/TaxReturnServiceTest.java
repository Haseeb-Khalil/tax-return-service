package uk.co.haseebkhalil.taxreturn.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnRequest;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnResponse;
import uk.co.haseebkhalil.taxreturn.exception.DuplicateTaxReturnException;
import uk.co.haseebkhalil.taxreturn.exception.TaxReturnNotFoundException;
import uk.co.haseebkhalil.taxreturn.model.TaxReturn;
import uk.co.haseebkhalil.taxreturn.model.TaxReturnStatus;
import uk.co.haseebkhalil.taxreturn.repository.TaxReturnRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaxReturnService unit tests")
class TaxReturnServiceTest {

    @Mock
    private TaxReturnRepository repository;

    @InjectMocks
    private TaxReturnService service;

    private TaxReturnRequest validRequest;
    private TaxReturn savedEntity;

    @BeforeEach
    void setUp() {
        validRequest = TaxReturnRequest.builder()
                .taxpayerRef("AB123456C")
                .taxYear("2025/26")
                .totalIncome(new BigDecimal("48000.00"))
                .taxDue(new BigDecimal("7486.00"))
                .status(TaxReturnStatus.SUBMITTED)
                .build();

        savedEntity = TaxReturn.builder()
                .id(1L)
                .taxpayerRef("AB123456C")
                .taxYear("2025/26")
                .totalIncome(new BigDecimal("48000.00"))
                .taxDue(new BigDecimal("7486.00"))
                .status(TaxReturnStatus.SUBMITTED)
                .submittedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("create persists a new tax return when no duplicate exists")
    void createPersistsWhenNoDuplicate() {
        when(repository.findByTaxpayerRefAndTaxYear("AB123456C", "2025/26")).thenReturn(Optional.empty());
        when(repository.save(any(TaxReturn.class))).thenReturn(savedEntity);

        TaxReturnResponse response = service.create(validRequest);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTaxpayerRef()).isEqualTo("AB123456C");
        assertThat(response.getStatus()).isEqualTo(TaxReturnStatus.SUBMITTED);
        verify(repository, times(1)).save(any(TaxReturn.class));
    }

    @Test
    @DisplayName("create throws DuplicateTaxReturnException when one already exists for that taxpayer and year")
    void createRejectsDuplicate() {
        when(repository.findByTaxpayerRefAndTaxYear("AB123456C", "2025/26")).thenReturn(Optional.of(savedEntity));

        assertThatThrownBy(() -> service.create(validRequest))
                .isInstanceOf(DuplicateTaxReturnException.class)
                .hasMessageContaining("AB123456C")
                .hasMessageContaining("2025/26");

        verify(repository, never()).save(any(TaxReturn.class));
    }

    @Test
    @DisplayName("findAll returns all tax returns")
    void findAllReturnsList() {
        when(repository.findAll()).thenReturn(List.of(savedEntity));

        List<TaxReturnResponse> all = service.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getTaxpayerRef()).isEqualTo("AB123456C");
    }

    @Test
    @DisplayName("findById returns the tax return when present")
    void findByIdReturnsWhenPresent() {
        when(repository.findById(1L)).thenReturn(Optional.of(savedEntity));

        TaxReturnResponse response = service.findById(1L);

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("findById throws TaxReturnNotFoundException when missing")
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(TaxReturnNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("findByTaxpayer returns all returns for a taxpayer")
    void findByTaxpayerReturnsList() {
        when(repository.findByTaxpayerRef("AB123456C")).thenReturn(List.of(savedEntity));

        List<TaxReturnResponse> results = service.findByTaxpayer("AB123456C");

        assertThat(results).hasSize(1);
    }

    @Test
    @DisplayName("update mutates an existing tax return")
    void updateMutatesExisting() {
        when(repository.findById(1L)).thenReturn(Optional.of(savedEntity));
        when(repository.save(any(TaxReturn.class))).thenAnswer(inv -> inv.getArgument(0));

        TaxReturnRequest updateRequest = TaxReturnRequest.builder()
                .taxpayerRef("AB123456C")
                .taxYear("2025/26")
                .totalIncome(new BigDecimal("50000.00"))
                .taxDue(new BigDecimal("7886.00"))
                .status(TaxReturnStatus.PROCESSED)
                .build();

        TaxReturnResponse response = service.update(1L, updateRequest);

        assertThat(response.getTotalIncome()).isEqualByComparingTo("50000.00");
        assertThat(response.getStatus()).isEqualTo(TaxReturnStatus.PROCESSED);
    }

    @Test
    @DisplayName("update throws when id does not exist")
    void updateThrowsWhenMissing() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(404L, validRequest))
                .isInstanceOf(TaxReturnNotFoundException.class);
    }

    @Test
    @DisplayName("delete removes an existing tax return")
    void deleteRemovesExisting() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("delete throws when id does not exist")
    void deleteThrowsWhenMissing() {
        when(repository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(404L))
                .isInstanceOf(TaxReturnNotFoundException.class);

        verify(repository, never()).deleteById(any());
    }
}
