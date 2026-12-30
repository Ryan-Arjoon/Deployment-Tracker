package com.ryan.deployment_tracker;

import java.util.List;
import java.util.Optional;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ryan.deployment_tracker.entity.Deployment;
import com.ryan.deployment_tracker.exception.DeploymentNotFoundException;
import com.ryan.deployment_tracker.repository.DeploymentRepository;
import com.ryan.deployment_tracker.service.DeploymentService;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.junit.jupiter.api.AfterEach;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.ryan.deployment_tracker.entity.AppUser;
import com.ryan.deployment_tracker.repository.AppUserRepository;
import com.ryan.deployment_tracker.kafka.DeploymentEventProducer;

@ExtendWith(MockitoExtension.class)
public class DeploymentServiceTest{

    @Mock 
    private DeploymentRepository deploymentRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private DeploymentEventProducer deploymentEventProducer;

    @InjectMocks
    private DeploymentService deploymentService;

    @Test
    void shouldCreateDeployment() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
            )
        );

        AppUser user = new AppUser();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setRole("USER");

        when(appUserRepository.findByUsername("testuser"))
            .thenReturn(Optional.of(user));

        Deployment deployment = new Deployment(
            null, "Test-app", "development", "1.0.0", "SUCCESS", "Test deployment description"
        );

        when(deploymentRepository.save(deployment)).thenReturn(deployment);

        Deployment result = deploymentService.createDeployment(deployment);

        assertEquals("Test-app", result.getApplicationName());
        assertEquals(user, result.getUser());
        assertEquals("Test deployment description", result.getDescription());

        verify(appUserRepository).findByUsername("testuser");
        verify(deploymentRepository).save(deployment);
    }

    @Test
    void shouldGetAllDeployments() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
            )
        );

        Pageable pageable = PageRequest.of(0, 10);

        Deployment deployment = new Deployment(
            1L, "Test-app", "development", "1.0.0", "SUCCESS", null
        );

        Page<Deployment> deployments = new PageImpl<>(
            List.of(deployment), pageable, 1
        );

        when(deploymentRepository.findByUserUsername("testuser", pageable)).thenReturn(deployments);

        Page<Deployment> result = deploymentService.getAllDeployments(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("Test-app", result.getContent().get(0).getApplicationName());

        verify(deploymentRepository).findByUserUsername("testuser", pageable);
    }

    @Test
    void shouldGetDeploymentById() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
            )
        );
        
        Deployment deployment = new Deployment(
            1L, "Test-app", "development", "1.0.0", "SUCCESS", null
        );

        when(deploymentRepository.findByIdAndUserUsername(1L, "testuser")).thenReturn(Optional.of(deployment));

        Deployment result = deploymentService.getDeploymentById(1L);

        assertEquals("Test-app", result.getApplicationName());
        verify(deploymentRepository).findByIdAndUserUsername(1l, "testuser");
    }

    @Test
    void shouldThrowExceptionDeploymentNotFound() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
            )
        );

        when(deploymentRepository.findByIdAndUserUsername(1L, "testuser"))
            .thenReturn(Optional.empty());

        assertThrows(
            DeploymentNotFoundException.class, () -> deploymentService.getDeploymentById(1L)
        );

        verify(deploymentRepository).findByIdAndUserUsername(1L, "testuser");
    }

    @Test
    void shouldDeleteDeployment() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            )
        );

        Deployment deployment = new Deployment();
        deployment.setId(1L);

        when(deploymentRepository.findByIdAndUserUsername(1L, "testuser")).thenReturn(Optional.of(deployment));

        deploymentService.deleteDeployment(1L);

        verify(deploymentRepository).findByIdAndUserUsername(1L, "testuser");
        verify(deploymentRepository).delete(deployment);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentDeployment() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            )
        );

        when(deploymentRepository.findByIdAndUserUsername(1L, "testuser")).thenReturn(Optional.empty());

        assertThrows(
            DeploymentNotFoundException.class, () -> deploymentService.deleteDeployment(1L)
        );

        verify(deploymentRepository, never()).deleteById(1L);
    }

    @Test
    void shouldUpdateDeployment() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            )
        );

        Deployment existing = new Deployment(
            1L, "Old-app", "devleopment", "1.0.0", "SUCCESS", null
        );

        Deployment updated = new Deployment(
            null, "New-app", "production", "2.0.0", "SUCCESS", null
        );

        when(deploymentRepository.findByIdAndUserUsername(1L, "testuser")).thenReturn(Optional.of(existing));

        when(deploymentRepository.save(existing)).thenReturn(existing);

        Deployment result = deploymentService.updateDeployment(1L, updated);

        assertEquals("New-app", result.getApplicationName());
        assertEquals("production", result.getEnviornment());
        assertEquals("2.0.0", result.getVersion());
        assertEquals("SUCCESS", result.getStatus());

        verify(deploymentRepository).findByIdAndUserUsername(1L, "testuser");
        verify(deploymentRepository).save(existing);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentDeployment() {

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            )
        );

        Deployment updated = new Deployment(
            null, "New-app", "production", "2.0.0", "SUCCESS", null
        );

        when(deploymentRepository.findByIdAndUserUsername(1L, "testuser")).thenReturn(Optional.empty());

        assertThrows(DeploymentNotFoundException.class, () -> deploymentService.updateDeployment(1L, updated));

        verify(deploymentRepository).findByIdAndUserUsername(1L, "testuser");
        verify(deploymentRepository, never()).save(any(Deployment.class));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}