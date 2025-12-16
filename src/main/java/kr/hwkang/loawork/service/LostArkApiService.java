package kr.hwkang.loawork.service;

import kr.hwkang.loawork.config.LostArkApiProperties;
import kr.hwkang.loawork.dto.LostArkCharacterDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 로스트아크 Open API 서비스
 * Lost Ark Open API를 호출하여 캐릭터 정보를 조회
 */
@Slf4j
@Service
public class LostArkApiService {

    private static final String LOSTARK_API_BASE_URL = "https://developer-lostark.game.onstove.com";
    private static final String CHARACTERS_ENDPOINT = "/characters/{characterName}/siblings";

    private final LostArkApiProperties apiProperties;
    private final WebClient webClient;

    /**
     * WebClient Bean 생성 (생성자 주입)
     */
    public LostArkApiService(LostArkApiProperties apiProperties) {
        this.apiProperties = apiProperties;
        this.webClient = WebClient.builder()
                .baseUrl(LOSTARK_API_BASE_URL)
                .defaultHeader("authorization", "bearer " + apiProperties.getKey())
                .defaultHeader("accept", "application/json")
                .build();
    }

    /**
     * 캐릭터명으로 계정의 모든 캐릭터 목록 조회
     * Lost Ark API의 siblings 엔드포인트를 사용하여 같은 계정의 모든 캐릭터 조회
     *
     * @param characterName 조회할 캐릭터명
     * @return 캐릭터 목록
     */
    public List<LostArkCharacterDto> getCharactersBySiblings(String characterName) {
        log.info("Fetching characters for: {}", characterName);

        try {
            List<LostArkCharacterDto> characters = webClient.get()
                    .uri(CHARACTERS_ENDPOINT, characterName)
                    .retrieve()
                    .bodyToFlux(LostArkCharacterDto.class)
                    .collectList()
                    .block();

            log.info("Successfully fetched {} characters", characters != null ? characters.size() : 0);
            return characters;
        } catch (Exception e) {
            log.error("Error fetching characters for {}: {}", characterName, e.getMessage());
            throw new RuntimeException("로스트아크 API 호출 중 오류가 발생했습니다: " + e.getMessage(), e);
        }
    }

    /**
     * 캐릭터명으로 계정의 모든 캐릭터 목록 조회 (비동기)
     *
     * @param characterName 조회할 캐릭터명
     * @return 캐릭터 목록 Mono
     */
    public Mono<List<LostArkCharacterDto>> getCharactersBySiblingsAsync(String characterName) {
        log.info("Async fetching characters for: {}", characterName);

        return webClient.get()
                .uri(CHARACTERS_ENDPOINT, characterName)
                .retrieve()
                .bodyToFlux(LostArkCharacterDto.class)
                .collectList()
                .doOnSuccess(characters ->
                    log.info("Successfully fetched {} characters", characters != null ? characters.size() : 0))
                .doOnError(e ->
                    log.error("Error fetching characters for {}: {}", characterName, e.getMessage()));
    }
}
