package kr.hwkang.loawork.service;

import kr.hwkang.loawork.dto.LostArkCharacterDto;
import kr.hwkang.loawork.model.Character;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 캐릭터 관리 서비스
 * 로스트아크 API와 Google Sheets를 연동하여 캐릭터 정보 관리
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CharacterService {

    private static final String SHEET_NAME = "시트3";
    private static final String HEADER_RANGE = "A1:H1";
    private static final String DATA_START_RANGE = "A2";

    private final LostArkApiService lostArkApiService;
    private final GoogleSheetsService googleSheetsService;

    /**
     * 로스트아크 API에서 캐릭터 목록 조회
     *
     * @param characterName 조회할 캐릭터명
     * @param owner 소유자 (나/짝꿍)
     * @return 캐릭터 목록
     */
    public List<Character> fetchCharactersFromApi(String characterName, String owner) {
        log.info("Fetching characters from Lost Ark API: {} (owner: {})", characterName, owner);

        List<LostArkCharacterDto> apiCharacters = lostArkApiService.getCharactersBySiblings(characterName);

        return apiCharacters.stream()
                .map(dto -> Character.builder()
                        .owner(owner)
                        .characterName(dto.getCharacterName())
                        .serverName(dto.getServerName())
                        .characterClass(dto.getCharacterClassName())
                        .itemLevel(dto.getItemMaxLevel())
                        .isMain(false)
                        .displayOrder(null)
                        .lastUpdated(getCurrentTimestamp())
                        .build())
                .sorted(Comparator.comparing(c -> parseItemLevel(c.getItemLevel()), Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    /**
     * Google Sheets에서 캐릭터 목록 조회
     *
     * @param owner 소유자 (나/짝꿍), null이면 전체 조회
     * @return 캐릭터 목록
     */
    public List<Character> getCharactersFromSheet(String owner) throws IOException {
        log.info("Reading characters from Google Sheets (owner: {})", owner);

        // 헤더 체크 및 생성
        ensureSheetHeaderExists();

        // 데이터 읽기
        List<List<Object>> values = googleSheetsService.readFromSheet(SHEET_NAME, "A2:H");

        List<Character> characters = new ArrayList<>();
        for (List<Object> row : values) {
            if (row.size() < 5) continue; // 최소 필수 컬럼 체크

            Character character = Character.builder()
                    .owner(getStringValue(row, 0))
                    .characterName(getStringValue(row, 1))
                    .serverName(getStringValue(row, 2))
                    .characterClass(getStringValue(row, 3))
                    .itemLevel(getStringValue(row, 4))
                    .isMain(getBooleanValue(row, 5))
                    .displayOrder(getIntegerValue(row, 6))
                    .lastUpdated(getStringValue(row, 7))
                    .build();

            // owner 필터링
            if (owner == null || owner.equals(character.getOwner())) {
                characters.add(character);
            }
        }

        return characters;
    }

    /**
     * 대표 캐릭터 저장
     * 선택된 캐릭터의 isMain을 true로, displayOrder를 설정하여 저장
     *
     * @param owner 소유자
     * @param selectedCharacters 선택된 캐릭터 목록 (순서대로 1-6)
     */
    public void saveMainCharacters(String owner, List<Character> selectedCharacters) throws IOException {
        log.info("Saving main characters for owner: {}", owner);

        if (selectedCharacters.size() > 6) {
            throw new IllegalArgumentException("최대 6개의 대표 캐릭터만 선택할 수 있습니다.");
        }

        // 모든 캐릭터 조회
        List<Character> allCharacters = getCharactersFromSheet(owner);

        // 기존 대표 캐릭터 초기화
        allCharacters.forEach(c -> {
            c.setIsMain(false);
            c.setDisplayOrder(null);
        });

        // 선택된 캐릭터를 대표 캐릭터로 설정
        for (int i = 0; i < selectedCharacters.size(); i++) {
            Character selected = selectedCharacters.get(i);
            for (Character character : allCharacters) {
                if (character.getCharacterName().equals(selected.getCharacterName())) {
                    character.setIsMain(true);
                    character.setDisplayOrder(i + 1);
                    character.setLastUpdated(getCurrentTimestamp());
                    break;
                }
            }
        }

        // 시트에 저장
        saveCharactersToSheet(allCharacters);
    }

    /**
     * 캐릭터 목록을 Google Sheets에 저장
     *
     * @param characters 저장할 캐릭터 목록
     */
    public void saveCharactersToSheet(List<Character> characters) throws IOException {
        log.info("Saving {} characters to Google Sheets", characters.size());

        // 헤더 체크 및 생성
        ensureSheetHeaderExists();

        // 기존 데이터 삭제
        googleSheetsService.clearRange(SHEET_NAME, "A2:H");

        // 데이터 변환
        List<List<Object>> values = characters.stream()
                .map(this::characterToRow)
                .collect(Collectors.toList());

        // 시트에 쓰기
        if (!values.isEmpty()) {
            googleSheetsService.writeToSheet(SHEET_NAME, DATA_START_RANGE, values);
        }
    }

    /**
     * 캐릭터 목록 새로고침 (로스트아크 API 재조회 후 저장)
     *
     * @param characterName 조회할 캐릭터명
     * @param owner 소유자
     * @return 새로고침된 캐릭터 목록
     */
    public List<Character> refreshCharacters(String characterName, String owner) throws IOException {
        log.info("Refreshing characters for: {} (owner: {})", characterName, owner);

        // API에서 캐릭터 목록 조회
        List<Character> newCharacters = fetchCharactersFromApi(characterName, owner);

        // 기존 시트에서 해당 owner의 대표 캐릭터 정보 가져오기
        List<Character> existingCharacters = getCharactersFromSheet(owner);

        // 대표 캐릭터 정보 유지
        for (Character newChar : newCharacters) {
            existingCharacters.stream()
                    .filter(existing -> existing.getCharacterName().equals(newChar.getCharacterName()))
                    .findFirst()
                    .ifPresent(existing -> {
                        newChar.setIsMain(existing.getIsMain());
                        newChar.setDisplayOrder(existing.getDisplayOrder());
                    });
        }

        // 다른 owner의 캐릭터 정보 유지
        List<Character> otherOwnerCharacters = getCharactersFromSheet(null).stream()
                .filter(c -> !owner.equals(c.getOwner()))
                .collect(Collectors.toList());

        // 합쳐서 저장
        List<Character> allCharacters = new ArrayList<>();
        allCharacters.addAll(otherOwnerCharacters);
        allCharacters.addAll(newCharacters);

        saveCharactersToSheet(allCharacters);

        return newCharacters;
    }

    /**
     * 대표 캐릭터만 조회
     *
     * @param owner 소유자 (나/짝꿍)
     * @return 대표 캐릭터 목록 (정렬 순서대로)
     */
    public List<Character> getMainCharacters(String owner) throws IOException {
        return getCharactersFromSheet(owner).stream()
                .filter(c -> Boolean.TRUE.equals(c.getIsMain()))
                .sorted(Comparator.comparing(Character::getDisplayOrder, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /**
     * 시트 헤더가 존재하는지 확인하고 없으면 생성
     */
    private void ensureSheetHeaderExists() throws IOException {
        List<List<Object>> header = googleSheetsService.readFromSheet(SHEET_NAME, HEADER_RANGE);

        if (header.isEmpty() || header.get(0).isEmpty()) {
            List<Object> headerRow = List.of(
                    "소유자", "캐릭터명", "서버명", "직업", "아이템레벨",
                    "대표캐릭터", "정렬순서", "마지막업데이트"
            );
            googleSheetsService.writeToSheet(SHEET_NAME, "A1", List.of(headerRow));
            log.info("Created header for sheet: {}", SHEET_NAME);
        }
    }

    /**
     * Character 객체를 시트 행 데이터로 변환
     */
    private List<Object> characterToRow(Character character) {
        return List.of(
                character.getOwner() != null ? character.getOwner() : "",
                character.getCharacterName() != null ? character.getCharacterName() : "",
                character.getServerName() != null ? character.getServerName() : "",
                character.getCharacterClass() != null ? character.getCharacterClass() : "",
                character.getItemLevel() != null ? character.getItemLevel() : "",
                character.getIsMain() != null ? character.getIsMain().toString() : "FALSE",
                character.getDisplayOrder() != null ? character.getDisplayOrder().toString() : "",
                character.getLastUpdated() != null ? character.getLastUpdated() : ""
        );
    }

    /**
     * 현재 타임스탬프 반환
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * 아이템 레벨 파싱 (정렬용)
     */
    private Double parseItemLevel(String itemLevel) {
        try {
            return Double.parseDouble(itemLevel.replace(",", ""));
        } catch (Exception e) {
            return 0.0;
        }
    }

    /**
     * 행에서 문자열 값 가져오기
     */
    private String getStringValue(List<Object> row, int index) {
        return row.size() > index ? row.get(index).toString() : "";
    }

    /**
     * 행에서 Boolean 값 가져오기
     */
    private Boolean getBooleanValue(List<Object> row, int index) {
        if (row.size() <= index) return false;
        String value = row.get(index).toString().toLowerCase();
        return "true".equals(value) || "TRUE".equals(value);
    }

    /**
     * 행에서 Integer 값 가져오기
     */
    private Integer getIntegerValue(List<Object> row, int index) {
        if (row.size() <= index || row.get(index).toString().isEmpty()) return null;
        try {
            return Integer.parseInt(row.get(index).toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
