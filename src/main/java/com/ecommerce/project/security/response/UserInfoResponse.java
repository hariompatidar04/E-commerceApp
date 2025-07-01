package com.ecommerce.project.security.response;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {
    private String username;
    private List<String> roles;
    private String jwtToken;

    public UserInfoResponse(String username, List<String> roles) {
        this.username = username;
        this.roles = roles;
    }
}


