package uk.co.haseebkhalil.taxreturn.bdd.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnRequest;
import uk.co.haseebkhalil.taxreturn.model.TaxReturnStatus;
import uk.co.haseebkhalil.taxreturn.repository.TaxReturnRepository;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class TaxReturnSteps {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TaxReturnRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private ResponseEntity<String> lastResponse;
    private Long lastCreatedId;

    @Before
    public void resetState() {
        lastResponse = null;
        lastCreatedId = null;
    }

    @Given("the tax return service is running")
    public void serviceIsRunning() {
        ResponseEntity<String> ping = restTemplate.getForEntity("/actuator/health", String.class);
        assertThat(ping.getStatusCode().is2xxSuccessful()).isTrue();
    }

    @Given("the database is empty")
    public void databaseIsEmpty() {
        repository.deleteAll();
    }

    @Given("a tax return exists for taxpayer {string} in tax year {string}")
    public void aTaxReturnExists(String taxpayerRef, String taxYear) throws Exception {
        TaxReturnRequest req = TaxReturnRequest.builder()
                .taxpayerRef(taxpayerRef)
                .taxYear(taxYear)
                .totalIncome(new BigDecimal("40000.00"))
                .taxDue(new BigDecimal("6000.00"))
                .status(TaxReturnStatus.SUBMITTED)
                .build();

        ResponseEntity<String> response = postTaxReturn(req);
        lastResponse = response;
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            lastCreatedId = objectMapper.readTree(response.getBody()).get("id").asLong();
        }
    }

    @When("I submit a tax return for taxpayer {string} in tax year {string} with income {double} and tax {double}")
    public void iSubmitATaxReturn(String taxpayerRef, String taxYear, double income, double tax) throws Exception {
        TaxReturnRequest req = TaxReturnRequest.builder()
                .taxpayerRef(taxpayerRef)
                .taxYear(taxYear)
                .totalIncome(BigDecimal.valueOf(income))
                .taxDue(BigDecimal.valueOf(tax))
                .status(TaxReturnStatus.SUBMITTED)
                .build();

        lastResponse = postTaxReturn(req);
    }

    @When("I list all tax returns")
    public void iListAllTaxReturns() {
        lastResponse = restTemplate.getForEntity("/api/v1/tax-returns", String.class);
    }

    @When("I delete the most recent tax return")
    public void iDeleteTheMostRecent() {
        assertThat(lastCreatedId).isNotNull();
        lastResponse = restTemplate.exchange("/api/v1/tax-returns/" + lastCreatedId,
                HttpMethod.DELETE, null, String.class);
    }

    @Then("the response status should be {int}")
    public void responseStatusShouldBe(int expected) {
        assertThat(lastResponse).isNotNull();
        assertThat(lastResponse.getStatusCode().value()).isEqualTo(expected);
    }

    @Then("the response should contain status {string}")
    public void responseShouldContainStatus(String status) throws Exception {
        assertThat(lastResponse.getBody()).isNotNull();
        String actual = objectMapper.readTree(lastResponse.getBody()).get("status").asText();
        assertThat(actual).isEqualTo(status);
    }

    @Then("the response should contain {int} tax return")
    public void responseShouldContainNTaxReturns(int expected) throws Exception {
        assertThat(lastResponse.getBody()).isNotNull();
        int size = objectMapper.readTree(lastResponse.getBody()).size();
        assertThat(size).isEqualTo(expected);
    }

    @Then("the database should be empty")
    public void databaseShouldBeEmpty() {
        assertThat(repository.count()).isZero();
    }

    private ResponseEntity<String> postTaxReturn(TaxReturnRequest req) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(req), headers);
        return restTemplate.postForEntity("/api/v1/tax-returns", entity, String.class);
    }
}
