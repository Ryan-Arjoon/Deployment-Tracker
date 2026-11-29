package com.ryan.deployment_tracker;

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

@RestController
@RequestMapping("/deployments")
public class DeploymentController{


    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService){
        this.deploymentService = deploymentService;
    }

    @GetMapping
    public List<DeploymentResponse> getAllDeployments(){

        return deploymentService.getAllDeployments()
            .stream()
            .map(deployment -> new DeploymentResponse(
                deployment.getId(),
                deployment.getApplicationName(),
                deployment.getEnviornment(),
                deployment.getVersion(),
                deployment.getStatus()
            ))
            .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Deployment createDeployment(@Valid @RequestBody CreateDeploymentRequest request){
        
        Deployment deployment = new Deployment(
            null,
            request.getApplicationName(),
            request.getEnviornment(),
            request.getVersion(),
            request.getStatus()
        );

        return deploymentService.createDeployment(deployment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeploymentResponse> getDeploymentById(@PathVariable Long id){
        Optional<Deployment> deployment = deploymentService.getDeploymentById(id);

        if (deployment.isPresent()){
            
            Deployment d = deployment.get();

            DeploymentResponse response = new DeploymentResponse(
                d.getId(),
                d.getApplicationName(),
                d.getEnviornment(),
                d.getVersion(),
                d.getStatus()
            );

            return ResponseEntity.ok(response);
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeployment(@PathVariable Long id){

        boolean deleted = deploymentService.deleteDeployment(id);

        if (deleted){
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeploymentResponse> updateDeployment(@PathVariable Long id, @Valid @RequestBody UpdateDeploymentRequest request){


        Deployment deployment = new Deployment(
            null,
            request.getApplicationName(),
            request.getEnviornment(),
            request.getVersion(),
            request.getStatus()
        );
        
        Optional<Deployment> updated = deploymentService.updateDeployment(id, deployment);

        if (updated.isPresent()){
            
            Deployment d = updated.get();
            DeploymentResponse response = new DeploymentResponse(
                d.getId(),
                d.getApplicationName(),
                d.getEnviornment(),
                d.getVersion(),
                d.getStatus()
            );
            
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.notFound().build();
    }
}