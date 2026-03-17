package com.wastewise.wastewise.service;

import com.wastewise.wastewise.dto.ComplaintRequest;
import com.wastewise.wastewise.entity.*;
import com.wastewise.wastewise.exception.ResourceNotFoundException;
import com.wastewise.wastewise.repository.ComplaintRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;

    public ComplaintService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    //CREATE
    public Complaint createComplaint(ComplaintRequest request) {

        validateCategoryFields(request);
        validateCitizenFields(request);

        Complaint complaint = new Complaint();

        complaint.setCategory(request.getCategory());
        complaint.setCitizenName(request.getCitizenName());
        complaint.setCitizenEmail(request.getCitizenEmail());
        complaint.setCitizenPhone(request.getCitizenPhone());
        complaint.setSubCategory(request.getSubCategory());
        complaint.setDescription(request.getDescription());
        complaint.setLocation(request.getLocation());

        complaint.setIssueDate(request.getIssueDate());
        complaint.setUrgencyLevel(request.getUrgencyLevel());
        complaint.setSatisfactionRating(request.getSatisfactionRating());

        complaint.setInfrastructureType(request.getInfrastructureType());
        complaint.setEnvironmentalRiskLevel(request.getEnvironmentalRiskLevel());

        complaint.setStatus(ComplaintStatus.SUBMITTED);
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setUpdatedAt(LocalDateTime.now());

        return complaintRepository.save(complaint);
    }

    private void validateCitizenFields(ComplaintRequest request) {
        if (request.getCitizenName() == null || request.getCitizenName().trim().isEmpty()) {
            throw new RuntimeException("Citizen name is required");
        }
        if (request.getCitizenEmail() == null || request.getCitizenEmail().trim().isEmpty()) {
            throw new RuntimeException("Citizen email is required");
        }
    }

    //GET ALL
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    //GET BY ID
    public Complaint getComplaintById(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
    }


    //validate category fields
    private void validateCategoryFields(ComplaintRequest request) {

        if (request.getCategory() == ComplaintCategory.INFRASTRUCTURE
                && request.getInfrastructureType() == null) {
            throw new RuntimeException("Infrastructure type is required for infrastructure complaints");
        }

        if (request.getCategory() == ComplaintCategory.SERVICE_QUALITY
                && request.getSatisfactionRating() == null) {
            throw new RuntimeException("Satisfaction rating is required for service quality complaints");
        }

        if (request.getCategory() == ComplaintCategory.ENVIRONMENTAL
                && request.getEnvironmentalRiskLevel() == null) {
            throw new RuntimeException("Environmental risk level is required for environmental complaints");
        }
    }


    //supervisor end - update status of complaints
    public Complaint updateComplaintStatus(Long id, ComplaintStatus newStatus) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        // General feedback complaints should remain in SUBMITTED state only
        if (complaint.getCategory() == ComplaintCategory.GENERAL_FEEDBACK) {
            throw new RuntimeException("Status cannot be updated for general feedback complaints");
        }

        ComplaintStatus currentStatus = complaint.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new RuntimeException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus
            );
        }

        complaint.setStatus(newStatus);
        complaint.setUpdatedAt(LocalDateTime.now());

        return complaintRepository.save(complaint);
    }
    //status transition validation method
    private boolean isValidTransition(ComplaintStatus current, ComplaintStatus next) {

        return switch (current) {
            case SUBMITTED -> next == ComplaintStatus.UNDER_REVIEW;
            case UNDER_REVIEW -> next == ComplaintStatus.IN_PROGRESS;
            case IN_PROGRESS -> next == ComplaintStatus.RESOLVED;
            case RESOLVED -> next == ComplaintStatus.CLOSED;
            case CLOSED -> false;
        };
    }

    //Filtering Endpoints
    public List<Complaint> getByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status);
    }

    public List<Complaint> getByCategory(ComplaintCategory category) {
        return complaintRepository.findByCategory(category);
    }

}
