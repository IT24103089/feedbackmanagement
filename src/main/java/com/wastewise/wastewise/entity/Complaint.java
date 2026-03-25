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

    // Legacy citizen details stored directly on complaint table (older data).
    // Kept read-only so we can backfill `citizen_id` without breaking existing rows.
    @JsonIgnore
    @Column(name = "citizen_name", insertable = false, updatable = false)
    private String legacyCitizenName;

    @JsonIgnore
    @Column(name = "citizen_email", insertable = false, updatable = false)
    private String legacyCitizenEmail;

    @JsonIgnore
    @Column(name = "citizen_phone", insertable = false, updatable = false)
    private String legacyCitizenPhone;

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

    // JSON properties used by frontend (served from the normalized FK if present)
    public String getCitizenName() {
        if (citizen != null && citizen.getName() != null) return citizen.getName();
        return legacyCitizenName;
    }

    public String getCitizenEmail() {
        if (citizen != null && citizen.getEmail() != null) return citizen.getEmail();
        return legacyCitizenEmail;
    }

    public String getCitizenPhone() {
        if (citizen != null && citizen.getPhone() != null) return citizen.getPhone();
        return legacyCitizenPhone;
    }
}
