package com.rashmi.FinanceGo.dto;

import com.rashmi.FinanceGo.entity.CategoryType;

public record CategoryResponse(Long id, String name, CategoryType type) {
    
}
