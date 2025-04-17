package com.rezi.rest.repository;

import com.rezi.rest.entity.TrainingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrainingTypeRepo extends JpaRepository<TrainingType, Integer> {
    Optional<TrainingType> findByTrainingTypeName(String trainingTypeName);
}
