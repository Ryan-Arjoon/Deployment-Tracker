package com.ryan.deployment_tracker.service;

import com.ryan.deployment_tracker.repository.DeploymentRepository;
import com.ryan.deployment_tracker.event.DeploymentCreatedEvent;
import com.ryan.deployment_tracker.kafka.DeploymentEventProducer;
import com.ryan.deployment_tracker.entity.Deployment;
import com.ryan.deployment_tracker.exception.DeploymentNotFoundException;
import com.ryan.deployment_tracker.repository.AppUserRepository;
import com.ryan.deployment_tracker.entity.AppUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeploymentService{
    
    private final DeploymentRepository deploymentRepository;
    private final AppUserRepository appUserRepository;
    private static final Logger logger = LoggerFactory.getLogger(DeploymentService.class);
    private final DeploymentEventProducer deploymentEventProducer;

    public DeploymentService(DeploymentRepository deploymentRepository, AppUserRepository appUserRepository, DeploymentEventProducer deploymentEventProducer){
        this.deploymentRepository = deploymentRepository;
        this.appUserRepository = appUserRepository;
        this.deploymentEventProducer = deploymentEventProducer;
    }

    public Page<Deployment> getAllDeployments(Pageable pageable){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        logger.info("Fetching deployments for user: {}", username);

        return deploymentRepository.findByUserUsername(username, pageable);
    }

    public Deployment createDeployment(Deployment deployment){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        logger.debug("Starting createDeployment method for user: {}", username);
        logger.info("Creating deployment for user: {}", username);

        AppUser user = appUserRepository.findByUsername(username)
            .orElseThrow( () -> new RuntimeException("User not found"));

        deployment.setUser(user);

        Deployment savedDeployment = deploymentRepository.save(deployment);

        logger.info("Deployment created successfully with ID: {}", savedDeployment.getId());
        
        DeploymentCreatedEvent event = new DeploymentCreatedEvent(
            savedDeployment.getId(),
            savedDeployment.getApplicationName(),
            savedDeployment.getEnviornment(),
            savedDeployment.getVersion(),
            savedDeployment.getStatus()
        );

        deploymentEventProducer.sendDeploymentCreatedEvent(event);

        return savedDeployment;
    }

    public Deployment getDeploymentById(Long id){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        logger.info("Fetching deployment with ID: {} for user: {}", id, username);

        return deploymentRepository.findByIdAndUserUsername(id, username)
            .orElseThrow(() -> new DeploymentNotFoundException(id));
    }

    public boolean deleteDeployment(Long id){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        logger.info("Deleting deployment with ID: {} for user: {}", id, username);

        Deployment deployment = deploymentRepository.findByIdAndUserUsername(id, username)
            .orElseThrow(() -> new DeploymentNotFoundException(id));

        deploymentRepository.delete(deployment);

        logger.info("Deployment deleted successfully with ID: {}", id);

        return true;
    }

    @Transactional
    public Deployment updateDeployment(Long id, Deployment updatedDeployment){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        logger.info("Updating deployment with ID: {} for user: {}", id, username);

        Deployment existingDeployment = deploymentRepository.findByIdAndUserUsername(id, username)
            .orElseThrow(() -> new DeploymentNotFoundException(id));

        existingDeployment.setApplicationName(updatedDeployment.getApplicationName());
        existingDeployment.setEnviornment(updatedDeployment.getEnviornment());
        existingDeployment.setVersion(updatedDeployment.getVersion());
        existingDeployment.setStatus(updatedDeployment.getStatus());
        existingDeployment.setDescription(updatedDeployment.getDescription());

        Deployment savedDeployment = deploymentRepository.save(existingDeployment);
        
        logger.info("Deployment updated successfully with ID: {}", id);

        return savedDeployment;
    }
}