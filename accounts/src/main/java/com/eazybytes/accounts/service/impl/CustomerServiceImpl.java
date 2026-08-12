package com.eazybytes.accounts.service.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.eazybytes.accounts.dto.AccountsDto;
import com.eazybytes.accounts.dto.CardsDto;
import com.eazybytes.accounts.dto.CustomerDetailsDto;
import com.eazybytes.accounts.dto.LoansDto;
import com.eazybytes.accounts.entity.Accounts;
import com.eazybytes.accounts.entity.Customer;
import com.eazybytes.accounts.exception.ResourceNotFoundException;
import com.eazybytes.accounts.mapper.AccountsMapper;
import com.eazybytes.accounts.mapper.CustomerMapper;
import com.eazybytes.accounts.repository.AccountsRepository;
import com.eazybytes.accounts.repository.CustomereRepository;
import com.eazybytes.accounts.service.ICustomerService;
import com.eazybytes.accounts.service.client.CardsFeignClient;
import com.eazybytes.accounts.service.client.LoansFeignClient;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CustomerServiceImpl implements ICustomerService {
	
	private AccountsRepository accountsRepository;
	private CustomereRepository customereRepository;
	private CardsFeignClient cardsFeignClient;
	private LoansFeignClient loansFeignClient;

	@Override
	public CustomerDetailsDto fetchCustomerDetails(String mobileNumber,String correlationId) {
		// TODO Auto-generated method stub
		Customer customer=customereRepository.findByMobileNumber(mobileNumber).orElseThrow(
				()->new ResourceNotFoundException("customer","mobileNumber",mobileNumber)
				);
		
		Accounts accounts=accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
				()->new ResourceNotFoundException("customer","mobileNumber",customer.getCustomerId().toString())
				);
		
		CustomerDetailsDto customerDetailsDto=CustomerMapper.mapToCustomerDetrailsDto(customer, new CustomerDetailsDto());
		customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(accounts, new AccountsDto()));
		
		ResponseEntity<LoansDto> loansdto=loansFeignClient.fetchLoansDetails(correlationId,mobileNumber);
		if(loansdto!=null)
		{
			customerDetailsDto.setLoansDto(loansdto.getBody());
		}
		
		ResponseEntity<CardsDto> cardsDto=cardsFeignClient.fetchCard(correlationId,mobileNumber);
		if(cardsDto!=null)
		{
			customerDetailsDto.setCardsDto(cardsDto.getBody());
		}
		
		return customerDetailsDto;
	}

}
