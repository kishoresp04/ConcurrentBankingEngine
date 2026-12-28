package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class AccountTest {

    @Test
    void shouldCreateAccountWithCorrectDetails() {

        Account account = new Account(
                101L,
                "Kishore",
                new BigDecimal("5000.00"),
                "ACTIVE"
        );

        assertNotNull(account);
        assertEquals(101L, account.getAccountId());
        assertEquals("Kishore", account.getAccountHolder());
        assertEquals(0,
                new BigDecimal("5000.00").compareTo(account.getBalance()));
        assertEquals("ACTIVE", account.getStatus());
    }

    @Test
    void shouldReturnZeroBalanceCorrectly() {

        Account account = new Account(
                102L,
                "Mani",
                BigDecimal.ZERO,
                "ACTIVE"
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
    }
}