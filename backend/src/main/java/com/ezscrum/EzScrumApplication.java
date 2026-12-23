package com.ezscrum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.ezscrum.infrastructure.config.ConfigEncryptionUtil;

@SpringBootApplication
public class EzScrumApplication {

    public static void main(String[] args) {
        if (args != null && args.length >= 2 && "--encrypt-secret".equals(args[0])) {
            String masterKey = ConfigEncryptionUtil.resolveMasterKey(true);
            System.out.println(ConfigEncryptionUtil.encrypt(args[1], masterKey));
            return;
        }
        SpringApplication.run(EzScrumApplication.class, args);
    }
}
