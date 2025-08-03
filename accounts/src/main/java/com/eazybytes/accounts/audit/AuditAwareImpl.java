package com.eazybytes.accounts.audit;
import java.util.Optional;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;
@Component("auditAwareImpl")
public class AuditAwareImpl implements AuditorAware<String>{

	@Override
	public Optional getCurrentAuditor() {
		// TODO Auto-generated method stub
		return Optional.of("Accounts_Admin");
	}

}
