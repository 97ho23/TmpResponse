package org.example;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

public class StringToJsonParser {

    public static void main(String[] args) {
        // 테스트용 입력 문자열 (파이프로 연결된 단일 문자열 케이스)
        // String inputData = "@s@|f|11|OFcDqjL8GMDGJHZdyjXaVQ==|유병훈|2025년03월13일|||||||||@g1@|r|11|8019615*****<br>개인연금홈런인생보험|2025년04월04일 ~ 2035년04월04일|0원<br>미지급<br>0원|0원|기본연금<br>증액연금<br>가산연금|430,440원<br>9,460원<br>0원|연간 12회<br>2025년04월04일|국민&nbsp;(유병훈)<br>4022********&nbsp;&nbsp;|원주SFP사업소<br>033-766-2111|||@g2@|r|11|8019615*****<br>개인연금홈런인생보험|원주SFP사업소<br>033-766-2111|변성택<br>010-2120-7734||||||||";
        String inputData = "1";

        try {
            String jsonResult = convertToJson(inputData);
            System.out.println(jsonResult);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 개행문자 또는 파이프(|) 로 구분된 String 을 Json 형태로 변환
     * 신규 UMS 솔루션 대응을 위한 메서드
     *
     * @param dataText
     * @return
     * @throws Exception
     */
    public static String convertToJson(String dataText) throws Exception {
        // 항목별 구분자는 개행문자 또는 파이프(|) 로 한다.
        // 줄바꿈을 파이프로 치환하여 단일 구분자로 통일
        String normalizedText = dataText.replace("\r\n", "|").replace("\n", "|");

        // 파이프 기준으로 분리 (limit -1 옵션으로 빈 문자열도 모두 유지)
        String[] fields = normalizedText.split("\\|", -1);

        Map<String, Object> rootNode = new LinkedHashMap<>();

        int i = 0;
        while (i < fields.length) {
            String field = fields[i].trim();

            if (field.equals("@s@")) {
                // [단건 처리] 단건은 @s@|f| 로 시작
                i++; // @s@ 태그 스킵
                if (i < fields.length && fields[i].equals("f")) {
                    i++; // f 태그 스킵
                }

                int n = 0;
                if (i < fields.length) {
                    // @s@|f|, @g..@|r| 뒤에 숫자는 가변값 개수
                    n = Integer.parseInt(fields[i].trim());
                    i++;
                }

                for (int v = 1; v <= n; v++) {
                    String fieldValue = (i < fields.length) ? fields[i++] : "";
                    // 빈 값(ex: |||)은 제외
                    if (!fieldValue.isEmpty()) {
                        rootNode.put("v" + v, fieldValue); // 단건은 v1, v2, v.. 키값 사용
                    }
                }
            } else if (field.startsWith("@g") && field.endsWith("@")) {
                // [그룹건 처리] 그룹건은 @g1@|r| 로시작 (그룹 여러개일시 g1, g2, g.. 로 할당)
                String gKey = field.substring(1, field.length() - 1); // "g1", "g2", ... 추출
                i++; // @g..@ 태그 스킵

                if (i < fields.length && fields[i].equals("r")) i++; // r 태그 스킵

                int n = 0;
                if (i < fields.length) {
                    // @s@|f|, @g..@|r| 뒤에 숫자는 가변값 개수
                    n = Integer.parseInt(fields[i].trim());
                    i++;
                }

                List<Map<String, String>> groupList = new ArrayList<>();

                // 다음 단건 or 그룹 태그(@s@ or @g..@)가 나오기 전까지 반복해서 라인을 읽음
                while (i < fields.length && !isTag(fields[i].trim())) {
                    Map<String, String> row = new LinkedHashMap<>();
                    boolean hasData = false; // 비어있는 r 그룹 생성 방지 변수

                    for (int r = 1; r <= n; r++) {
                        String fieldValue = (i < fields.length) ? fields[i++] : "";
                        // 빈 값(ex: |||)은 제외
                        if (!fieldValue.isEmpty()) {
                            row.put("r" + r, fieldValue);
                            hasData = true;
                        }
                    }

                    // 데이터가 하나라도 있는 r 그룹만 리스트에 추가
                    if (hasData) {
                        groupList.add(row);
                    }
                }
                rootNode.put(gKey, groupList); // g.. 태그 내부에 r 그룹 삽입
            } else {
                // 태그가 아닌 빈 문자열 등은 스킵
                i++;
            }
        }

        if (rootNode.isEmpty()) {
            return dataText;
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // Map을 JSON 문자열로 직렬화하여 반환
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
    }

    /**
     * 해당 필드가 그룹 태그인지 판별
     */
    private static boolean isTag(String field) {
        if (field == null) return false;
        return field.equals("@s@") || (field.startsWith("@g") && field.endsWith("@"));
    }
}