package com.wastewise.wastewise.repository;

import com.wastewise.wastewise.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import com.wastewise.wastewise.entity.ComplaintStatus;
import com.wastewise.wastewise.entity.ComplaintCategory;

import java.util.List;


public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByStatus(ComplaintStatus status);

    List<Complaint> findByCategory(ComplaintCategory category);
}
