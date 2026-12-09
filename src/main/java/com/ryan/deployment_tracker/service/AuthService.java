package com.ryan.deployment_tracker.service;

import com.ryan.deployment_tracker.repository.AppUserRepository;
import com.ryan.deployment_tracker.dto.RegisterUserRequest;
import com.ryan.deployment_tracker.exception.UsernameAlreadyExistsException;
import com.ryan.deployment_tracker.entity.AppUser;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AuthService{

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder){
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerUser(RegisterUserRequest request){

        if (appUserRepository.findByUsername(request.getUsername()).isPresent()){
            throw new UsernameAlreadyExistsException("Username already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");

        appUserRepository.save(user);
    }
}