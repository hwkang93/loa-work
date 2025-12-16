# API 설정 가이드

이 문서는 로스트아크 레이드 매니저를 실행하기 위해 필요한 API 키와 인증 정보를 설정하는 방법을 설명합니다.

## 1. 로스트아크 Open API 키 발급

1. [로스트아크 개발자 포털](https://developer-lostark.game.onstove.com/)에 접속
2. 로그인 후 API 키 발급
3. 발급받은 API 키를 복사

## 2. Google Cloud 설정

### 2.1 Google Cloud 프로젝트 생성
1. [Google Cloud Console](https://console.cloud.google.com/) 접속
2. 새 프로젝트 생성

### 2.2 API 활성화
1. "API 및 서비스" > "라이브러리" 메뉴 선택
2. 다음 API를 검색하고 활성화:
   - Google Sheets API
   - Google Calendar API

### 2.3 서비스 계정 생성 및 키 다운로드
1. "API 및 서비스" > "사용자 인증 정보" 메뉴 선택
2. "사용자 인증 정보 만들기" > "서비스 계정" 선택
3. 서비스 계정 이름 입력 후 생성
4. 생성된 서비스 계정 클릭 > "키" 탭 > "키 추가" > "JSON" 선택
5. 다운로드된 JSON 파일을 프로젝트 루트 디렉토리에 저장 (예: `google-credentials.json`)

### 2.4 Google Sheets 설정
1. [Google Sheets](https://sheets.google.com/)에서 새 스프레드시트 생성
2. 스프레드시트 URL에서 ID 추출:
   ```
   https://docs.google.com/spreadsheets/d/{SPREADSHEET_ID}/edit
   ```
3. 스프레드시트 공유 > 서비스 계정 이메일 주소 추가 (편집자 권한)

### 2.5 Google Calendar 설정
1. [Google Calendar](https://calendar.google.com/) 접속
2. 사용할 캘린더 선택 또는 새로 생성
3. 캘린더 설정 > "캘린더 통합" > 캘린더 ID 복사
4. 캘린더 공유 > 서비스 계정 이메일 주소 추가 (변경 권한)

## 3. application-secrets.yml 파일 설정

`src/main/resources/application-secrets.yml` 파일을 열고 다음 정보를 입력:

```yaml
lostark:
  api:
    key: 여기에_로스트아크_API_키_입력

google:
  sheets:
    credentials-path: /절대경로/google-credentials.json
    spreadsheet-id: 여기에_스프레드시트_ID_입력

  calendar:
    calendar-id: 여기에_캘린더_ID_입력
```

## 4. 확인 사항

- [ ] 로스트아크 API 키 발급 완료
- [ ] Google Cloud 프로젝트 생성 완료
- [ ] Google Sheets API 활성화 완료
- [ ] Google Calendar API 활성화 완료
- [ ] 서비스 계정 JSON 키 다운로드 완료
- [ ] Google Sheets 생성 및 공유 완료
- [ ] Google Calendar 공유 완료
- [ ] application-secrets.yml 파일 설정 완료

## 주의 사항

⚠️ **보안 주의**:
- `application-secrets.yml` 파일과 `google-credentials.json` 파일은 절대 Git에 커밋하지 마세요!
- 이 파일들은 `.gitignore`에 자동으로 추가되어 있습니다.
