# 로스트아크 레이드 관리 시스템 설계서

## 1. 프로젝트 개요

### 1.1 기술 스택
- **Backend**: Spring Boot 3.4.1, Java 17
- **Frontend**: Thymeleaf + Bootstrap 5
- **Database**: Google Sheets API
- **External APIs**:
  - 로스트아크 Open API
  - Google Sheets API
  - Google Calendar API

**기술 스택 변경 이력**
- 초기: Spring Boot 4, Java 25 (빌드 호환성 문제로 변경)
- 최종: Spring Boot 3.4.1, Java 17 (안정성 고려)

### 1.2 프로젝트 구조
```
lostark-raid-manager/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/lostark/raid/
│   │   │       ├── config/              # 설정 클래스
│   │   │       │   ├── GoogleApiConfig.java
│   │   │       │   ├── LostArkApiConfig.java
│   │   │       │   └── WebConfig.java
│   │   │       ├── controller/          # 컨트롤러
│   │   │       │   ├── CharacterController.java
│   │   │       │   ├── RaidController.java
│   │   │       │   ├── ScheduleController.java
│   │   │       │   └── StatisticsController.java
│   │   │       ├── service/             # 비즈니스 로직
│   │   │       │   ├── CharacterService.java
│   │   │       │   ├── RaidService.java
│   │   │       │   ├── ScheduleService.java
│   │   │       │   ├── GoogleSheetsService.java
│   │   │       │   ├── GoogleCalendarService.java
│   │   │       │   └── LostArkApiService.java
│   │   │       ├── model/               # 도메인 모델
│   │   │       │   ├── Character.java
│   │   │       │   ├── Raid.java
│   │   │       │   ├── RaidSchedule.java
│   │   │       │   └── GoldRecord.java
│   │   │       └── util/                # 유틸리티
│   │   │           └── DateUtil.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   └── js/
│   │       │       └── main.js
│   │       └── templates/
│   │           ├── layout/
│   │           │   ├── header.html
│   │           │   └── menu.html
│   │           ├── character/
│   │           │   └── list.html
│   │           ├── raid/
│   │           │   ├── list.html
│   │           │   └── calculator.html
│   │           ├── schedule/
│   │           │   └── calendar.html
│   │           └── statistics/
│   │               └── dashboard.html
│   └── test/
└── build.gradle
```

## 2. 데이터 모델

### 2.1 Google Sheets 구조

#### Sheet 1: 캐릭터 설정 (CharacterSettings)
| 컬럼명 | 설명 | 예시 |
|-------|------|------|
| owner | 소유자 (나/짝꿍) | "나" |
| characterName | 캐릭터명 | "홍길동" |
| class | 직업 | "버서커" |
| level | 레벨 | "1620.00" |
| isMain | 대표 캐릭터 여부 | "TRUE" |
| displayOrder | 정렬 순서 (1-6) | "1" |
| lastUpdated | 마지막 업데이트 | "2025-12-16" |

#### Sheet 2: 레이드 정보 (RaidInfo)
| 컬럼명 | 설명 | 예시 |
|-------|------|------|
| raidName | 레이드명 | "에기르" |
| difficulty | 난이도 | "노말" |
| minLevel | 최소 입장 레벨 | "1610.00" |
| maxLevel | 최대 입장 레벨 | "1620.00" |
| goldReward | 골드 보상 | "4500" |
| materialReward | 재화 보상 | "운명의 파편" |
| gateCount | 관문 수 | "3" |
| isActive | 활성화 여부 | "TRUE" |

#### Sheet 3: 레이드 스케줄 (RaidSchedule)
| 컬럼명 | 설명 | 예시 |
|-------|------|------|
| scheduleId | 스케줄 ID | "2025W51_001" |
| weekStartDate | 주 시작일 (수요일) | "2025-12-17" |
| owner | 소유자 | "나" |
| characterName | 캐릭터명 | "홍길동" |
| slot | 슬롯 (1-3) | "1" |
| raidName | 레이드명 | "에기르" |
| difficulty | 난이도 | "노말" |
| scheduledDate | 예정일 | "2025-12-18" |
| isCompleted | 완료 여부 | "FALSE" |
| calendarEventId | 구글 캘린더 이벤트 ID | "abc123" |

#### Sheet 4: 골드 기록 (GoldRecords)
| 컬럼명 | 설명 | 예시 |
|-------|------|------|
| recordDate | 기록 날짜 | "2025-12-18" |
| weekStartDate | 주 시작일 | "2025-12-17" |
| owner | 소유자 | "나" |
| characterName | 캐릭터명 | "홍길동" |
| raidName | 레이드명 | "에기르" |
| difficulty | 난이도 | "노말" |
| goldEarned | 획득 골드 | "4500" |
| notes | 비고 (확장용) | "보석 1개 획득" |

## 3. 주요 기능 설계

### 3.1 캐릭터 관리 (기능 1)

#### 화면 구성
- **내 캐릭터 목록** (왼쪽)
  - 전체 캐릭터 표시 (레벨순 정렬)
  - 대표 캐릭터 6개 선택 체크박스
  - 드래그 앤 드롭으로 순서 변경

- **짝꿍 캐릭터 목록** (오른쪽)
  - 동일한 UI 구조

#### API 엔드포인트
```
GET  /api/characters/my           # 내 전체 캐릭터 조회
GET  /api/characters/partner      # 짝꿍 전체 캐릭터 조회
POST /api/characters/main         # 대표 캐릭터 저장
PUT  /api/characters/reorder      # 순서 변경
POST /api/characters/refresh      # 로스트아크 API에서 최신 정보 갱신
```

#### 처리 흐름
1. 사용자가 API 키와 대표 캐릭터명 입력
2. 로스트아크 API로 해당 캐릭터의 "형제" 조회
3. 전체 캐릭터 정보를 Google Sheets에 저장
4. 사용자가 대표 캐릭터 6개 선택 및 순서 지정
5. 선택 정보를 Google Sheets에 업데이트

### 3.2 레이드 정보 관리 (기능 2)

#### 화면 구성
- 레이드 목록 테이블
  - 레이드명, 난이도, 최소레벨, 골드보상 표시
  - 새로고침 버튼

#### API 엔드포인트
```
GET  /api/raids                   # 레이드 목록 조회
POST /api/raids/refresh           # Google Sheets에서 재조회
```

### 3.3 레이드 계산기 (기능 3)

#### 화면 구성
- 대표 캐릭터 6개 카드형 레이아웃
- 각 캐릭터당:
  - 캐릭터 정보 (이름, 레벨, 직업)
  - 추천 레이드 3개 슬롯
  - 각 슬롯별 레이드 선택 드롭다운
  - 예상 획득 골드 합계 표시

#### API 엔드포인트
```
GET  /api/calculator/recommend/:characterName  # 최적 레이드 추천
POST /api/calculator/calculate                  # 선택한 레이드 기반 재화 계산
```

#### 추천 로직
```java
// 캐릭터 레벨에 맞는 레이드 필터링
// 1. minLevel <= 캐릭터레벨 <= maxLevel + 10 범위의 레이드
// 2. 골드 보상 기준 내림차순 정렬
// 3. 상위 3개 선택
```

### 3.4 일정 관리 (기능 4)

#### 화면 구성
- 주간 캘린더 뷰 (월~일)
- 매주 수요일 기준 초기화 안내
- 각 날짜별 레이드 일정 표시
  - 캐릭터명 + 레이드명
  - 완료 체크박스
- 일정 추가 모달
  - 날짜 선택
  - 캐릭터 선택
  - 레이드 슬롯 1-3 선택

#### API 엔드포인트
```
GET  /api/schedule/week/:date          # 해당 주 일정 조회
POST /api/schedule                      # 일정 등록 (구글 캘린더 연동)
PUT  /api/schedule/:id/complete        # 레이드 완료 처리
DELETE /api/schedule/:id               # 일정 삭제
```

#### 구글 캘린더 연동
- 일정 등록 시 Google Calendar API로 이벤트 생성
- 이벤트 제목: "[로스트아크] {캐릭터명} - {레이드명}"
- 이벤트 설명: 예상 골드, 난이도 등 상세 정보
- calendarEventId를 Sheet에 저장하여 동기화

### 3.5 통계 대시보드 (기능 5)

#### 화면 구성

**주간 통계**
- 6개 대표 캐릭터별 카드
- 각 카드에:
  - 레이드 3개 진행 상황 (완료/미완료)
  - 획득 골드 합계
- 주간 총 골드 합계

**월간 통계**
- 주차별 골드 획득 라인 차트
- 레이드별 골드 획득 파이 차트
- 캐릭터별 골드 기여도 바 차트
- 월간 총 골드 합계

#### API 엔드포인트
```
GET /api/statistics/week/:date     # 주간 통계
GET /api/statistics/month/:yearMonth  # 월간 통계
```

## 4. 외부 API 연동

### 4.1 로스트아크 API
```java
// 필요한 엔드포인트
GET /armories/characters/{characterName}  # 캐릭터 정보
GET /characters/{characterName}/siblings  # 형제 캐릭터 목록
```

### 4.2 Google Sheets API
```java
// 기본 작업
- 시트 읽기: spreadsheets.values.get
- 시트 쓰기: spreadsheets.values.update
- 시트 추가: spreadsheets.values.append
```

### 4.3 Google Calendar API
```java
// 기본 작업
- 이벤트 생성: events.insert
- 이벤트 조회: events.list
- 이벤트 수정: events.update
- 이벤트 삭제: events.delete
```

## 5. UI/UX 설계

### 5.1 레이아웃
```
+----------------------------------------------------------+
|                        Header                             |
|  Logo | 로스트아크 레이드 매니저 | [새로고침] [설정]       |
+----------+-----------------------------------------------+
|          |                                                |
|  Menu    |              Main Content                     |
|  (TOC)   |                                                |
|          |                                                |
|  - 캐릭터 |                                                |
|  - 레이드 |                                                |
|  - 계산기 |                                                |
|  - 일정   |                                                |
|  - 통계   |                                                |
|          |                                                |
+----------+------------------------------------------------+
```

### 5.2 색상 테마
- Primary: 로스트아크 골드 (#FFD700)
- Secondary: 다크 블루 (#1a237e)
- Background: 화이트/라이트 그레이
- Accent: 레드 (#f44336) - 미완료
- Success: 그린 (#4caf50) - 완료

## 6. 환경 설정

### 6.1 application.yml
```yaml
spring:
  application:
    name: lostark-raid-manager

lostark:
  api:
    key: ${LOSTARK_API_KEY}
    base-url: https://developer-lostark.game.onstove.com

google:
  sheets:
    spreadsheet-id: ${GOOGLE_SHEET_ID}
    credentials-file: ${GOOGLE_CREDENTIALS_FILE}
  calendar:
    calendar-id: ${GOOGLE_CALENDAR_ID}
```

### 6.2 필요한 환경 변수
- `LOSTARK_API_KEY`: 로스트아크 API 키
- `GOOGLE_SHEET_ID`: 구글 시트 ID
- `GOOGLE_CREDENTIALS_FILE`: 구글 서비스 계정 JSON 파일 경로
- `GOOGLE_CALENDAR_ID`: 구글 캘린더 ID

## 7. 개발 순서

1. **Phase 1: 프로젝트 초기 설정**
   - Spring Boot 프로젝트 생성
   - 의존성 추가 (Google API, HTTP Client 등)
   - 기본 레이아웃 구성

2. **Phase 2: 외부 API 연동**
   - 로스트아크 API 서비스 구현
   - Google Sheets API 서비스 구현
   - Google Calendar API 서비스 구현

3. **Phase 3: 기능 1 - 캐릭터 관리**
   - 캐릭터 조회 및 저장
   - 대표 캐릭터 선택
   - 순서 변경

4. **Phase 4: 기능 2, 3 - 레이드 관리 및 계산기**
   - 레이드 정보 조회
   - 최적 레이드 추천 로직
   - 재화 계산

5. **Phase 5: 기능 4 - 일정 관리**
   - 캘린더 UI
   - 일정 CRUD
   - 구글 캘린더 연동

6. **Phase 6: 기능 5 - 통계**
   - 데이터 집계
   - 차트 라이브러리 연동 (Chart.js)
   - 대시보드 구성

7. **Phase 7: 테스트 및 최적화**

## 8. 주요 규칙 및 제약사항

1. **레이드 입장 규칙**
   - 대표 캐릭터당 주간 최대 3개 레이드 입장 가능
   - 같은 레이드는 하나의 난이도로만 입장 가능 (예: 에기르 노말을 갔으면 에기르 하드 입장 불가)

2. **짝꿍 캐릭터 관리**
   - 짝꿍은 별도 API 키 없이 캐릭터명만 입력
   - 입력된 캐릭터명으로 로스트아크 API 조회

3. **레이드 클리어 기록**
   - 관문별 클리어는 기록하지 않음
   - 전체 레이드 완료 여부만 체크

4. **재화 추적**
   - 골드만 주요 추적 대상
   - 확장성을 위해 비고(notes) 컬럼 추가 (향후 보석, 재료 등 기록 가능)

5. **주간 초기화**
   - 매주 수요일 06:00 기준으로 레이드 입장 횟수 초기화

## 9. 작업 진행 기록

### 2025-12-16 (월)

#### 설계 단계 (완료)
- ✅ 기술 스택 결정: Spring Boot 3.4.1, Java 17, Thymeleaf, Google Sheets, Google Calendar
- ✅ 프론트엔드: Thymeleaf + Bootstrap 5
- ✅ 데이터베이스: 구글 시트만 사용
- ✅ 캐릭터 조회 방식: API 키로 자동 조회
- ✅ 레이드 정보: 구글 시트에 난이도별로 관리
- ✅ 요구사항 확인 완료

#### Phase 1: UI 구현 (완료)
- ✅ 프로젝트 구조 생성 및 디렉토리 구성
- ✅ 기본 레이아웃 구성
  - header.html: 네비게이션 바, 새로고침 버튼
  - menu.html: 왼쪽 사이드바 TOC 메뉴 (홈, 캐릭터, 레이드, 계산기, 일정, 통계)
  - layout.html: 공통 레이아웃 템플릿
- ✅ CSS 스타일링 (style.css)
  - 로스트아크 골드 테마 (#FFD700)
  - 카드 컴포넌트, 캘린더, 통계 스타일
  - 반응형 디자인
- ✅ JavaScript 유틸리티 (main.js)
  - 툴팁, 로딩 스피너, 포맷팅 함수
- ✅ 5개 페이지 UI 구현
  1. **캐릭터 관리** (character/list.html)
     - 내 캐릭터/짝꿍 캐릭터 목록 (2단 레이아웃)
     - API 키 입력 섹션
     - 대표 캐릭터 선택 (최대 6개)
     - 드래그 앤 드롭 순서 변경 UI
  2. **레이드 목록** (raid/list.html)
     - 레이드 정보 테이블 (샘플 데이터 포함)
     - 필터링 기능 (레이드명, 난이도, 활성화 상태)
     - 통계 요약 카드
  3. **레이드 계산기** (raid/calculator.html)
     - 대표 캐릭터별 카드 (최대 6개)
     - 캐릭터당 3개 레이드 슬롯
     - 예상 골드 합계 표시
     - 주간 총 골드 집계
  4. **일정 관리** (schedule/calendar.html)
     - 주간 캘린더 뷰 (수~화)
     - 레이드 일정 카드
     - 완료 체크박스
     - 일정 추가 모달
     - 주간 진행 상황 프로그레스바
  5. **통계** (statistics/dashboard.html)
     - 주간/월간 통계 카드
     - 캐릭터별 진행 상황 테이블
     - Chart.js 플레이스홀더 (주차별 골드, 레이드별 기여도)
     - 월간 상세 기록 테이블

#### Phase 1: 컨트롤러 구현 (완료)
- ✅ HomeController.java
- ✅ CharacterController.java
- ✅ RaidController.java
- ✅ CalculatorController.java
- ✅ ScheduleController.java
- ✅ StatisticsController.java

#### 빌드 및 실행 (완료)
- ✅ Maven 빌드 성공 (Spring Boot 3.4.1, Java 17)
- ✅ 템플릿 프래그먼트 오류 해결
  - 문제: Thymeleaf fragment 참조 방식 오류
  - 해결: 컨트롤러를 각 페이지 직접 반환 방식으로 변경
  - 해결: 모든 템플릿을 독립적인 구조로 변경 (header, menu include)
- ✅ 애플리케이션 실행 성공 (포트 8081)
- ✅ 모든 페이지 정상 동작 확인 (HTTP 200 OK)

#### Phase 2: 외부 API 연동 (완료)
- ✅ API 키 관리 시스템 구축
  - ✅ application-secrets.yml 파일 생성 (API 키 및 인증 정보 관리)
  - ✅ API_SETUP.md 설정 가이드 작성
  - ✅ .gitignore 업데이트 (보안 파일 제외)
- ✅ 필요한 라이브러리 추가 (pom.xml)
  - ✅ Google Sheets API 클라이언트 (v4-rev20240826-2.0.0)
  - ✅ Google Calendar API 클라이언트 (v3-rev20240517-2.0.0)
  - ✅ Google API Client (2.7.0)
  - ✅ Google OAuth Client (1.36.0)
  - ✅ Spring WebFlux (HTTP Client for Lost Ark API)
- ✅ 로스트아크 API 서비스 구현
  - ✅ LostArkApiProperties: API 키 설정 클래스
  - ✅ LostArkCharacterDto: 캐릭터 정보 DTO
  - ✅ LostArkApiService: 캐릭터 목록 조회 서비스
    - getCharactersBySiblings(): 동기 방식 캐릭터 조회
    - getCharactersBySiblingsAsync(): 비동기 방식 캐릭터 조회
- ✅ Google Sheets API 서비스 구현
  - ✅ GoogleApiProperties: Google API 설정 클래스 (Sheets, Calendar)
  - ✅ GoogleSheetsConfig: Google Sheets API 클라이언트 Bean 설정
  - ✅ GoogleSheetsService: Sheets CRUD 서비스
    - readFromSheet(): 시트 데이터 읽기
    - writeToSheet(): 시트 데이터 쓰기
    - appendToSheet(): 시트 데이터 추가
    - clearRange(): 시트 범위 삭제
    - createSheet(): 새 시트 생성
    - getAllSheetNames(): 모든 시트명 조회
- [ ] Google Calendar API 서비스 구현 (Phase 5에서 진행)

#### Phase 3: 캐릭터 관리 기능 (완료)
- ✅ Character 모델 클래스 생성
  - owner, characterName, serverName, characterClass, itemLevel
  - isMain, displayOrder, lastUpdated
- ✅ CharacterService 구현
  - fetchCharactersFromApi(): 로스트아크 API에서 캐릭터 조회
  - getCharactersFromSheet(): Google Sheets에서 캐릭터 조회
  - saveMainCharacters(): 대표 캐릭터 저장
  - refreshCharacters(): 캐릭터 새로고침 (API 재조회)
  - getMainCharacters(): 대표 캐릭터만 조회
- ✅ CharacterController REST API 엔드포인트
  - GET /characters/api/{owner}: 캐릭터 목록 조회
  - POST /characters/api/refresh: 캐릭터 새로고침
  - POST /characters/api/main: 대표 캐릭터 저장
  - GET /characters/api/main/{owner}: 대표 캐릭터 조회
- ✅ character/list.html JavaScript 로직
  - 페이지 로드 시 캐릭터 자동 조회
  - API 새로고침 버튼 (로스트아크 API 재조회)
  - 캐릭터 선택 (최대 6개)
  - 대표 캐릭터 미리보기
  - 대표 캐릭터 저장
- ✅ Google Sheets 시트3 (캐릭터정보) 자동 생성 및 관리

#### 다음 작업
- [ ] Phase 4: 레이드 관리 및 계산기
- [ ] Phase 5: 일정 관리
- [ ] Phase 6: 통계
- [ ] Phase 7: 테스트 및 최적화

#### 이슈 및 해결
1. **Java 버전 호환성**
   - 문제: Spring Boot 4 + Java 25 빌드 실패
   - 해결: Spring Boot 3.4.1 + Java 17로 변경

2. **포트 충돌**
   - 문제: 8080 포트 중복 사용
   - 해결: application.properties에서 8081로 변경

3. **Thymeleaf 템플릿 오류**
   - 문제: fragment 참조 방식 오류로 페이지 렌더링 실패
   - 해결: 컨트롤러에서 fragment 참조 제거, 각 페이지를 독립 템플릿으로 변경
   - 결과: 모든 페이지 정상 렌더링 (200 OK)

---

## 10. 요구사항 정리 (사용자 답변 기반)

### 10.1 Google Sheets 구조
- **시트1 (레이드정보)**: 기존 데이터 유지, 애플리케이션에서는 읽기만 수행
- **시트2 (스케줄/클리어)**: 레이드 스케줄 및 클리어 정보 저장
- **시트3 (캐릭터정보)**: 로스트아크 API에서 조회한 캐릭터 정보 저장

### 10.2 레이드 정보 관리
- 레이드 목록은 Google Sheets에서 수동 관리
- 애플리케이션에서는 조회만 제공
- "구글 시트에서 새로고침" 버튼은 시트를 다시 읽는 기능

### 10.3 캐릭터 데이터 관리
- 로스트아크 API에서 캐릭터 조회
- 시트3에 캐릭터 정보 저장
- 브라우저 열 때마다 자동 API 호출
- 수동 새로고침 버튼 제공
- 대표 캐릭터 6개 선택 후 저장
- owner 컬럼으로 "나"/"짝꿍" 구분

### 10.4 레이드 스케줄 관리
- 레이드 계산기에서 선택한 내용 자동 저장
- 저번 주 선택을 이번 주 기본값으로 설정
- 최초 사용 시 UI에서 "미선택" 상태 표시
- 과거 스케줄 데이터 전부 보관

### 10.5 주간 초기화 로직
- 페이지 접속 시 현재 시간 기준으로 초기화 필요 여부 확인
- 초기화 필요 시 자동 실행
- 과거 이력(스케줄, 클리어, 골드) 전부 보관

---

## 11. 다음 세션을 위한 안내

이 파일은 로스트아크 레이드 관리 시스템의 **설계 및 작업 진행 상황**을 기록합니다.

### 새 세션 시작 시 확인 사항
1. 이 파일(`lostark-raid-manager-design.md`)을 먼저 읽어주세요
2. "9. 작업 진행 기록" 섹션에서 현재 진행 상황 확인
3. "다음 작업" 체크리스트에서 이어서 작업할 항목 확인

### 작업 시 규칙
- 작업 완료 시 "9. 작업 진행 기록"에 날짜별로 기록 추가
- 체크리스트 업데이트: ✅ 완료, [ ] 미완료
- 중요한 의사결정이나 변경사항은 기록에 남기기
- 궁금한 사항이 있으면 "확인 필요 사항" 섹션에 추가
