package com.smartbank.repository;

import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByApplicantOrderBySubmittedAtDesc(User applicant);
    List<LoanApplication> findAllByOrderBySubmittedAtDesc();
}
