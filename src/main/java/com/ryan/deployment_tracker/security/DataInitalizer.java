package com.ryan.deployment_tracker.security;

import com.ryan.deployment_tracker.repository.AppUserRepository;
import com.ryan.deployment_tracker.entity.AppUser;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitalizer{

    @Bean
    public CommandLineRunner initalizeUsers(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder){

        return args -> {

            if(appUserRepository.findByUsername("ryan").isEmpty()){

                AppUser user = new AppUser();
                user.setUsername("ryan");
                user.setPassword(passwordEncoder.encode("password123"));
                user.setRole("USER");

                appUserRepository.save(user);
            }

            if(appUserRepository.findByUsername("admin").isEmpty()){

                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ADMIN");

                appUserRepository.save(admin);
            }
        };
    }
}