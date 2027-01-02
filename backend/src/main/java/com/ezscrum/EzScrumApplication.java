package com.ezscrum;

import javax.crypto.SecretKey;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.ezscrum.infrastructure.config.ConfigEncryptionUtil;
import com.ezscrum.infrastructure.config.ConfigKeyStoreManager;

@SpringBootApplication
public class EzScrumApplication {

    public static void main(String[] args) {
        if (args != null && args.length >= 1 && "--init-keystore".equals(args[0])) {
            ConfigKeyStoreManager.loadOrCreateSecretKey(true);
            System.out.println("Initialized PKCS12 KeyStore at: " + ConfigKeyStoreManager.resolveKeyStorePath().toAbsolutePath());
            return;
        }
        if (args != null && args.length >= 2 && "--encrypt-secret".equals(args[0])) {
            SecretKey secretKey = ConfigEncryptionUtil.resolveSecretKey(true);
            System.out.println(ConfigEncryptionUtil.encrypt(args[1], secretKey));
            return;
        }
        SpringApplication.run(EzScrumApplication.class, args);
    }
}
