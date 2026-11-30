package io.github.bubalehich.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ExceptionMappingAuthenticationFailureHandler;

import java.util.Map;

import static io.github.bubalehich.security.user.Permission.VIEW_ADMIN;
import static io.github.bubalehich.security.user.Permission.VIEW_INFO;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) {
		return http
				.authorizeHttpRequests(requests -> requests
						.requestMatchers(HttpMethod.GET, "/about").permitAll()
						.requestMatchers("/login", "/error", "/style.css").permitAll()
						.requestMatchers(HttpMethod.GET, "/info").hasAuthority(VIEW_INFO.name())
						.requestMatchers("/admin/**").hasAuthority(VIEW_ADMIN.name())
						.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/login")
						.usernameParameter("email")
						.failureHandler(loginFailureHandler()))
				.logout(logout -> logout.logoutSuccessUrl("/login?logout"))
				.httpBasic(withDefaults())
				.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	private static ExceptionMappingAuthenticationFailureHandler loginFailureHandler() {
		ExceptionMappingAuthenticationFailureHandler handler = new ExceptionMappingAuthenticationFailureHandler();
		handler.setDefaultFailureUrl("/login?error");
		handler.setExceptionMappings(Map.of(LockedException.class.getName(), "/login?blocked"));
		return handler;
	}

}
