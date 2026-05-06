package uk.co.haseebkhalil.taxreturn.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import uk.co.haseebkhalil.taxreturn.dto.TaxReturnRequest;
import uk.co.haseebkhalil.taxreturn.model.TaxReturnStatus;
import uk.co.haseebkhalil.taxreturn.repository.TaxReturnRepository;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("TaxReturnController MockMvc integration tests")
class TaxReturnControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TaxReturnRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
    }

    private TaxReturnRequest sampleRequest() {
        return TaxReturnRequest.builder()
                .taxpayerRef("AB123456C")
                .taxYear("2025/26")
                .totalIncome(new BigDecimal("48000.00"))
                .taxDue(new BigDecimal("7486.00"))
                .status(TaxReturnStatus.SUBMITTED)
                .build();
    }

    @Test
    @DisplayName("POST creates a tax return and returns 201")
    void postCreatesAndReturns201() throws Exception {
        mockMvc.perform(post("/api/v1/tax-returns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(notNullId())))
                .andExpect(jsonPath("$.taxpayerRef", is("AB123456C")))
                .andExpect(jsonPath("$.status", is("SUBMITTED")));
    }

    @Test
    @DisplayName("POST with invalid taxpayerRef returns 400 with field errors")
    void postWithInvalidRefReturns400() throws Exception {
        TaxReturnRequest invalid = sampleRequest();
        invalid.setTaxpayerRef("BAD");

        mockMvc.perform(post("/api/v1/tax-returns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.taxpayerRef").exists());
    }

    @Test
    @DisplayName("POST duplicate taxpayer + year returns 409")
    void postDuplicateReturns409() throws Exception {
        mockMvc.perform(post("/api/v1/tax-returns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/tax-returns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET returns all tax returns")
    void getReturnsAll() throws Exception {
        mockMvc.perform(post("/api/v1/tax-returns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/tax-returns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(1)));
    }

    @Test
    @DisplayName("GET by id returns 404 when not found")
    void getByIdReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/tax-returns/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    @DisplayName("PUT updates an existing tax return")
    void putUpdatesExisting() throws Exception {
        String created = mockMvc.perform(post("/api/v1/tax-returns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(created).get("id").asLong();

        TaxReturnRequest updated = sampleRequest();
        updated.setStatus(TaxReturnStatus.PROCESSED);
        updated.setTotalIncome(new BigDecimal("52000.00"));

        mockMvc.perform(put("/api/v1/tax-returns/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PROCESSED")))
                .andExpect(jsonPath("$.totalIncome", is(52000.00)));
    }

    @Test
    @DisplayName("DELETE removes an existing tax return and returns 204")
    void deleteReturns204() throws Exception {
        String created = mockMvc.perform(post("/api/v1/tax-returns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRequest())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(delete("/api/v1/tax-returns/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/tax-returns/" + id))
                .andExpect(status().isNotFound());
    }

    private static org.hamcrest.Matcher<Object> notNullId() {
        return org.hamcrest.Matchers.notNullValue();
    }
}
