package org.example;

import java.io.FileOutputStream;
import java.nio.charset.Charset;

public class FixedLengthGenerator {
    public static void main(String[] args) {
        try {
            Charset charset = Charset.forName("EUC-KR");

            // 필드 설정: {필드명, 길이, 값}
            // 메일
/*            Object[][] fields = {
                {"umsGb", 1, "M"},
                {"seq", 100, "K_CALLC_2026041414411017761452707508093908"},
                {"ecareNo", 15, "1164"},
                {"systemId", 20, "K_CALLC"},
                {"reqDeptId", 50, "청주센터"},
                {"reqUserId", 50, "8093908"},
                {"tmpType", 1, "T"},
                {"receiverNm", 50, "김선겸"},
                {"receiver", 100, "tjsrua66@naver.com"},
                {"senderNm", 50, "한화손해보험"},
                {"sender", 100, "not-return@hwgi.kr"},
                {"subject", 255, "(한화손해보험)치과치료진료확인서.pdf"},
                {"contentHtml", 100, "치과치료진료확인서입니다."},
                {"data", 5000, "1"},
                {"secuKey", 13, ""},
                {"attachCnt", 2, "01"},
                {"attachHanName", 100, "(한화손해보험)치과치료진료확인서.pdf"},
                {"attachName", 100, "IVR/CAL_BZ/(한화손해보험)치과치료진료확인서.pdf"}
            };*/
            // 팩스
            Object[][] fields = {
                {"umsGb", 1, "F"},
                {"seq", 100, "CFM20260414094404000001"},
                {"ecareNo", 15, "5048"},
                {"systemId", 20, "CFM"},
                {"reqDeptId", 50, "9999999"},
                {"reqUserId", 50, "6020471"},
                {"tmpType", 1, "J"},
                {"receiverNm", 50, "곽성은"},
                {"receiver", 100, "6020471@hanwha.com"},
                {"senderNm", 50, "SAP 자산운용 시스템"},
                {"sender", 100, "sap_automail@hanwha.com"},
                {"subject", 255, "[SAP] 신용정보원 미송신 건 알림"},
                {"contentHtml", 100, "* 신용정보원 미송신 건"},
                {"data", 5000, "@s@|f|3|* 신용정보원 미송신 건|&lt;table class=&quot;tb&quot;&gt;&lt;thead&gt;&lt;tr&gt;&lt;th&gt;주요 일자&lt;/th&gt;&lt;th&gt;거래번호&lt;/th&gt;&lt;th&gt;거래구분코드명&lt;/th&gt;&lt;th&gt;처리구분명&lt;/th&gt;&lt;th&gt;상품구분&lt;/th&gt;&lt;th&gt;등록사유발생일자&lt;/th&gt;&lt;th&gt;최종변경일자&lt;/th&gt;&lt;th&gt;사업자등록번호&lt;/th&gt;&lt;th&gt;상호명&lt;/th&gt;&lt;/tr&gt;&lt;/thead&gt;&lt;tbody&gt;&lt;tr&gt;&lt;td&gt;2026.03.30&lt;/td&gt;&lt;td&gt;L240900301001LN00100001&lt;/td&gt;&lt;td&gt;신용공여정보 집중&lt;/td&gt;&lt;td&gt;정정&lt;/td&gt;&lt;td&gt;대출&lt;/td&gt;&lt;td&gt;2024.09.30&lt;/td&gt;&lt;td&gt;2026.03.30&lt;/td&gt;&lt;td&gt;2898603133&lt;/td&gt;&lt;td&gt;경기남부보람교육(주)&lt;/td&gt;&lt;/tr&gt;&lt;/tbody&gt;&lt;/table&gt;|- SAP 자산운용시스템 '신용정보원 송수신 정보관리' (ZRCFMIFCREDIT)에서 확인 바랍니다."},
                {"secuKey", 13, ""},
                {"attachCnt", 2, "00"},
                {"attachHanName", 100, ""},
                {"attachName", 100, ""}
            };

            byte[] totalPacket = new byte[6617];
            int currentPos = 0;

            for (Object[] field : fields) {
                String name = (String) field[0];
                int length = (int) field[1];
                String value = (String) field[2];

                // EUC-KR로 인코딩된 바이트 배열 획득
                byte[] valueBytes = value.getBytes(charset);
                byte[] chunk = new byte[length];

                // 초기값을 공백(Space, 0x20)으로 채우기
                for (int i = 0; i < length; i++) {
                    chunk[i] = 0x20;
                }

                // 실제 데이터를 chunk에 복사 (길이를 초과하면 절삭)
                int bytesToCopy = Math.min(valueBytes.length, length);
                System.arraycopy(valueBytes, 0, chunk, 0, bytesToCopy);

                // 전체 패킷 배열에 추가
                System.arraycopy(chunk, 0, totalPacket, currentPos, length);

                System.out.printf("필드: %-15s | 길이: %4d | 현재위치: %4d%n", name, length, currentPos);
                currentPos += length;
            }

            System.out.println("-----------------------------------------");
            System.out.println("최종 생성 바이트 길이: " + totalPacket.length);

            // 파일로 저장하여 확인 (메모장 등에서 깨져 보일 수 있으나 바이트는 정확함)
            try (FileOutputStream fos = new FileOutputStream("payload_fixed.txt")) {
                fos.write(totalPacket);
            }

            // 만약 String으로 확인하고 싶다면 (주의: 인코딩에 따라 출력이 달라질 수 있음)
            // String resultString = new String(totalPacket, charset);
            // System.out.println(resultString);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}