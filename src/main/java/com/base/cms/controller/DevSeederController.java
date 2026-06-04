package com.base.cms.controller;

import com.base.cms.FullTestDataSeeder;
import com.base.cms.common.response.ApiResponse;
import com.base.cms.service.AccessibleApiService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "Dev Tools: Data Seeder", description = "Các API dùng cho việc seed data giả (chỉ dùng trong MT Dev)")
@RestController
@RequestMapping("/admin/dev")
@Profile("dev")
@SecurityRequirement(name = "bearerAuth")
public class DevSeederController {

    @Autowired
    private FullTestDataSeeder fullTestDataSeeder;

    @Autowired
    private AccessibleApiService accessibleApiService;

    @PostMapping("/seed-test-data")
    @PreAuthorize("hasAuthority('dev:seed-test-data')")
    public ResponseEntity<ApiResponse<String>> seedTestData() {
        fullTestDataSeeder.seedAllTestData();
        return ResponseEntity.ok(ApiResponse.success("Seeded test data successfully!"));
    }

    @GetMapping("/endpoint-permissions")
    @PreAuthorize("hasAuthority('dev:seed-test-data')")
    public ResponseEntity<ApiResponse<Map<String, List<String>>>> getEndpointPermissions() {
        return ResponseEntity.ok(ApiResponse.success(accessibleApiService.getEndpointPermissionsMap()));
    }
} 
