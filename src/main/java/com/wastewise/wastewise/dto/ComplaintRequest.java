package com.wastewise.wastewise.dto;

import com.wastewise.wastewise.entity.ComplaintCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ComplaintRequest {

    private ComplaintCategory category;

    private String citizenName;
    private String citizenEmail;
    private String citizenPhone;

    private String subCategory;
    private String description;
    private String location;

    private LocalDate issueDate;
    private String urgencyLevel;
    private Integer satisfactionRating;

    private String infrastructureType;
    private String environmentalRiskLevel;
}
