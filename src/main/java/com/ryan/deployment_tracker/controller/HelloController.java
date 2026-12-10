package com.ryan.deployment_tracker.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController{

    @Value("${spring.application.name}")
    private String applicationName;

    @GetMapping("/hello")
    public String hello(){
        return "Deployment Tracker is running";
    }

    @GetMapping("/name")
    public String name(){
        return applicationName;
    }
}