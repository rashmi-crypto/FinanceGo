package com.rashmi.FinanceGo.crypto;

import jakarta.persistence.Converter;

@Converter
public class EncryptedStringConverter extends EncryptedConverter<String> {
    @Override protected String toText(String value) { return value; }
    @Override protected String fromText(String text) { return text; }
}