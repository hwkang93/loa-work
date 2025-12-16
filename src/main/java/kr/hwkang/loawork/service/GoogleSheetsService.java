package kr.hwkang.loawork.service;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.*;
import kr.hwkang.loawork.config.GoogleApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Google Sheets API 서비스
 * Google Sheets를 데이터베이스로 사용하여 캐릭터, 레이드, 일정 정보를 저장 및 조회
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleSheetsService {

    private final Sheets sheetsService;
    private final GoogleApiProperties googleApiProperties;

    /**
     * 시트에서 데이터 읽기
     *
     * @param sheetName 시트명
     * @param range 범위 (예: "A1:E10")
     * @return 데이터 리스트
     */
    public List<List<Object>> readFromSheet(String sheetName, String range) throws IOException {
        log.info("Reading data from sheet: {} range: {}", sheetName, range);

        String fullRange = sheetName + "!" + range;
        ValueRange response = sheetsService.spreadsheets().values()
                .get(googleApiProperties.getSheets().getSpreadsheetId(), fullRange)
                .execute();

        List<List<Object>> values = response.getValues();
        if (values == null || values.isEmpty()) {
            log.warn("No data found in range: {}", fullRange);
            return new ArrayList<>();
        }

        log.info("Successfully read {} rows from sheet", values.size());
        return values;
    }

    /**
     * 시트에 데이터 쓰기
     *
     * @param sheetName 시트명
     * @param range 범위 (예: "A1")
     * @param values 쓸 데이터
     * @return 업데이트된 행 수
     */
    public int writeToSheet(String sheetName, String range, List<List<Object>> values) throws IOException {
        log.info("Writing data to sheet: {} range: {}", sheetName, range);

        String fullRange = sheetName + "!" + range;
        ValueRange body = new ValueRange().setValues(values);

        UpdateValuesResponse result = sheetsService.spreadsheets().values()
                .update(googleApiProperties.getSheets().getSpreadsheetId(), fullRange, body)
                .setValueInputOption("RAW")
                .execute();

        int updatedRows = result.getUpdatedRows();
        log.info("Successfully updated {} rows", updatedRows);
        return updatedRows;
    }

    /**
     * 시트에 데이터 추가 (기존 데이터 뒤에 append)
     *
     * @param sheetName 시트명
     * @param range 범위 (예: "A1")
     * @param values 추가할 데이터
     * @return 업데이트된 행 수
     */
    public int appendToSheet(String sheetName, String range, List<List<Object>> values) throws IOException {
        log.info("Appending data to sheet: {} range: {}", sheetName, range);

        String fullRange = sheetName + "!" + range;
        ValueRange body = new ValueRange().setValues(values);

        AppendValuesResponse result = sheetsService.spreadsheets().values()
                .append(googleApiProperties.getSheets().getSpreadsheetId(), fullRange, body)
                .setValueInputOption("RAW")
                .setInsertDataOption("INSERT_ROWS")
                .execute();

        int updatedRows = result.getUpdates().getUpdatedRows();
        log.info("Successfully appended {} rows", updatedRows);
        return updatedRows;
    }

    /**
     * 시트의 특정 범위 데이터 삭제 (빈 값으로 덮어쓰기)
     *
     * @param sheetName 시트명
     * @param range 범위 (예: "A2:E10")
     * @return 삭제된 행 수
     */
    public int clearRange(String sheetName, String range) throws IOException {
        log.info("Clearing range in sheet: {} range: {}", sheetName, range);

        String fullRange = sheetName + "!" + range;
        ClearValuesRequest requestBody = new ClearValuesRequest();

        ClearValuesResponse result = sheetsService.spreadsheets().values()
                .clear(googleApiProperties.getSheets().getSpreadsheetId(), fullRange, requestBody)
                .execute();

        log.info("Successfully cleared range: {}", fullRange);
        return 1; // Clear는 성공 여부만 반환
    }

    /**
     * 새로운 시트 생성
     *
     * @param sheetName 생성할 시트명
     * @return 생성된 시트 ID
     */
    public Integer createSheet(String sheetName) throws IOException {
        log.info("Creating new sheet: {}", sheetName);

        AddSheetRequest addSheetRequest = new AddSheetRequest()
                .setProperties(new SheetProperties().setTitle(sheetName));

        BatchUpdateSpreadsheetRequest batchRequest = new BatchUpdateSpreadsheetRequest()
                .setRequests(Arrays.asList(new Request().setAddSheet(addSheetRequest)));

        BatchUpdateSpreadsheetResponse response = sheetsService.spreadsheets()
                .batchUpdate(googleApiProperties.getSheets().getSpreadsheetId(), batchRequest)
                .execute();

        Integer sheetId = response.getReplies().get(0).getAddSheet().getProperties().getSheetId();
        log.info("Successfully created sheet with ID: {}", sheetId);
        return sheetId;
    }

    /**
     * 스프레드시트의 모든 시트 목록 조회
     *
     * @return 시트명 리스트
     */
    public List<String> getAllSheetNames() throws IOException {
        log.info("Fetching all sheet names");

        Spreadsheet spreadsheet = sheetsService.spreadsheets()
                .get(googleApiProperties.getSheets().getSpreadsheetId())
                .execute();

        List<String> sheetNames = new ArrayList<>();
        for (Sheet sheet : spreadsheet.getSheets()) {
            sheetNames.add(sheet.getProperties().getTitle());
        }

        log.info("Found {} sheets", sheetNames.size());
        return sheetNames;
    }
}
