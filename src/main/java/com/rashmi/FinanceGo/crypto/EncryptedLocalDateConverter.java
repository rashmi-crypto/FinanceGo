package com.rashmi.FinanceGo.crypto;

import jakarta.persistence.Converter;
import java.time.LocalDate;

@Converter
public class EncryptedLocalDateConverter extends EncryptedConverter<LocalDate> {
    @Override protected String toText(LocalDate value) { return value.toString(); }
    @Override protected LocalDate fromText(String text) { return LocalDate.parse(text); }
}