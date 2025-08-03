package com.eazybytes.accounts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.Getter;

@Data
@Getter
@Schema(
        name = "Accounts",
        description = "Schema to hold Account information"
)
public class AccountsDto {
	@Schema(
            description = "Account Number of Eazy Bank account", example = "3454433243"
    )
	@NotEmpty(message = "Account number cant be empty")
    private Long accountNumber;
	@Schema(
            description = "Account type of Eazy Bank account", example = "Savings"
    )
	@NotEmpty(message = "Account type cant be empty")
    private String accountType;
	@Schema(
            description = "Eazy Bank branch address", example = "123 NewYork"
    )
	@NotEmpty(message = "Branch Address cant be empty")
    private String branchAddress;
}
