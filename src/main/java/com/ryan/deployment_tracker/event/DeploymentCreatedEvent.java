package com.ryan.deployment_tracker.event;

public record DeploymentCreatedEvent(Long deploymentId, String applicationName, String enviornment, String version, String status){

}