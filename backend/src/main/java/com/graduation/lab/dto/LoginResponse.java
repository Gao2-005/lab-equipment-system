package com.graduation.lab.dto;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private Long id;
    private String username;
    private String realName;
    private Integer role;

    public LoginResponse(String token, Long id, String username, String realName, Integer role) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.role = role;
    }
}

