package com.eazybytes.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;

@Data
@Getter
@Schema(
        name = "CustomerDetails",
        description = "Schema to hold Customer Details information"
)
public class CustomerDetailsDto {

	@Schema(
            description = "Name of the customer", example = "Eazy Bytes"
    )
	@NotEmpty(message = "Name cannot be empty")
	@Size(min=3,max=26,message = "the length of name is not between 3 and 26")
    private String name;
	@Schema(
            description = "Email address of the customer", example = "tutor@eazybytes.com"
    )
	@NotEmpty(message = "Email adress cannot be empty")
	@Email(message = "The given email is of invalid format")
    private String email;
	@Schema(
            description = "Mobile Number of the customer", example = "9345432123"
    )
	@Pattern(regexp="($|[0-9]{10})",message="the mobile number must be of 10 digits")
    private String mobileNumber;
	@Schema(
            description = "Accounts detail of the customer"
    )
    private AccountsDto accountsDto;
	@Schema(
            description = "loans detail of the customer"
    )
    private LoansDto loansDto;
	@Schema(
            description = "Cards detail of the customer"
    )
    private CardsDto cardsDto;
}
