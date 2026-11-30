package io.github.bubalehich.security.web;

import io.github.bubalehich.security.user.Permission;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Arrays;
import java.util.Set;

@Controller
class PageController {

	@GetMapping("/")
	String home(Authentication authentication, Model model) {
		Set<String> authorities = AuthorityUtils.authorityListToSet(authentication.getAuthorities());
		model.addAttribute("email", authentication.getName());
		model.addAttribute("permissions", Arrays.stream(Permission.values())
				.map(Permission::name)
				.filter(authorities::contains)
				.toList());
		return "home";
	}

	@GetMapping("/login")
	String login() {
		return "login";
	}

	@GetMapping("/logout")
	String logout() {
		return "logout";
	}

}
