package com.ryan.deployment_tracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.ryan.deployment_tracker.entity.Deployment;

import java.util.List;
import java.util.Optional;

public interface DeploymentRepository extends JpaRepository<Deployment, Long>{

    Page<Deployment> findByUserUsername(String username, Pageable pageable);
    Optional<Deployment> findByIdAndUserUsername(Long id, String username);
}