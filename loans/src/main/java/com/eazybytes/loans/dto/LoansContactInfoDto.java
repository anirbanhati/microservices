package com.eazybytes.loans.dto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "loans")

public class LoansContactInfoDto {
	public String getMessage() {
		return message;
	}
	public Map<String, String> getContactDetails() {
		return contactDetails;
	}
	public List<String> getOnCallSupport() {
		return onCallSupport;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public void setContactDetails(Map<String, String> contactDetails) {
		this.contactDetails = contactDetails;
	}
	public void setOnCallSupport(List<String> onCallSupport) {
		this.onCallSupport = onCallSupport;
	}
	public LoansContactInfoDto() {
		super();
	}
	private String message;
    private Map<String, String> contactDetails;
    private List<String> onCallSupport;

}
