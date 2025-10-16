/**
 * 
 */
package com.krk.am.controller;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 
 */

@RequestMapping("/v1/info")
@RestController
public class MainController {

	@Value("${spring.application.name}")
	private String applicationName;
	
	@Autowired
	private BuildProperties buildProperties;
	
	@GetMapping
	private ResponseEntity<?> getApplicationInformation() {
		
		Map<Object,Object> info = new HashMap<>();
		
		info.put("Application Name", applicationName);
		info.put("Application Version", buildProperties.getVersion());
		info.put("Application Start Date", Instant.now());
		info.put("Application Author", "Rajkumar");
		info.put("Application Java Version", System.getProperty("java.specification.version"));
		
		return ResponseEntity.ok(info);
	}
	
}
