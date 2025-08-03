package com.eazybytes.loans.service.impl;

import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.eazybytes.loans.constants.LoansConstants;
import com.eazybytes.loans.dto.LoansDto;
import com.eazybytes.loans.entity.Loans;
import com.eazybytes.loans.exception.LoanAlreadyExistsException;
import com.eazybytes.loans.exception.ResourceNotFoundException;
import com.eazybytes.loans.loansMapper.LoansMapper;
import com.eazybytes.loans.repository.LoansRepository;
import com.eazybytes.loans.service.ILoansService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class LoansServiceImpl implements ILoansService{

	private LoansRepository loansRepository;
	@Override
	public void createLoan(String mobileNumber) {
		// TODO Auto-generated method stub
		Optional<Loans> loans=loansRepository.findByMobileNumber(mobileNumber);
		if(loans.isPresent()) {
			throw new LoanAlreadyExistsException("Loans already exists with "+mobileNumber);
		}
		loansRepository.save(createNew(mobileNumber));
	}

	@Override
	public LoansDto fetchLoan(String mobileNumber) {
		// TODO Auto-generated method stub
		Loans loans=loansRepository.findByMobileNumber(mobileNumber).orElseThrow(
				()-> new ResourceNotFoundException("loan", "mobileNumber", mobileNumber)
				);
		return LoansMapper.mapToloansDto(loans, new LoansDto());
	}

	@Override
	public boolean updateLoan(LoansDto loansdto) {
		// TODO Auto-generated method stub
		Loans loans=loansRepository.findByLoanNumber(loansdto.getLoanNumber()).orElseThrow(
				()-> new ResourceNotFoundException("loan", "LoanNumber", loansdto.getLoanNumber())
				);
		LoansMapper.mapToLoans(loansdto, loans);
		loansRepository.save(loans);
		return true;
	}

	@Override
	public boolean deleteLoan(String mobileNumber) {
		// TODO Auto-generated method stub
		Loans loans=loansRepository.findByMobileNumber(mobileNumber).orElseThrow(
				()-> new ResourceNotFoundException("loan", "mobileNumber", mobileNumber)
				);
		loansRepository.deleteById(loans.getLoanId());
		return true;
	}

	private Loans createNew(String mobileNumber) {
		Loans newLoan=new Loans();
		long randomLoanNumber = 100000000000L + new Random().nextInt(900000000);
        newLoan.setLoanNumber(Long.toString(randomLoanNumber));
		newLoan.setOutstandingAmount(0);
		newLoan.setLoanType(LoansConstants.HOME_LOAN);
		newLoan.setTotalLoan(LoansConstants.NEW_LOAN_LIMIT);
		newLoan.setAmountPaid(0);
		newLoan.setMobileNumber(mobileNumber);
		return newLoan;
	}
}
