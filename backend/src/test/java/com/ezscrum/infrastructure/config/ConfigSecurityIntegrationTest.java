package com.ezscrum.infrastructure.config;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.ezscrum.shared.adapter.out.persistence.BaseGatewayTest;

@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "management.endpoint.health.show-details=always"
})
class ConfigSecurityIntegrationTest extends BaseGatewayTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void configEncryptionRoundTripAndWrongKeyRejection() {
        String key = "unit-test-master-key-2026";
        String enc = ConfigEncryptionUtil.encrypt("s3cr3t-db-pass!", key);
        assertTrue(ConfigEncryptionUtil.isEncrypted(enc));
        assertEquals("s3cr3t-db-pass!", ConfigEncryptionUtil.decrypt(enc, key));

        assertThrows(IllegalStateException.class,
                () -> ConfigEncryptionUtil.decrypt(enc, "wrong-master-key"));
    }

    @Test
    void actuatorHealthUsesRelativeEzscrumHomeInsteadOfAbsoluteOsPath() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.diskSpace.status").value("UP"))
                .andExpect(jsonPath("$.components.diskSpace.details.path").value("ezscrum_home"))
                .andExpect(content().string(not(containsString("Users"))))
                .andExpect(content().string(not(containsString(":\\"))));
    }
}
