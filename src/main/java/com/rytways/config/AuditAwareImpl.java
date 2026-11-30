package com.rytways.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("auditAwareImpl")
public class AuditAwareImpl implements AuditorAware<Integer> {

	public Optional<Integer> getCurrentAuditor() {
		if (SecurityContextHolder.getContext().getAuthentication() == null) {
			// Scheduled job case
			return Optional.of(1); // SYSTEM user id
		}

		Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

		if (principal instanceof CustomUserDetails) {
			return Optional.of(((CustomUserDetails) principal).getUserId());
		}

		return Optional.of(1); // fallback SYSTEM
	}
}