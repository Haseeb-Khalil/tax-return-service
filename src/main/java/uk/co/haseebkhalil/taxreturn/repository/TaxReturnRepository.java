package uk.co.haseebkhalil.taxreturn.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uk.co.haseebkhalil.taxreturn.model.TaxReturn;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaxReturnRepository extends JpaRepository<TaxReturn, Long> {

    List<TaxReturn> findByTaxpayerRef(String taxpayerRef);

    Optional<TaxReturn> findByTaxpayerRefAndTaxYear(String taxpayerRef, String taxYear);
}
