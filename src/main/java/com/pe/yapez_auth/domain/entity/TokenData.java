package com.pe.yapez_auth.domain.entity;

import java.io.Serializable;
import java.time.Instant;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TokenData implements Serializable{

    private static final long serialVersionUID = 1L;

    private String token;
    private Instant period;
}
