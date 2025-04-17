package com.rezi.rest.config;


import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomMetricsConfig {

    private final MeterRegistry meterRegistry;

    private Counter trainingCreatedCounter;
    private Counter traineeRegisteredCounter;

    @PostConstruct
    public void initMetrics() {
        trainingCreatedCounter = Counter.builder("custom.training.created")
                .description("Number of trainings created")
                .register(meterRegistry);

        traineeRegisteredCounter = Counter.builder("custom.trainee.registered")
                .description("Number of trainees registered")
                .register(meterRegistry);
    }

    public void incrementTrainingCreated() {
        trainingCreatedCounter.increment();
    }

    public void incrementTraineeRegistered() {
        traineeRegisteredCounter.increment();
    }
}
