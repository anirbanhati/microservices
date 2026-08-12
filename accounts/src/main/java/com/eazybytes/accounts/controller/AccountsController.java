package com.eazybytes.accounts.controller;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
//import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eazybytes.accounts.configurations.AccountContactDetails;
import com.eazybytes.accounts.constants.AccountsConstants;
import com.eazybytes.accounts.dto.CustomerDto;
import com.eazybytes.accounts.dto.ErrorResponseDto;
import com.eazybytes.accounts.dto.ResponseDto;
import com.eazybytes.accounts.service.IAccountsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

@Tag(
        name = "CRUD REST APIs for Accounts in EazyBank",
        description = "CRUD REST APIs in EazyBank to CREATE, UPDATE, FETCH AND DELETE account details"
)
@RestController
@RequestMapping(path = "/api",produces = {MediaType.APPLICATION_JSON_VALUE})
//@AllArgsConstructor
public class AccountsController {
	
//	@Autowired
//    IAccountsService iAccountsService;

	
	  private final IAccountsService iAccountsService;
	  
	  public AccountsController(IAccountsService iAccountsService) {
	  this.iAccountsService = iAccountsService; }
	 
	
    @Autowired
    AccountContactDetails accountContactDetails;
	@Autowired
	private Environment environment;
    @Value("${build.version}")
    private String buildVersion;

    private static Logger logger= LoggerFactory.getLogger(AccountsController.class);
    @Retry(name = "sayhello",fallbackMethod = "sayhellofallback")
    @GetMapping("/hello")
    public ResponseEntity<String>  sayhello(){
        logger.info("sayhello() invoked");
        //throw new RuntimeException();
        return ResponseEntity.status(HttpStatus.OK).body("API_VERSION= "+buildVersion+"  JAVA_VERSION= "+environment.getProperty("JAVA_HOME"));
    }

    public ResponseEntity<String>  sayhellofallback(Throwable throwable){
        logger.info("sayhellofallback() invoked");
        return ResponseEntity.status(HttpStatus.OK).body("API_VERSION= "+"0.00"+"  JAVA_VERSION= "+"not resolved");
    }
    
    @RateLimiter(name="welcome",fallbackMethod = "welcomefallback")
    @GetMapping("/welcome")
    public ResponseEntity<AccountContactDetails>  welcome(){
        return ResponseEntity.status(HttpStatus.OK).body(accountContactDetails);
    }

    public ResponseEntity<AccountContactDetails>  welcomefallback(Throwable throwable){
        AccountContactDetails acd=new AccountContactDetails();
        acd.setMessage("fallback");
        acd.setContactDetails(null);
        acd.setOnCallSupport(null);
        return ResponseEntity.status(HttpStatus.OK).body(acd);
    }
    
    @Operation(
            summary = "Create Account REST API",
            description = "REST API to create new Customer &  Account inside EazyBank"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "HTTP Status CREATED"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    }
    )
    @PostMapping("/create")
    public ResponseEntity<ResponseDto> createAccount(@Valid @RequestBody CustomerDto customerDto){
        iAccountsService.createAccount(customerDto);
        ResponseDto resp=new ResponseDto();
        resp.setStatusCode(AccountsConstants.STATUS_201);
        resp.setStatusmsg(AccountsConstants.MESSAGE_201);
        /*resp.setStatusCode(AccountsConstants.STATUS_201);
        resp.setStatusmsg(AccountsConstants.MESSAGE_201);*/
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }
    
    @Operation(
            summary = "Fetch Account Details REST API",
            description = "REST API to fetch Customer &  Account details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    }
    )
    @GetMapping("/fetch")
    public ResponseEntity<CustomerDto> fetchaccount(@RequestParam("mobileNumber") @Pattern(regexp="($|[0-9]{10})",message="the mobile number should be of 10 digits")
    String mobileNumber){
    	CustomerDto customerDto=iAccountsService.fetchAccount(mobileNumber);
    	return ResponseEntity.status(HttpStatus.OK).body(customerDto);
    }
    
    @Operation(
            summary = "Update Account Details REST API",
            description = "REST API to update Customer &  Account details based on a account number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    }
    )
    @PutMapping("/update")
    public ResponseEntity<ResponseDto> updateAccountDetails(@Valid @RequestBody CustomerDto customerDto){
    	boolean isupdated=iAccountsService.updateAccount(customerDto);
    	if(isupdated) {
    		
    		return ResponseEntity.status(HttpStatus.OK).body(new ResponseDto(AccountsConstants.STATUS_200,AccountsConstants.MESSAGE_200));
    	}
    	else {

    		return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ResponseDto(AccountsConstants.STATUS_417,AccountsConstants.MESSAGE_417_UPDATE));	
    	}
    }
    
    @Operation(
            summary = "Delete Account & Customer Details REST API",
            description = "REST API to delete Customer &  Account details based on a mobile number"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "HTTP Status OK"
            ),
            @ApiResponse(
                    responseCode = "417",
                    description = "Expectation Failed"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "HTTP Status Internal Server Error",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponseDto.class)
                    )
            )
    }
    )
    @DeleteMapping("/delete")
    public ResponseEntity<ResponseDto> deleteAccountDetails(@RequestParam("mobileNumber") @Pattern(regexp="($|[0-9]{10})",message="the mobile number should be of 10 digits")
    String mobileNumber){
    	boolean isDeleted=iAccountsService.deleteAccount(mobileNumber);
		if(isDeleted) {
		    		
		    		return ResponseEntity.status(HttpStatus.OK).body(new ResponseDto(AccountsConstants.STATUS_200,AccountsConstants.MESSAGE_200));
		    	}
		    	else {
		
//		    		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseDto(AccountsConstants.STATUS_500,AccountsConstants.MESSAGE_500));	
		    		return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new ResponseDto(AccountsConstants.STATUS_417,AccountsConstants.MESSAGE_417_DELETE));
		    	}
    }
}
