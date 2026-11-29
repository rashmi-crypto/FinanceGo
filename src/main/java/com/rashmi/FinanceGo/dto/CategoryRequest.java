package com.rashmi.FinanceGo.dto;

import com.rashmi.FinanceGo.entity.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CategoryRequest(@NotBlank String name,
                              @NotNull CategoryType type) {

}
