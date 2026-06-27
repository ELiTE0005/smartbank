package com.smartbank.domain;

/** Maps to the Employment Type points table in docs/phase1/01-credit-scoring-criteria.md */
public enum EmploymentType {
    GOVERNMENT_PSU(15),
    SALARIED_MNC_LISTED(12),
    SALARIED_PRIVATE_OTHER(9),
    SELF_EMPLOYED_AUDITED(8),
    SELF_EMPLOYED_UNVERIFIABLE(3);

    private final int points;

    EmploymentType(int points) {
        this.points = points;
    }

    public int points() {
        return points;
    }
}
