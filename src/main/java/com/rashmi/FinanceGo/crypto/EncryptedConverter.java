package com.rashmi.FinanceGo.crypto;

import jakarta.persistence.AttributeConverter;

import java.nio.charset.StandardCharsets;

public abstract class EncryptedConverter<T> implements AttributeConverter<T, byte[]> {
    private static final FieldCrypto CRYPTO = new FieldCrypto();
    protected abstract String toText(T value);
    protected abstract T fromText(String text);

    @Override
    public byte[] convertToDatabaseColumn(T attribute) {
        if (attribute == null) {
            return null;
        }
        byte[] plaintext = toText(attribute).getBytes(StandardCharsets.UTF_8);
        return CRYPTO.encrypt(CurrentDataKey.require(), plaintext);
    }

    @Override
    public T convertToEntityAttribute(byte[] dbData) {
        if (dbData == null) {
            return null;
        }
        byte[] plaintext = CRYPTO.decrypt(CurrentDataKey.require(), dbData);
        return fromText(new String(plaintext, StandardCharsets.UTF_8));
    }
}
