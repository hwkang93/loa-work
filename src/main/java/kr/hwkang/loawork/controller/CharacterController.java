package kr.hwkang.loawork.controller;

import kr.hwkang.loawork.model.Character;
import kr.hwkang.loawork.service.CharacterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequestMapping("/characters")
@RequiredArgsConstructor
public class CharacterController {

    private final CharacterService characterService;

    /**
     * 캐릭터 관리 페이지
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("activeMenu", "character");
        model.addAttribute("title", "캐릭터 관리 - 로스트아크 레이드 매니저");
        return "character/list";
    }

    /**
     * 캐릭터 목록 조회 API
     *
     * @param owner 소유자 (나/짝꿍)
     * @return 캐릭터 목록
     */
    @GetMapping("/api/{owner}")
    @ResponseBody
    public ResponseEntity<?> getCharacters(@PathVariable String owner) {
        try {
            List<Character> characters = characterService.getCharactersFromSheet(owner);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", characters
            ));
        } catch (Exception e) {
            log.error("Error fetching characters for owner: {}", owner, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "캐릭터 목록 조회 중 오류가 발생했습니다: " + e.getMessage()
            ));
        }
    }

    /**
     * 캐릭터 새로고침 API (로스트아크 API 재조회)
     *
     * @param request characterName, owner 포함
     * @return 새로고침된 캐릭터 목록
     */
    @PostMapping("/api/refresh")
    @ResponseBody
    public ResponseEntity<?> refreshCharacters(@RequestBody Map<String, String> request) {
        try {
            String characterName = request.get("characterName");
            String owner = request.get("owner");

            if (characterName == null || characterName.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "캐릭터명을 입력해주세요"
                ));
            }

            List<Character> characters = characterService.refreshCharacters(characterName, owner);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", characters,
                    "message", characters.size() + "개의 캐릭터를 조회했습니다"
            ));
        } catch (Exception e) {
            log.error("Error refreshing characters", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "캐릭터 조회 중 오류가 발생했습니다: " + e.getMessage()
            ));
        }
    }

    /**
     * 대표 캐릭터 저장 API
     *
     * @param request owner, characters 포함
     * @return 저장 결과
     */
    @PostMapping("/api/main")
    @ResponseBody
    public ResponseEntity<?> saveMainCharacters(@RequestBody Map<String, Object> request) {
        try {
            String owner = (String) request.get("owner");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> charactersData = (List<Map<String, Object>>) request.get("characters");

            if (charactersData.size() > 6) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "최대 6개의 대표 캐릭터만 선택할 수 있습니다"
                ));
            }

            // Map을 Character 객체로 변환
            List<Character> characters = charactersData.stream()
                    .map(data -> Character.builder()
                            .owner(owner)
                            .characterName((String) data.get("characterName"))
                            .serverName((String) data.get("serverName"))
                            .characterClass((String) data.get("characterClass"))
                            .itemLevel((String) data.get("itemLevel"))
                            .build())
                    .toList();

            characterService.saveMainCharacters(owner, characters);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "대표 캐릭터가 저장되었습니다"
            ));
        } catch (Exception e) {
            log.error("Error saving main characters", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "대표 캐릭터 저장 중 오류가 발생했습니다: " + e.getMessage()
            ));
        }
    }

    /**
     * 대표 캐릭터 조회 API
     *
     * @param owner 소유자 (나/짝꿍)
     * @return 대표 캐릭터 목록
     */
    @GetMapping("/api/main/{owner}")
    @ResponseBody
    public ResponseEntity<?> getMainCharacters(@PathVariable String owner) {
        try {
            List<Character> characters = characterService.getMainCharacters(owner);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", characters
            ));
        } catch (Exception e) {
            log.error("Error fetching main characters for owner: {}", owner, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "message", "대표 캐릭터 조회 중 오류가 발생했습니다: " + e.getMessage()
            ));
        }
    }
}
