package uk.co.haseebkhalil.taxreturn.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnRequest;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnResponse;
import uk.co.haseebkhalil.taxreturn.exception.DuplicateTaxReturnException;
import uk.co.haseebkhalil.taxreturn.exception.TaxReturnNotFoundException;
import uk.co.haseebkhalil.taxreturn.model.TaxReturn;
import uk.co.haseebkhalil.taxreturn.repository.TaxReturnRepository;

import java.time.Instant;
import java.util.List;

@Service
public class TaxReturnService {

    private final TaxReturnRepository repository;

    public TaxReturnService(TaxReturnRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TaxReturnResponse create(TaxReturnRequest request) {
        repository.findByTaxpayerRefAndTaxYear(request.getTaxpayerRef(), request.getTaxYear())
                .ifPresent(existing -> {
                    throw new DuplicateTaxReturnException(request.getTaxpayerRef(), request.getTaxYear());
                });

        TaxReturn entity = TaxReturn.builder()
                .taxpayerRef(request.getTaxpayerRef())
                .taxYear(request.getTaxYear())
                .totalIncome(request.getTotalIncome())
                .taxDue(request.getTaxDue())
                .status(request.getStatus())
                .submittedAt(Instant.now())
                .build();

        TaxReturn saved = repository.save(entity);
        return TaxReturnResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<TaxReturnResponse> findAll() {
        return repository.findAll().stream()
                .map(TaxReturnResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaxReturnResponse findById(Long id) {
        TaxReturn entity = repository.findById(id)
                .orElseThrow(() -> new TaxReturnNotFoundException(id));
        return TaxReturnResponse.fromEntity(entity);
    }

    @Transactional(readOnly = true)
    public List<TaxReturnResponse> findByTaxpayer(String taxpayerRef) {
        return repository.findByTaxpayerRef(taxpayerRef).stream()
                .map(TaxReturnResponse::fromEntity)
                .toList();
    }

    @Transactional
    public TaxReturnResponse update(Long id, TaxReturnRequest request) {
        TaxReturn entity = repository.findById(id)
                .orElseThrow(() -> new TaxReturnNotFoundException(id));

        entity.setTaxpayerRef(request.getTaxpayerRef());
        entity.setTaxYear(request.getTaxYear());
        entity.setTotalIncome(request.getTotalIncome());
        entity.setTaxDue(request.getTaxDue());
        entity.setStatus(request.getStatus());

        TaxReturn updated = repository.save(entity);
        return TaxReturnResponse.fromEntity(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaxReturnNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
