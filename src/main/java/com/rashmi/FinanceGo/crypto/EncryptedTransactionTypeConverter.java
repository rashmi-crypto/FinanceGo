package com.rashmi.FinanceGo.crypto;

import com.rashmi.FinanceGo.entity.TransactionType;
import jakarta.persistence.Converter;

@Converter
public class EncryptedTransactionTypeConverter extends EncryptedConverter<TransactionType> {
    @Override protected String toText(TransactionType value) { return value.name(); }
    @Override protected TransactionType fromText(String text) { return TransactionType.valueOf(text); }
}
