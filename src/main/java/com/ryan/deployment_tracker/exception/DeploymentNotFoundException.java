package com.ryan.deployment_tracker;

public class DeploymentNotFoundException extends RuntimeException{

    public DeploymentNotFoundException(Long id){

        super("Deployment with ID "+id+" was not found");
    }
}