package com.pank.loan_approval_service.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pank.loan_approval_service.entity.SystemConfiguration;
import com.pank.loan_approval_service.repository.SystemConfigurationRepository;

@RestController
@RequestMapping("/api/config")

public class ConfigurationController {
    private final SystemConfigurationRepository configRepository;

    public ConfigurationController(SystemConfigurationRepository configRepository) {
        this.configRepository = configRepository;
    }

    @GetMapping("/parameters")
    public ResponseEntity<Map<String, String>> getLoanParameters() {
        Map<String, String> params = new HashMap<>();
        
        // Values from DB with defaults if not found
        String euribor = configRepository.findById("EURIBOR_6M")
                .map(SystemConfiguration::getValue)
                .orElse("3.5");
        
        String maxAge = configRepository.findById("MAX_AGE_LIMIT")
                .map(SystemConfiguration::getValue)
                .orElse("70");

        params.put("euribor", euribor);
        params.put("maxAge", maxAge);
        
        return ResponseEntity.ok(params);
    }
}
