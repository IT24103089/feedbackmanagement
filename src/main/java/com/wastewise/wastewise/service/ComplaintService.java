package com.wastewise.wastewise.service;

import com.wastewise.wastewise.dto.ComplaintRequest;
import com.wastewise.wastewise.entity.*;
import com.wastewise.wastewise.exception.ResourceNotFoundException;
import com.wastewise.wastewise.repository.CitizenRepository;
import com.wastewise.wastewise.repository.ComplaintRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CitizenRepository citizenRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                            CitizenRepository citizenRepository) {
        this.complaintRepository = complaintRepository;
        this.citizenRepository = citizenRepository;
    }

    //CREATE
    public Complaint createComplaint(ComplaintRequest request) {

        validateCategoryFields(request);
        validateCitizenDetails(request);

        Complaint complaint = new Complaint();
        Citizen citizen = upsertCitizen(request);

        complaint.setCategory(request.getCategory());
        complaint.setCitizen(citizen);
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

        Complaint saved = complaintRepository.save(complaint);
        // Persist a stable business reference (e.g., WW-000123) in DB
        saved.setComplaintRef(buildComplaintRef(saved.getId()));
        return complaintRepository.save(saved);
    }

    //GET ALL
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(this::ensureComplaintReferenceAndCitizenFk)
                .toList();
    }

    //GET BY ID
    public Complaint getComplaintById(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        return ensureComplaintReferenceAndCitizenFk(complaint);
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

    private void validateCitizenDetails(ComplaintRequest request) {
        if (Objects.isNull(request.getCitizenName()) || request.getCitizenName().trim().isEmpty()) {
            throw new RuntimeException("Citizen name is required");
        }
        if (Objects.isNull(request.getCitizenEmail()) || request.getCitizenEmail().trim().isEmpty()) {
            throw new RuntimeException("Citizen email is required");
        }
    }

    private Citizen upsertCitizen(ComplaintRequest request) {
        String email = request.getCitizenEmail().trim().toLowerCase();
        String name = request.getCitizenName().trim();
        String phone = request.getCitizenPhone();

        Citizen citizen = citizenRepository.findByEmailIgnoreCase(email)
                .orElseGet(Citizen::new);
        citizen.setEmail(email);
        citizen.setName(name);
        citizen.setPhone(phone);
        return citizenRepository.save(citizen);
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
        return complaintRepository.findByStatus(status).stream()
                .map(this::ensureComplaintReferenceAndCitizenFk)
                .toList();
    }

    public List<Complaint> getByCategory(ComplaintCategory category) {
        return complaintRepository.findByCategory(category).stream()
                .map(this::ensureComplaintReferenceAndCitizenFk)
                .toList();
    }

    private Complaint ensureComplaintReferenceAndCitizenFk(Complaint complaint) {
        // Backfill citizen_id for legacy rows created before citizen FK existed
        backfillCitizenFkIfMissing(complaint);

        if (complaint.getComplaintRef() == null || complaint.getComplaintRef().isBlank()) {
            complaint.setComplaintRef(buildComplaintRef(complaint.getId()));
            complaint = complaintRepository.save(complaint); // persists complaintRef
        }
        return complaint;
    }

    private String buildComplaintRef(Long id) {
        return "WW-" + String.format("%06d", id);
    }

    private void backfillCitizenFkIfMissing(Complaint complaint) {
        // If citizen_id already exists, do nothing
        if (complaint.getCitizen() != null) return;

        String email = complaint.getLegacyCitizenEmail();
        if (email == null || email.isBlank()) return;

        Citizen citizen = citizenRepository.findByEmailIgnoreCase(email.trim())
                .orElseGet(Citizen::new);
        citizen.setEmail(email.trim().toLowerCase());
        citizen.setName(complaint.getLegacyCitizenName());
        citizen.setPhone(complaint.getLegacyCitizenPhone());
        citizenRepository.save(citizen);

        complaint.setCitizen(citizen);
        complaintRepository.save(complaint);
    }

}
