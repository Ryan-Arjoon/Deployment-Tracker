package com.ryan.deployment_tracker.repository;

import com.ryan.deployment_tracker.entity.AppUser;
import com.ryan.deployment_tracker.entity.Deployment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AppUserRepositoryTest{

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private DeploymentRepository deploymentRepository;

    @Test
    void shouldFindUserDeployments() {

        AppUser user = new AppUser();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setRole("USER");

        appUserRepository.save(user);

        Deployment deployment = new Deployment(
            null,
            "test-app",
            "dev",
            "1.0",
            "SUCCESS",
            "Test deployment description"
        );

        deployment.setUser(user);
        user.getDeployments().add(deployment);

        deploymentRepository.save(deployment);

        AppUser savedUser = appUserRepository
            .findByUsername("testuser")
            .orElseThrow();

        assertEquals(1, savedUser.getDeployments().size());
        assertEquals(
            "test-app",
            savedUser.getDeployments().get(0).getApplicationName()
        );
        assertEquals(
            "Test deployment description",
            savedUser.getDeployments().get(0).getDescription()
        );
    }
}