package com.pushpendra.expensemanager.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class Pbkdf2PasswordHasherTest {
    private final Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();
    @Test void hashesAndVerifiesPasswordWithoutRetainingPlainText() { String encoded = hasher.hash("a-long-test-password"); assertThat(encoded).doesNotContain("a-long-test-password"); assertThat(hasher.matches("a-long-test-password", encoded)).isTrue(); assertThat(hasher.matches("incorrect-password", encoded)).isFalse(); }
}
