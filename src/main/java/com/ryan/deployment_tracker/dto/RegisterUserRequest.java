package com.ryan.deployment_tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterUserRequest{

    @NotBlank
    private String username;

    @NotBlank
    @Size(min=8, max=64)
    private String password;

    public RegisterUserRequest() {

    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setPassword(String password){
        this.password = password;
    }
}