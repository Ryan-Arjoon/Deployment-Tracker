package com.ryan.deployment_tracker.controller;

import com.ryan.deployment_tracker.service.DeploymentService;
import com.ryan.deployment_tracker.dto.DeploymentResponse;
import com.ryan.deployment_tracker.dto.UpdateDeploymentRequest;
import com.ryan.deployment_tracker.dto.CreateDeploymentRequest;
import com.ryan.deployment_tracker.entity.Deployment;

import java.util.List;
import jakarta.validation.Valid;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

@RestController
@RequestMapping("/deployments")
public class DeploymentController{


    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService){
        this.deploymentService = deploymentService;
    }

    @GetMapping
    public Page<DeploymentResponse> getAllDeployments(@PageableDefault(size = 10, sort="id", direction=Sort.Direction.DESC) Pageable pageable){

        return deploymentService.getAllDeployments(pageable)
            .map(deployment -> new DeploymentResponse(
                deployment.getId(),
                deployment.getApplicationName(),
                deployment.getEnviornment(),
                deployment.getVersion(),
                deployment.getStatus(),
                deployment.getDescription()
            ));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeploymentResponse createDeployment(@Valid @RequestBody CreateDeploymentRequest request){
        
        Deployment deployment = new Deployment(
            null,
            request.getApplicationName(),
            request.getEnviornment(),
            request.getVersion(),
            request.getStatus(),
            request.getDescription()
        );

        Deployment saved = deploymentService.createDeployment(deployment);

        return new DeploymentResponse(
            saved.getId(),
            saved.getApplicationName(),
            saved.getEnviornment(),
            saved.getVersion(),
            saved.getStatus(),
            saved.getDescription()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeploymentResponse> getDeploymentById(@PathVariable Long id){
            
            Deployment d = deploymentService.getDeploymentById(id);

            DeploymentResponse response = new DeploymentResponse(
                d.getId(),
                d.getApplicationName(),
                d.getEnviornment(),
                d.getVersion(),
                d.getStatus(),
                d.getDescription()
            );

            return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDeployment(@PathVariable Long id){

        deploymentService.deleteDeployment(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeploymentResponse> updateDeployment(@PathVariable Long id, @Valid @RequestBody UpdateDeploymentRequest request){


        Deployment deployment = new Deployment(
            null,
            request.getApplicationName(),
            request.getEnviornment(),
            request.getVersion(),
            request.getStatus(),
            request.getDescription()
        );
        
        Deployment updated = deploymentService.updateDeployment(id, deployment);
            
        DeploymentResponse response = new DeploymentResponse(
            updated.getId(),
            updated.getApplicationName(),
            updated.getEnviornment(),
            updated.getVersion(),
            updated.getStatus(),
            updated.getDescription()
        );
            
        return ResponseEntity.ok(response);
    }
}