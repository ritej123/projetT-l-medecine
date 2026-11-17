package com.telemed.platform.auth.api;

import com.telemed.platform.user.api.CreateDoctorRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationPasswordValidationTest {

    @Test
    void registrationPasswordsRequireUppercaseDigitAndSpecialCharacter() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            assertPasswordValid(validator, "Password123!");
            assertPasswordInvalid(validator, "password123!");
            assertPasswordInvalid(validator, "Passwordabc!");
            assertPasswordInvalid(validator, "Password123 ");
            assertPasswordInvalid(validator, "Password1234");
        }
    }

    private static void assertPasswordValid(Validator validator, String password) {
        assertTrue(validator.validate(patientRequest(password)).isEmpty());
        assertTrue(validator.validate(doctorRequest(password)).isEmpty());
    }

    private static void assertPasswordInvalid(Validator validator, String password) {
        assertFalse(validator.validate(patientRequest(password)).isEmpty());
        assertFalse(validator.validate(doctorRequest(password)).isEmpty());
    }

    private static RegisterPatientRequest patientRequest(String password) {
        return new RegisterPatientRequest("patient@example.test", password);
    }

    private static CreateDoctorRequest doctorRequest(String password) {
        return new CreateDoctorRequest(
                "doctor@example.test", password, "Médecine générale", null,
                "Jean", "Dupont", null, null, null, null, null);
    }
}
