package com.vickyshub.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

	private static final Pattern JDBC = Pattern.compile("jdbc:mysql://([^/?]+)");

	private final Environment environment;

	public HealthController(Environment environment) {
		this.environment = environment;
	}

	@GetMapping("/api/health")
	public Map<String, String> health() {
		String[] active = environment.getActiveProfiles();
		String profile = active.length > 0 ? active[0] : environment.getProperty("spring.profiles.default", "prod");
		String url = environment.getProperty("spring.datasource.url", "");
		Matcher matcher = JDBC.matcher(url);
		Map<String, String> body = new LinkedHashMap<>();
		body.put("status", "ok");
		body.put("profile", profile);
		body.put("database", matcher.find() ? matcher.group(1) : "");
		return body;
	}
}
