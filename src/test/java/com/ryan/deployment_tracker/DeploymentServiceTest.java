package com.ryan.deployment_tracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class DeploymentServiceTest{

    @Mock 
    private DeploymentRepository deploymentRepository;

    @InjectMocks
    private DeploymentService deploymentService;

    @Test
    void shouldCreateDeployment() {

        Deployment deployment = new Deployment(
            null, "Test-app", "development", "1.0.0", "SUCCESS"
        );

        when(deploymentRepository.save(deployment)).thenReturn(deployment);

        Deployment result = deploymentService.createDeployment(deployment);

        assertEquals("Test-app", result.getApplicationName());
        verify(deploymentRepository).save(deployment);
    }

    @Test
    void shouldGetAllDeployments() {

        Deployment deployment = new Deployment(
            1L, "Test-app", "development", "1.0.0", "SUCCESS"
        );

        when(deploymentRepository.findAll()).thenReturn(List.of(deployment));

        List<Deployment> result = deploymentService.getAllDeployments();

        assertEquals(1, result.size());
        assertEquals("Test-app", result.get(0).getApplicationName());

        verify(deploymentRepository).findAll();
    }
}