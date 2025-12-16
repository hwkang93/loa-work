package kr.hwkang.loawork.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 캐릭터 도메인 모델
 * Google Sheets 시트3 (캐릭터정보)에 저장되는 데이터 구조
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Character {
    /**
     * 소유자 (나/짝꿍)
     */
    private String owner;

    /**
     * 캐릭터명
     */
    private String characterName;

    /**
     * 서버명
     */
    private String serverName;

    /**
     * 직업
     */
    private String characterClass;

    /**
     * 아이템 레벨
     */
    private String itemLevel;

    /**
     * 대표 캐릭터 여부
     */
    private Boolean isMain;

    /**
     * 정렬 순서 (1-6)
     */
    private Integer displayOrder;

    /**
     * 마지막 업데이트 시간
     */
    private String lastUpdated;
}
