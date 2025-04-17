package com.rezi.rest.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrainingType {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private int trainingTypeId;

    @Column(nullable = false, length = 50)
    private String trainingTypeName;

    @JsonCreator
    public static TrainingType fromString(String name) {
        return new TrainingType(0, name);
    }
}
