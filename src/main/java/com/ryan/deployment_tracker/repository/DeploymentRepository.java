package com.ryan.deployment_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ryan.deployment_tracker.entity.Deployment;

import java.util.List;

public interface DeploymentRepository extends JpaRepository<Deployment, Long>{

    List<Deployment> findByUserUsername(String username);
}