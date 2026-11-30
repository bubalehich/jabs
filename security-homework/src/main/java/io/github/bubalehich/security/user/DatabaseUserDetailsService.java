package io.github.bubalehich.security.user;

import io.github.bubalehich.security.login.LoginAttemptService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
class DatabaseUserDetailsService implements UserDetailsService {

	private final UserAccountRepository userAccountRepository;

	private final LoginAttemptService loginAttemptService;

	DatabaseUserDetailsService(UserAccountRepository userAccountRepository, LoginAttemptService loginAttemptService) {
		this.userAccountRepository = userAccountRepository;
		this.loginAttemptService = loginAttemptService;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		return userAccountRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
				.map(user -> User.withUsername(user.getEmail())
						.password(user.getPassword())
						.authorities(user.getPermissions().stream().map(Permission::name).toArray(String[]::new))
						.disabled(!user.isEnabled())
						.accountLocked(loginAttemptService.isBlocked(user.getEmail()))
						.build())
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
	}

}
