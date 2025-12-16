package kr.hwkang.loawork.config;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

/**
 * Google Sheets API 설정
 * Google Sheets API 클라이언트를 초기화하고 Bean으로 등록
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class GoogleSheetsConfig {

    private static final String APPLICATION_NAME = "Lost Ark Raid Manager";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList(SheetsScopes.SPREADSHEETS);

    private final GoogleApiProperties googleApiProperties;

    /**
     * Google Sheets API 클라이언트 Bean 생성
     */
    @Bean
    public Sheets googleSheetsService() throws GeneralSecurityException, IOException {
        log.info("Initializing Google Sheets API client");

        final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();

        // 서비스 계정 인증 파일에서 credentials 로드
        GoogleCredentials credentials;
        try (FileInputStream serviceAccountStream =
                new FileInputStream(googleApiProperties.getSheets().getCredentialsPath())) {
            credentials = GoogleCredentials.fromStream(serviceAccountStream)
                    .createScoped(SCOPES);
        }

        return new Sheets.Builder(HTTP_TRANSPORT, JSON_FACTORY, new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }
}
