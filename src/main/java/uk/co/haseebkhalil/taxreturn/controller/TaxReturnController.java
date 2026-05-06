package uk.co.haseebkhalil.taxreturn.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnRequest;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnResponse;
import uk.co.haseebkhalil.taxreturn.service.TaxReturnService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tax-returns")
public class TaxReturnController {

    private final TaxReturnService service;

    public TaxReturnController(TaxReturnService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaxReturnResponse> create(@Valid @RequestBody TaxReturnRequest request) {
        TaxReturnResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/tax-returns/" + created.getId())).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TaxReturnResponse>> findAll(@RequestParam(required = false) String taxpayerRef) {
        if (taxpayerRef != null && !taxpayerRef.isBlank()) {
            return ResponseEntity.ok(service.findByTaxpayer(taxpayerRef));
        }
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaxReturnResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaxReturnResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody TaxReturnRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
