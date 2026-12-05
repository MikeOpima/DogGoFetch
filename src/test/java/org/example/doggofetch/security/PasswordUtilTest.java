package org.example.doggofetch.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashIsNotThePlainPassword() {
        String hash = PasswordUtil.hash("can123");
        assertNotEquals("can123", hash);
        assertTrue(PasswordUtil.isHashed(hash));
    }

    @Test
    void samePasswordGivesDifferentHashesBecauseOfSalt() {
        assertNotEquals(PasswordUtil.hash("can123"), PasswordUtil.hash("can123"));
    }

    @Test
    void verifyAcceptsCorrectAndRejectsWrongPassword() {
        String hash = PasswordUtil.hash("Doggo#Fetch2026");
        assertTrue(PasswordUtil.verify("Doggo#Fetch2026", hash));
        assertFalse(PasswordUtil.verify("doggo#fetch2026", hash));
        assertFalse(PasswordUtil.verify("", hash));
        assertFalse(PasswordUtil.verify(null, hash));
    }

    @Test
    void legacyPlainTextPasswordsStillVerify() {
        assertFalse(PasswordUtil.isHashed("can123"));
        assertTrue(PasswordUtil.verify("can123", "can123"));
        assertFalse(PasswordUtil.verify("nope", "can123"));
    }

    @Test
    void malformedHashIsRejectedNotCrashing() {
        assertFalse(PasswordUtil.verify("x", "pbkdf2$broken"));
    }
}
