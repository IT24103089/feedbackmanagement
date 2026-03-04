package com.wastewise.wastewise.controller;

import com.wastewise.wastewise.entity.Complaint;
import com.wastewise.wastewise.entity.ComplaintStatus;
import com.wastewise.wastewise.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/supervisor/complaints")
@CrossOrigin
public class SupervisorComplaintController {

    private final ComplaintService complaintService;

    public SupervisorComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Complaint> updateStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status) {

        Complaint updatedComplaint =
                complaintService.updateComplaintStatus(id, status);

        return ResponseEntity.ok(updatedComplaint);
    }
}

