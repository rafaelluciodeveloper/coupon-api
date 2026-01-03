package com.rafaellucio.coupon.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rafaellucio.coupon.domain.Coupon;
import com.rafaellucio.coupon.domain.CouponStatus;
import com.rafaellucio.coupon.dto.CreateCouponRequest;
import com.rafaellucio.coupon.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CouponControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CouponRepository couponRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        couponRepository.deleteAll();
    }

    @Test
    @DisplayName("Should create coupon and return 201 with correct response structure")
    void shouldCreateCouponAndReturn201() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                "Test coupon description for integration test",
                new BigDecimal("10.50"),
                futureDate.toString(),
                false
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.code", is("ABC123")))
                .andExpect(jsonPath("$.description", is("Test coupon description for integration test")))
                .andExpect(jsonPath("$.discountValue", is(10.50)))
                .andExpect(jsonPath("$.expirationDate", notNullValue()))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.published", is(false)))
                .andExpect(jsonPath("$.redeemed", is(false)));

        // Verify in database
        assertEquals(1, couponRepository.count());
    }

    @Test
    @DisplayName("Should create published coupon when published is true")
    void shouldCreatePublishedCoupon() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "XYZ789",
                "Published coupon",
                new BigDecimal("20.00"),
                futureDate.toString(),
                true
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.published", is(true)));
    }

    @Test
    @DisplayName("Should sanitize code by removing special characters")
    void shouldSanitizeCodeRemovingSpecialCharacters() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "AB-C12@3",
                "Test coupon",
                new BigDecimal("15.00"),
                futureDate.toString(),
                false
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", is("ABC123")));
    }

    @Test
    @DisplayName("Should return 400 when code is missing")
    void shouldReturn400WhenCodeIsMissing() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        String requestJson = """
                {
                    "description": "Test coupon",
                    "discountValue": 10.50,
                    "expirationDate": "%s",
                    "published": false
                }
                """.formatted(futureDate.toString());

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when discount value is less than 0.5")
    void shouldReturn400WhenDiscountValueBelowMinimum() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                "Test coupon",
                new BigDecimal("0.49"),
                futureDate.toString(),
                false
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when expiration date is in the past")
    void shouldReturn400WhenExpirationDateInPast() throws Exception {
        // Arrange
        Instant pastDate = Instant.now().minus(1, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                "Test coupon",
                new BigDecimal("10.50"),
                pastDate.toString(),
                false
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when code does not have exactly 6 alphanumeric characters")
    void shouldReturn400WhenCodeInvalid() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC12",
                "Test coupon",
                new BigDecimal("10.50"),
                futureDate.toString(),
                false
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should delete coupon successfully and return 204")
    void shouldDeleteCouponSuccessfully() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Coupon coupon = Coupon.create("ABC123", "Test coupon", new BigDecimal("10.50"), futureDate, false);
        coupon = couponRepository.save(coupon);

        // Act & Assert
        mockMvc.perform(delete("/coupon/{id}", coupon.getId()))
                .andExpect(status().isNoContent());

        // Verify soft delete
        Coupon deletedCoupon = couponRepository.findById(coupon.getId()).orElseThrow();
        assertEquals(CouponStatus.DELETED, deletedCoupon.getStatus());
    }

    @Test
    @DisplayName("Should return 404 when deleting non-existent coupon")
    void shouldReturn404WhenDeletingNonExistentCoupon() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(delete("/coupon/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should return 409 when trying to delete already deleted coupon")
    void shouldReturn409WhenDeletingAlreadyDeletedCoupon() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Coupon coupon = Coupon.create("ABC123", "Test coupon", new BigDecimal("10.50"), futureDate, false);
        coupon.delete();
        coupon = couponRepository.save(coupon);

        // Act & Assert
        mockMvc.perform(delete("/coupon/{id}", coupon.getId()))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Should accept minimum discount value of 0.5")
    void shouldAcceptMinimumDiscountValue() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "MIN123",
                "Minimum discount coupon",
                new BigDecimal("0.5"),
                futureDate.toString(),
                false
        );

        // Act & Assert
        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.discountValue", is(0.5)));
    }

    @Test
    @DisplayName("Should persist coupon correctly in database")
    void shouldPersistCouponCorrectlyInDatabase() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        CreateCouponRequest request = new CreateCouponRequest(
                "DB@TE12",
                "Database persistence test",
                new BigDecimal("99.99"),
                futureDate.toString(),
                true
        );

        // Act
        MvcResult result = mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        String couponId = objectMapper.readTree(responseJson).get("id").asText();

        // Assert
        Coupon savedCoupon = couponRepository.findById(UUID.fromString(couponId)).orElseThrow();
        assertEquals("DBTE12", savedCoupon.getCode());
        assertEquals("Database persistence test", savedCoupon.getDescription());
        assertEquals(new BigDecimal("99.99"), savedCoupon.getDiscountValue());
        assertEquals(CouponStatus.ACTIVE, savedCoupon.getStatus());
        assertTrue(savedCoupon.getPublished());
        assertFalse(savedCoupon.getRedeemed());
    }

    @Test
    @DisplayName("Should get coupon by ID and return 200 with correct response")
    void shouldGetCouponByIdAndReturn200() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Coupon coupon = Coupon.create("XYZ789", "Test get coupon", new BigDecimal("15.00"), futureDate, true);
        coupon = couponRepository.save(coupon);

        // Act & Assert
        mockMvc.perform(get("/coupon/{id}", coupon.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(coupon.getId().toString())))
                .andExpect(jsonPath("$.code", is("XYZ789")))
                .andExpect(jsonPath("$.description", is("Test get coupon")))
                .andExpect(jsonPath("$.discountValue", is(15.00)))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.published", is(true)))
                .andExpect(jsonPath("$.redeemed", is(false)));
    }

    @Test
    @DisplayName("Should return 404 when getting non-existent coupon")
    void shouldReturn404WhenGettingNonExistentCoupon() throws Exception {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(get("/coupon/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should get deleted coupon and show DELETED status")
    void shouldGetDeletedCouponWithDeletedStatus() throws Exception {
        // Arrange
        Instant futureDate = Instant.now().plus(30, ChronoUnit.DAYS);
        Coupon coupon = Coupon.create("DEL123", "Deleted coupon", new BigDecimal("20.00"), futureDate, false);
        coupon.delete();
        coupon = couponRepository.save(coupon);

        // Act & Assert
        mockMvc.perform(get("/coupon/{id}", coupon.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELETED")));
    }
}
