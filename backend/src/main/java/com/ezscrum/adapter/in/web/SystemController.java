package com.ezscrum.adapter.in.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ezscrum.infrastructure.config.SystemProperties;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/system")
@Tag(name = "System", description = "System metadata and version endpoints")
public class SystemController {

    private final SystemProperties systemProperties;

    public SystemController(SystemProperties systemProperties) {
        this.systemProperties = systemProperties;
    }

    public record SystemVersionResponse(
            String name,
            String version,
            String copyrightYear
    ) {
    }

    @GetMapping("/version")
    @SecurityRequirements
    @Operation(summary = "Get system version and copyright metadata",
            description = "Returns dynamic application version and copyright year without requiring authentication.")
    public SystemVersionResponse getVersion() {
        return new SystemVersionResponse(
                systemProperties.getName(),
                systemProperties.getVersion(),
                systemProperties.getCopyrightYear()
        );
    }
}
