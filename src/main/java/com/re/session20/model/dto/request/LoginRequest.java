package com.re.session20.model.dto.request;

import lombok.*;

@Getter @Setter
public class LoginRequest {
    private String email;
    private String password;
}