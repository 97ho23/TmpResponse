package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public final class Base64Util {

    private Base64Util() {}

    /* ===== 문자열 <-> Base64 ===== */

    // 문자열을 Base64 문자열로 (UTF-8 기준)
    public static String encodeString(String plain) {
        if (plain == null) return null;
        return Base64.getEncoder().encodeToString(plain.getBytes(StandardCharsets.UTF_8));
    }

    // Base64 문자열을 원본 문자열로 (UTF-8 기준)
    public static String decodeToString(String base64) {
        if (base64 == null) return null;
        byte[] bytes = Base64.getDecoder().decode(base64);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /* ===== 바이트 배열 <-> Base64 ===== */

    public static String encodeBytes(byte[] data) {
        if (data == null) return null;
        return Base64.getEncoder().encodeToString(data);
    }

    public static byte[] decodeToBytes(String base64) {
        if (base64 == null) return null;
        return Base64.getDecoder().decode(base64);
    }

    /* ===== URL-Safe ( '+' -> '-', '/' -> '_' ) ===== */

    public static String encodeUrlSafe(byte[] data) {
        if (data == null) return null;
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    public static byte[] decodeUrlSafe(String base64Url) {
        if (base64Url == null) return null;
        // URL-safe에서도 일반 디코더가 자동 처리하지만, 명시적으로 UrlDecoder 사용
        return Base64.getUrlDecoder().decode(base64Url);
    }

    /* ===== MIME (줄바꿈 포함, 이메일/로그 전송 등에 유용) ===== */

    public static String encodeMime(byte[] data) {
        if (data == null) return null;
        // MIME 인코더는 길이에 따라 자동으로 줄바꿈(\r\n)을 삽입
        return Base64.getMimeEncoder().encodeToString(data);
    }

    /* ===== 파일 <-> 파일 스트리밍 ===== */

    // 바이너리 파일을 Base64 텍스트 파일로 저장 (대용량 안전: 스트리밍)
    public static void encodeFileToBase64File(Path inputBinary, Path outputText) throws IOException {
        try (InputStream in = Files.newInputStream(inputBinary);
             OutputStream out = Base64.getEncoder().wrap(Files.newOutputStream(outputText))) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
        }
    }

    // Base64 텍스트 파일을 바이너리 파일로 복원 (대용량 안전: 스트리밍)
    public static void decodeBase64FileToFile(Path inputText, Path outputBinary) throws IOException {
        try (InputStream in = Base64.getDecoder().wrap(Files.newInputStream(inputText));
             OutputStream out = Files.newOutputStream(outputBinary)) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
        }
    }

    /* ===== 간단 실행 데모 ===== */
    public static void main(String[] args) throws Exception {
        String original = "7JuQ67O466y47J6Q7Je0YWJjMTIz";
        System.out.println("original = [" + original + "]");

        // String b64enc = encodeString(original);
        // System.out.println("base64 ENC  = " + b64enc);

        String b64dec = decodeToString(original);
        System.out.println("Base64 DEC = [" + b64dec + "]");

        // URL-safe 예시
        // String urlSafe = encodeUrlSafe("a+/b?".getBytes(StandardCharsets.UTF_8));
        // System.out.println("urlSafe  = " + urlSafe);

        // 파일 인/디코드 예시 (원하면 주석 해제)
        // Path in = Path.of("input.bin");
        // Path outTxt = Path.of("encoded.txt");
        // Path outBin = Path.of("decoded.bin");
        // encodeFileToBase64File(in, outTxt);
        // decodeBase64FileToFile(outTxt, outBin);
    }
}
