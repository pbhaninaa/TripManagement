package com.TripsManagement.TripsManagement.modules.loan;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanConfigurationDto {

    private BigDecimal interestPercentage;
    private Integer maxLoanTermMonths;
    private BigDecimal clientLoanLimit;
    private BigDecimal minimumLoanAmount;
    private Boolean loanEnabled;
}
