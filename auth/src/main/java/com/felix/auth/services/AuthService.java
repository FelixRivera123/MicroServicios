package com.felix.auth.services;

import com.felix.auth.dto.LoginRequest;
import com.felix.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse autenticar(LoginRequest request) throws Exception;
}
