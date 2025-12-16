package kr.hwkang.loawork.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 로스트아크 캐릭터 정보 DTO
 * Lost Ark Open API의 캐릭터 목록 응답 데이터
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LostArkCharacterDto {
    /**
     * 서버명
     */
    @JsonProperty("ServerName")
    private String serverName;

    /**
     * 캐릭터명
     */
    @JsonProperty("CharacterName")
    private String characterName;

    /**
     * 클래스명
     */
    @JsonProperty("CharacterClassName")
    private String characterClassName;

    /**
     * 아이템 레벨
     */
    @JsonProperty("ItemMaxLevel")
    private String itemMaxLevel;

    /**
     * 아이템 평균 레벨 (숫자)
     */
    @JsonProperty("ItemAvgLevel")
    private String itemAvgLevel;
}
