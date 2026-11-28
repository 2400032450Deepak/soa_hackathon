package com.klef.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse
{
    private Long id;
    private String fullname;
    private String email;
    private String role;
}
