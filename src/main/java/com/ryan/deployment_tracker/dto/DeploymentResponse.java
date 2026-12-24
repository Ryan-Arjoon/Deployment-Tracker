package com.ryan.deployment_tracker.dto;

public class DeploymentResponse{

    private Long id;
    private String applicationName;
    private String enviornment;
    private String version;
    private String status;
    private String description;

    public DeploymentResponse(Long id, String applicationName, String enviornment, String version, String status, String description){
        
        this.id = id;
        this.applicationName = applicationName;
        this.enviornment = enviornment;
        this.version = version;
        this.status = status;
        this.description = description;
    }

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
}