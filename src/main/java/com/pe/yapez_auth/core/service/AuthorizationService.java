package com.pe.yapez_auth.core.service;

import com.pe.yapez_auth.domain.entity.TokenData;

public interface AuthorizationService {

    TokenData generateAuthorizationToken(String key);

    boolean isValid(String token);

}
