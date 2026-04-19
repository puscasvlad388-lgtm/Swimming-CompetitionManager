package validator;

import model.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class ParticipantValidatorTest {
    private ParticipantValidator validator;

    @BeforeEach
    void setUp() {

        validator = new ParticipantValidator();
    }

    @Test
    @DisplayName("Test: Numele nu poate fi gol")
    void testValidateEmptyName() {
        Participant p = new Participant(null, "", 10);

        assertThrows(ValidationException.class, () -> validator.validate(p),
                "Ar trebui sa arunce eroare pentru nume vid");
    }

    @Test
    @DisplayName("Test: Varsta nu poate fi negativa")
    void testValidateNegativeAge() {
        Participant p = new Participant(null, "Andrei", -1);
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(p));

        assertTrue(ex.getMessage().contains("Varsta"));
    }

    @Test
    @DisplayName("Test: Participant valid")
    void testValidateCorrect() {
        Participant p = new Participant(null, "George", 12);

        assertDoesNotThrow(() -> validator.validate(p));
    }
}