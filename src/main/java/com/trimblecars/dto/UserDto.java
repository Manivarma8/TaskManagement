package com.trimblecars.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UserDto {
	    @NotBlank private String name;
	    @NotBlank @Email private String email;
	    private String department;
	    // getters/setters
	

}

