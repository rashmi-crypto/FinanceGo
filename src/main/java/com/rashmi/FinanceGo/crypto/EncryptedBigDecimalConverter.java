package com.rashmi.FinanceGo.crypto;

import jakarta.persistence.Converter;
import java.math.BigDecimal;

@Converter
public class EncryptedBigDecimalConverter extends EncryptedConverter<BigDecimal> {
    @Override protected String toText(BigDecimal value) { return value.toPlainString(); }
    @Override protected BigDecimal fromText(String text) { return new BigDecimal(text); }
}
