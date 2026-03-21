package com.wastewise.wastewise.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String complaintRef;

    @Enumerated(EnumType.STRING)
    private ComplaintCategory category;

    private String subCategory;

    @Column(length = 1000)
    private String description;

    private String location;

    // citizen details (for notifications / contact)
    private String citizenName;
    private String citizenEmail;
    private String citizenPhone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id")
    @JsonIgnore
    private Citizen citizen;

    //common structured fields
    private LocalDate issueDate;
    private String urgencyLevel;
    private Integer satisfactionRating;

    //category-specific structured fields
    private String infrastructureType;
    private String environmentalRiskLevel;

    @Enumerated(EnumType.STRING)
    private ComplaintStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
