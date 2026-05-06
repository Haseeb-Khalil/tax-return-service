package uk.co.haseebkhalil.taxreturn.exception;

public class TaxReturnNotFoundException extends RuntimeException {
    public TaxReturnNotFoundException(Long id) {
        super("Tax return not found with id: " + id);
    }
}
