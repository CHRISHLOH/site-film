package org.sitefilm.contentservice.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.security.interfaces.RSAPublicKey;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "jwt.rsa")
public class RsaKeyProperties {

    private String publicKeyPem;

    public RSAPublicKey getPublicKey() {
        return RsaKeyProvider.parsePkcs8PublicKey(publicKeyPem);
    }
}
