package com.ryan.deployment_tracker.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.Column;

@Entity
public class Deployment{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String applicationName;

    @NotBlank
    private String enviornment;

    @NotBlank
    private String version;

    @NotBlank
    private String status;

    @Column(length=500)
    private String description;

    @ManyToOne
    @JoinColumn(name="user_id")
    private AppUser user;
    
    //Initalize object
    public Deployment(Long id, String applicationName, String enviornment, String version, String status, String description){

        this.id = id;
        this.applicationName = applicationName;
        this.enviornment = enviornment;
        this.version = version;
        this.status = status;
        this.description = description;
    }

    public Deployment(){
    }

    //Getters
    public Long getId(){
        return id;
    }

    public String getApplicationName(){
        return applicationName;
    }

    public String getEnviornment(){
        return enviornment;
    }

    public String getVersion(){
        return version;
    }

    public String getStatus(){
        return status;
    }

    public String getDescription(){
        return description;
    }

    public AppUser getUser(){
        return user;
    }

    //Setters
    public void setId(Long id){
        this.id = id;
    }

    public void setApplicationName(String applicationName){
        this.applicationName = applicationName;
    }

    public void setEnviornment(String enviornment){
        this.enviornment = enviornment;
    }

    public void setVersion(String version){
        this.version = version;
    }

    public void setStatus(String status){
        this.status = status;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public void setUser(AppUser user){
        this.user = user;
    }
}