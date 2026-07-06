package com.smartbank.repository;

import com.smartbank.domain.ApplicationStatus;
import com.smartbank.domain.LoanApplication;
import com.smartbank.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByApplicantOrderBySubmittedAtDesc(User applicant);
    List<LoanApplication> findAllByOrderBySubmittedAtDesc();
    List<LoanApplication> findByStatusOrderBySubmittedAtDesc(ApplicationStatus status);

    @Query("SELECT a FROM LoanApplication a WHERE " +
           "LOWER(a.applicant.fullName) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(a.applicant.email) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "ORDER BY a.submittedAt DESC")
    List<LoanApplication> searchQueue(@Param("q") String query);
}
