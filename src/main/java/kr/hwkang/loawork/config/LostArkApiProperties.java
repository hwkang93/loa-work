package kr.hwkang.loawork.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * API 설정 프로퍼티
 * application-secrets.yml 파일에서 API 키와 설정을 로드
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "lostark.api")
public class LostArkApiProperties {
    /**
     * 로스트아크 Open API 키
     */
    private String key;
}
