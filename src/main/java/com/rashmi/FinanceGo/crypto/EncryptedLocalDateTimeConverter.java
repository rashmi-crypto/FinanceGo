package com.rashmi.FinanceGo.crypto;

import jakarta.persistence.Converter;
import java.time.LocalDateTime;

@Converter
public class EncryptedLocalDateTimeConverter extends EncryptedConverter<LocalDateTime> {
    @Override protected String toText(LocalDateTime value) { return value.toString(); }
    @Override protected LocalDateTime fromText(String text) { return LocalDateTime.parse(text); }
}
