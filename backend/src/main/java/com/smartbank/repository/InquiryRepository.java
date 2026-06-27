package com.smartbank.repository;

import com.smartbank.domain.Inquiry;
import com.smartbank.domain.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findByApplicationOrderByCreatedAtDesc(LoanApplication application);
}
