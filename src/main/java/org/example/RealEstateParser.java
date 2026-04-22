package org.example;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Hyperlink;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class RealEstateParser {

    public static void main(String[] args) {
        String inputFile = ".//input//HUG리스트_20250828.txt";   // 입력 텍스트 파일
        String outputFile = ".//output//HUG리스트_yyyyMMdd_HHmm.xlsx"; // 출력 엑셀 파일

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
        String formatted = now.format(formatter);

        outputFile = outputFile.replaceAll("yyyyMMdd_HHmm", formatted);
        List<Record> records = new ArrayList<>();
        String currentAddress = null;
        Record lastRecord = null;

        try {
            List<String> lines = Files.readAllLines(Paths.get(inputFile));

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // 주소 판단 (간단히 '호', '구', '동' 포함 여부로 체크)
                if (line.contains("호") || line.contains("구") || line.contains("동")) {
                    currentAddress = line.replace("매물주소", "").trim();
                }
                // 금액 라인
                else if (line.contains("억") || line.contains("월") || line.contains("전") ||
                         line.contains("세") || line.contains("천") || line.contains("만")) {
                    String price = line.replace("금액", "").trim();
                    lastRecord = new Record(currentAddress, price, "");
                    records.add(lastRecord);
                }
                // 나머지는 비고로
                else {
                    if (lastRecord != null) {
                        lastRecord.notes += " " + line;
                    }
                }
            }

            // 엑셀 생성
            Workbook workbook = new XSSFWorkbook();
            CreationHelper createHelper = workbook.getCreationHelper();
            Sheet sheet = workbook.createSheet("RealEstate");

            // 헤더 작성
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("주소");
            headerRow.createCell(1).setCellValue("금액");
            headerRow.createCell(2).setCellValue("비고");

            // 하이퍼링크 스타일
            CellStyle hlinkStyle = workbook.createCellStyle();
            Font hlinkFont = workbook.createFont();
            hlinkFont.setUnderline(Font.U_SINGLE);
            hlinkFont.setColor(IndexedColors.BLUE.getIndex());
            hlinkStyle.setFont(hlinkFont);

            // 데이터 작성
            int rowNum = 1;
            for (Record record : records) {
                Row row = sheet.createRow(rowNum++);

                // 주소 셀 + 하이퍼링크
                Cell addressCell = row.createCell(0);
                addressCell.setCellValue(record.address != null ? record.address : "");
                if (record.address != null && !record.address.isEmpty()) {
                    Hyperlink link = createHelper.createHyperlink(HyperlinkType.URL);
                    String encodedAddress = URLEncoder.encode(record.address, StandardCharsets.UTF_8.toString());
                    link.setAddress("https://map.naver.com/p/search/" + encodedAddress);
                    addressCell.setHyperlink(link);
                    addressCell.setCellStyle(hlinkStyle);
                }

                // 금액, 비고
                row.createCell(1).setCellValue(record.price != null ? record.price : "");
                row.createCell(2).setCellValue(record.notes != null ? record.notes.trim() : "");
            }

            // 파일 저장
            try (FileOutputStream fileOut = new FileOutputStream(outputFile)) {
                workbook.write(fileOut);
            }
            workbook.close();

            System.out.println("엑셀 파일 생성 완료: " + outputFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class Record {

        String address;
        String price;
        String notes;

        Record(String address, String price, String notes) {
            this.address = address;
            this.price = price;
            this.notes = notes;
        }
    }
}
