package io.github.bubalehich.security.web;

import io.github.bubalehich.security.login.LoginAttemptService;
import io.github.bubalehich.security.login.LoginAttemptService.BlockedUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/admin")
class AdminController {

	private final LoginAttemptService loginAttemptService;

	AdminController(LoginAttemptService loginAttemptService) {
		this.loginAttemptService = loginAttemptService;
	}

	@GetMapping
	Admin admin(Principal principal) {
		return new Admin("Admin area", principal.getName());
	}

	@GetMapping("/blocked-users")
	List<BlockedUser> blockedUsers() {
		return loginAttemptService.blockedUsers();
	}

	record Admin(String message, String user) {
	}

}
