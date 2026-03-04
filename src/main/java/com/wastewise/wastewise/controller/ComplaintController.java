package com.wastewise.wastewise.controller;

import com.wastewise.wastewise.dto.ComplaintRequest;
import com.wastewise.wastewise.entity.Complaint;
import com.wastewise.wastewise.entity.ComplaintCategory;
import com.wastewise.wastewise.entity.ComplaintStatus;
import com.wastewise.wastewise.service.ComplaintService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "api/complaints")
@CrossOrigin(origins = "*") //allow frontend later
public class ComplaintController {
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    //CREATE complaint
    @PostMapping
    public ResponseEntity<Complaint> createComplaint(@RequestBody ComplaintRequest request) {
        Complaint complaint = complaintService.createComplaint(request);
        return ResponseEntity.ok(complaint);
    }

    //GET all complaints
    @GetMapping
    public ResponseEntity<List<Complaint>> getComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    //GET complaint by ID
    @GetMapping("/{id}")
    public ResponseEntity<Complaint> getComplaintById(@PathVariable long id) {
        return ResponseEntity.ok(complaintService.getComplaintById(id));
    }

    //GET complaint by status (Filtering for supervisors)
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Complaint>> getByStatus(
            @PathVariable ComplaintStatus status) {
        return ResponseEntity.ok(
                complaintService.getByStatus(status)
        );
    }
    
    //GET complaint by category (Filtering for supervisors)
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Complaint>> getByCategory(
            @PathVariable ComplaintCategory category) {
        return ResponseEntity.ok(
                complaintService.getByCategory(category)
        );
    }

}
