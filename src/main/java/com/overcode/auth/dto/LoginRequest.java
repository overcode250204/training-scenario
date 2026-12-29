package com.overcode.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(        @NotBlank(message = "Username must not be blank")
                                   @Size(max = 50)
                                   String username,

                                   @NotBlank(message = "Password must not be blank")
                                   @Size(max = 128)
                                   String password


) {
}
