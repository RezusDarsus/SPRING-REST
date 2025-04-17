package com.rezi.rest.service;

import com.rezi.rest.config.CustomMetricsConfig;
import com.rezi.rest.models.trainee.TraineeShortInfo;
import com.rezi.rest.models.trainer.TrainerProfileResponse;
import com.rezi.rest.entity.Trainer;
import com.rezi.rest.repository.TraineeRepo;
import com.rezi.rest.repository.TrainerRepo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Log
@RequiredArgsConstructor
public class TrainerService {
    private final TrainerRepo trainerRepo;
    private final TraineeRepo traineeRepo;
    private final CustomMetricsConfig customMetrics;

    public Trainer createTrainer(Trainer trainer) {
        Trainer saved = trainerRepo.save(trainer);
        customMetrics.incrementTraineeRegistered();
        log.info("created Trainer");
        return saved;
    }

    public Optional<Trainer> getTrainerByUsername(String username) {
        Optional<Trainer> trainer = trainerRepo.findByUsername(username);
        if (trainer.isPresent()) {
            log.info("select trainee with username");
        }else
            log.warning("no user found");
        return trainer;
    }
    public Trainer updateTrainer(@Valid Trainer trainer) {
        Trainer existingTrainer = trainerRepo.findByUsername(trainer.getUser().getUserName())
                .orElseThrow(() -> {
                    log.warning("No trainer found with username '" + trainer.getUser().getUserName() + "'");
                    return new IllegalArgumentException("Trainer not found");
                });

        log.info("Updating trainer with username");

        existingTrainer.setSpecialization(trainer.getSpecialization());
        existingTrainer.setUser(trainer.getUser());

        return trainerRepo.save(existingTrainer);
    }
    public List<Trainer> getNotAssigned(String username) {
        return trainerRepo.findTrainersNotAssignedToTrainee(username);
    }

    public Optional<TrainerProfileResponse> getTrainerProfile(String username) {
        return trainerRepo.findByUsername(username)
                .map(this::mapToDto);
    }
    private TrainerProfileResponse mapToDto(Trainer trainer) {
        TrainerProfileResponse dto = new TrainerProfileResponse();
        dto.setFirstName(trainer.getUser().getFirstName());
        dto.setLastName(trainer.getUser().getLastName());
        dto.setIsActive(trainer.getUser().isActive());
        dto.setSpecialization(trainer.getSpecialization());

        List<TraineeShortInfo> trainees = traineeRepo.findByTrainerUsername(trainer.getUser().getUserName())
                .stream()
                .map(trainee -> {
                    TraineeShortInfo info = new TraineeShortInfo();
                    info.setUsername(trainee.getUser().getUserName());
                    info.setFirstName(trainee.getUser().getFirstName());
                    info.setLastName(trainee.getUser().getLastName());
                    return info;
                }).toList();

        dto.setTrainees(trainees);
        return dto;
    }


}
