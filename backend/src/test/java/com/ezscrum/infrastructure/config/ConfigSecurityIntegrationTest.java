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

import java.nio.file.Files;
import java.nio.file.Path;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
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
    void pkcs12KeyStoreCreationReloadAndWrongPasswordRejection(@TempDir Path tempDir) {
        Path ksPath = tempDir.resolve("ezscrum.p12");
        char[] password = "per-host-random-storepass!".toCharArray();

        SecretKey created = ConfigKeyStoreManager.loadOrCreateSecretKey(ksPath, "ezscrum-config-key", password, true);
        assertTrue(Files.exists(ksPath));

        String encrypted = ConfigEncryptionUtil.encrypt("my-secret-db-pass", created);
        assertTrue(ConfigEncryptionUtil.isEncrypted(encrypted));

        SecretKey reloaded = ConfigKeyStoreManager.loadOrCreateSecretKey(ksPath, "ezscrum-config-key", password, false);
        assertEquals("my-secret-db-pass", ConfigEncryptionUtil.decrypt(encrypted, reloaded));

        assertThrows(IllegalStateException.class,
                () -> ConfigKeyStoreManager.loadOrCreateSecretKey(ksPath, "ezscrum-config-key", "wrong-pass".toCharArray(), false));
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
