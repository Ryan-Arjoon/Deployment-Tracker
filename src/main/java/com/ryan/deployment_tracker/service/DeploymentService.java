package com.ryan.deployment_tracker.service;

import com.ryan.deployment_tracker.repository.DeploymentRepository;
import com.ryan.deployment_tracker.entity.Deployment;
import com.ryan.deployment_tracker.exception.DeploymentNotFoundException;
import com.ryan.deployment_tracker.repository.AppUserRepository;
import com.ryan.deployment_tracker.entity.AppUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeploymentService{
    
    private final DeploymentRepository deploymentRepository;
    private final AppUserRepository appUserRepository;

    public DeploymentService(DeploymentRepository deploymentRepository, AppUserRepository appUserRepository){
        this.deploymentRepository = deploymentRepository;
        this.appUserRepository = appUserRepository;
    }

    public Page<Deployment> getAllDeployments(Pageable pageable){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return deploymentRepository.findByUserUsername(username, pageable);
    }

    public Deployment createDeployment(Deployment deployment){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        AppUser user = appUserRepository.findByUsername(username)
            .orElseThrow( () -> new RuntimeException("User not found"));

        deployment.setUser(user);

        return deploymentRepository.save(deployment);
    }

    public Deployment getDeploymentById(Long id){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return deploymentRepository.findByIdAndUserUsername(id, username)
            .orElseThrow(() -> new DeploymentNotFoundException(id));
    }

    public boolean deleteDeployment(Long id){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Deployment deployment = deploymentRepository.findByIdAndUserUsername(id, username)
            .orElseThrow(() -> new DeploymentNotFoundException(id));

        deploymentRepository.delete(deployment);
        return true;
    }

    @Transactional
    public Deployment updateDeployment(Long id, Deployment updatedDeployment){
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        Deployment existingDeployment = deploymentRepository.findByIdAndUserUsername(id, username)
            .orElseThrow(() -> new DeploymentNotFoundException(id));

        existingDeployment.setApplicationName(updatedDeployment.getApplicationName());
        existingDeployment.setEnviornment(updatedDeployment.getEnviornment());
        existingDeployment.setVersion(updatedDeployment.getVersion());
        existingDeployment.setStatus(updatedDeployment.getStatus());
        existingDeployment.setDescription(updatedDeployment.getDescription());

        return deploymentRepository.save(existingDeployment);
    }
}