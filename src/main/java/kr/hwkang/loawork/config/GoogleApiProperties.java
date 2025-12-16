package kr.hwkang.loawork.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Google API 설정 프로퍼티
 * application-secrets.yml 파일에서 Google API 설정을 로드
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "google")
public class GoogleApiProperties {
    private Sheets sheets = new Sheets();
    private Calendar calendar = new Calendar();

    @Getter
    @Setter
    public static class Sheets {
        /**
         * Google Sheets API 인증 파일 경로
         */
        private String credentialsPath;

        /**
         * Google Sheets 스프레드시트 ID
         */
        private String spreadsheetId;
    }

    @Getter
    @Setter
    public static class Calendar {
        /**
         * Google Calendar ID
         */
        private String calendarId;
    }
}
