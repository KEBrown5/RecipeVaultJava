package com.kbrown.RecipeVault.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

import com.kbrown.RecipeVault.domain.entities.Step;

@Repository 
public interface StepRepository extends JpaRepository<Step, UUID> {
    Optional<Step> findById(UUID id);
}
