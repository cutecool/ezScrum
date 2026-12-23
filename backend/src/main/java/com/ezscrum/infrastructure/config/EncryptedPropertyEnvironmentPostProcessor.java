package com.ezscrum.infrastructure.config;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.EnumerablePropertySource;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;

/**
 * Decrypts any {@code ENC(...)} property values in {@code application.yml} / external config files
 * using {@link ConfigEncryptionUtil} before beans (such as DataSource or JWT) are initialized.
 */
public class EncryptedPropertyEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String DECRYPTED_SOURCE_NAME = "ezscrumDecryptedProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Map<String, Object> decrypted = new LinkedHashMap<>();
        String masterKey = null;

        for (PropertySource<?> propertySource : environment.getPropertySources()) {
            if (!(propertySource instanceof EnumerablePropertySource<?> enumerable)) {
                continue;
            }
            for (String name : enumerable.getPropertyNames()) {
                if (decrypted.containsKey(name)) {
                    continue;
                }
                Object rawValue = enumerable.getProperty(name);
                if (rawValue instanceof String strVal && ConfigEncryptionUtil.isEncrypted(strVal)) {
                    if (masterKey == null) {
                        masterKey = resolveMasterKey(environment);
                    }
                    decrypted.put(name, ConfigEncryptionUtil.decrypt(strVal, masterKey));
                }
            }
        }

        if (!decrypted.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource(DECRYPTED_SOURCE_NAME, decrypted));
        }
    }

    private String resolveMasterKey(ConfigurableEnvironment environment) {
        String propKey = environment.getProperty(ConfigEncryptionUtil.SYS_CONFIG_KEY);
        if (propKey != null && !propKey.isBlank()) {
            return propKey.trim();
        }
        return ConfigEncryptionUtil.resolveMasterKey(false);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
