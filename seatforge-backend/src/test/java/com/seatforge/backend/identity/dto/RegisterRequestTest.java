package com.seatforge.backend.identity.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RegisterRequestTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp(){
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown(){
        factory.close();
    }

    private RegisterRequest createValidRequest(){
        RegisterRequest request = new RegisterRequest();

        request.setFullName("Janvi Desai");
        request.setEmail("janvi@gmail.com");
        request.setPassword("StrongPass123");
        request.setPhoneNumber("+919876543210");

        return request;
    }

    @Test
    void validRegistrationShouldPass(){
        RegisterRequest request = createValidRequest();

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty());
    }

    @Test
    void emptyNameShouldFail(){
        RegisterRequest request = createValidRequest();
        request.setFullName(" ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void invalidEmailShouldFail(){
        RegisterRequest request = createValidRequest();
        request.setEmail("invalid-email");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shortPasswordShouldFail(){
        RegisterRequest request = createValidRequest();
        request.setPassword("short");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void invalidPhoneNumberShouldFail() {
        RegisterRequest request = createValidRequest();
        request.setPhoneNumber("abc345");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void optionalPhoneNumberShouldAllowNull() {
        RegisterRequest request = createValidRequest();
        request.setPhoneNumber(null);

        assertTrue(validator.validate(request).isEmpty());
    }
}
