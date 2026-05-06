package uk.co.haseebkhalil.taxreturn.exception;

public class DuplicateTaxReturnException extends RuntimeException {
    public DuplicateTaxReturnException(String taxpayerRef, String taxYear) {
        super("A tax return already exists for taxpayer " + taxpayerRef + " in year " + taxYear);
    }
}
