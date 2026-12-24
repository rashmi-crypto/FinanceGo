package com.rashmi.FinanceGo.service;

import com.rashmi.FinanceGo.entity.User;

public record RegistrationResult(User user, String recoveryKey) {
    
}