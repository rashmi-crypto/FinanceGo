package com.rashmi.FinanceGo.crypto;

import com.rashmi.FinanceGo.entity.TransactionType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EncryptedConvertersTest {
    private final EncryptedStringConverter strings = new EncryptedStringConverter();
    private final EncryptedBigDecimalConverter amounts = new EncryptedBigDecimalConverter();
    private final EncryptedLocalDateConverter dates = new EncryptedLocalDateConverter();
    private final EncryptedTransactionTypeConverter types = new EncryptedTransactionTypeConverter();

    @BeforeEach
    void setKey() {
        CurrentDataKey.set(new byte[32]);
    }

    @AfterEach
    void cleanUp() {
        CurrentDataKey.clear();
    }

    @Test
    void string_roundTrips() {
        byte[] stored = strings.convertToDatabaseColumn("Lunch with friends");
        assertEquals("Lunch with friends", strings.convertToEntityAttribute(stored));
    }

    @Test
    void bigDecimal_roundTrips_keepingScale() {
        byte[] stored = amounts.convertToDatabaseColumn(new BigDecimal("250.50"));
        assertEquals(new BigDecimal("250.50"), amounts.convertToEntityAttribute(stored));
    }

    @Test
    void localDate_roundTrips() {
        byte[] stored = dates.convertToDatabaseColumn(LocalDate.of(2026, 11, 10));
        assertEquals(LocalDate.of(2026, 11, 10), dates.convertToEntityAttribute(stored));
    }

    @Test
    void enum_roundTrips() {
        byte[] stored = types.convertToDatabaseColumn(TransactionType.INCOME);
        assertEquals(TransactionType.INCOME, types.convertToEntityAttribute(stored));
    }

    @Test
    void storedValue_doesNotContainThePlaintext() {
        byte[] stored = strings.convertToDatabaseColumn("Lunch with friends");
        assertFalse(new String(stored, StandardCharsets.ISO_8859_1).contains("Lunch"));
    }

    @Test
    void null_staysNull_bothWays() {
        assertNull(strings.convertToDatabaseColumn(null));
        assertNull(strings.convertToEntityAttribute(null));
    }

    @Test
    void convertToDatabaseColumn_throws_whenNoKey() {
        CurrentDataKey.clear();
        assertThrows(CryptoException.class, () -> strings.convertToDatabaseColumn("x"));
    }

    @Test
    void convertToEntityAttribute_throws_whenNoKey() {
        byte[] stored = strings.convertToDatabaseColumn("x");
        CurrentDataKey.clear();
        assertThrows(CryptoException.class, () -> strings.convertToEntityAttribute(stored));
    }

    @Test
    void convertToEntityAttribute_throws_withADifferentKey() {
        byte[] stored = strings.convertToDatabaseColumn("secret");
        CurrentDataKey.clear();
        byte[] otherKey = new byte[32];
        otherKey[0] = 1;
        CurrentDataKey.set(otherKey);
        assertThrows(CryptoException.class, () -> strings.convertToEntityAttribute(stored));
    }
}
