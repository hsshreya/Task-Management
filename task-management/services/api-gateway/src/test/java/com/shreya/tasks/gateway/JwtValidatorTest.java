package com.shreya.tasks.gateway;

import com.shreya.tasks.gateway.filter.JwtValidator;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class JwtValidatorTest {

    @InjectMocks
    JwtValidator jwtValidator;

    @Test
    void isValid_badToken_returnsFalse() {
        ReflectionTestUtils.setField(jwtValidator, "secret", "local-dev-secret-32-chars-minimum");
        assertThat(jwtValidator.isValid("not.a.jwt")).isFalse();
    }

    @Test
    void isValid_emptyString_returnsFalse() {
        ReflectionTestUtils.setField(jwtValidator, "secret", "local-dev-secret-32-chars-minimum");
        assertThat(jwtValidator.isValid("")).isFalse();
    }
}
