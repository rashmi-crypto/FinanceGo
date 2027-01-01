package com.rashmi.FinanceGo.crypto;

import com.rashmi.FinanceGo.entity.CategoryType;
import jakarta.persistence.Converter;

@Converter
public class EncryptedCategoryTypeConverter extends EncryptedConverter<CategoryType> {
    @Override protected String toText(CategoryType value) { return value.name(); }
    @Override protected CategoryType fromText(String text) { return CategoryType.valueOf(text); }
}
