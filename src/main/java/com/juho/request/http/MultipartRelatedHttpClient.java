package com.juho.request.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * multipart/related 전문 전송 테스트 클라이언트.
 *
 * <pre>
 * Content-Type: multipart/related; type="application/json"; charset="utf-8"; boundary=xxxx
 *
 * --xxxx
 * Content-Disposition: form-data; name="JSON"
 * Content-Type: application/json; charset=UTF-8
 * Content-Transfer-Encoding: 8bit
 *
 * {"header":{...},"payload":{...}}
 * --xxxx
 * Content-Disposition: form-data; name="FILE-2"; filename="photo.jpg"
 * Content-Type: application/octet-stream
 * Content-Transfer-Encoding: binary
 *
 * &lt;JPEG 바이너리&gt;
 * --xxxx--
 * </pre>
 *
 * 실행: MultipartRelatedHttpClient [URL] [첨부파일경로] [JSON파일경로]
 */
public class MultipartRelatedHttpClient {

    private static final String TARGET_URL = "http://192.168.10.211:13120/KKOTEST001";

    /** 첨부할 파일 경로. 비어있거나 존재하지 않으면 더미 JPEG 바이너리를 생성해서 전송한다. */
    private static final String ATTACH_FILE_PATH = "";

    /** JSON 파트를 파일에서 읽고 싶을 때 지정. 비어있으면 아래 DEFAULT_JSON 사용. */
    private static final String JSON_FILE_PATH = "";

    private static final String DEFAULT_JSON =
        "{\"header\":{\"ifTxCd\":\"ifGlobalId\",\"txCd\":\"txCd\"},\"payload\":{\"name\":\"홍길동\",\"age\":\"30\"}}";

    private static final String JSON_PART_NAME = "JSON";
    private static final String FILE_PART_NAME = "FILE-2";
    private static final String FILE_PART_FILENAME = "photo.jpg";

    private static final byte[] CRLF = "\r\n".getBytes(StandardCharsets.UTF_8);
    private static final String DASH = "--";

    public static void main(String[] args) throws Exception {
        String url = arg(args, 0, TARGET_URL);
        String attachPath = arg(args, 1, ATTACH_FILE_PATH);
        String jsonPath = arg(args, 2, JSON_FILE_PATH);

        // JSON 파트 (파일 지정 시 원문 그대로 사용, 인코딩 변환 금지)
        byte[] jsonBytes;
        if (!jsonPath.isEmpty()) {
            jsonBytes = Files.readAllBytes(Paths.get(jsonPath));
        } else {
            jsonBytes = DEFAULT_JSON.getBytes(StandardCharsets.UTF_8);
        }

        // 파일 파트
        byte[] fileBytes;
        String fileName;
        if (!attachPath.isEmpty() && Files.exists(Paths.get(attachPath))) {
            Path p = Paths.get(attachPath);
            fileBytes = Files.readAllBytes(p);
            fileName = p.getFileName().toString();
        } else {
            fileBytes = dummyJpeg();
            fileName = FILE_PART_FILENAME;
            System.out.println("[INFO] 첨부파일이 지정되지 않아 더미 JPEG(" + fileBytes.length + " bytes)를 전송합니다.");
        }

        List<Part> parts = new ArrayList<>();
        parts.add(Part.json(JSON_PART_NAME, jsonBytes));
        parts.add(Part.file(FILE_PART_NAME, fileName, fileBytes));

        MultipartRelatedHttpClient client = new MultipartRelatedHttpClient();
        client.post(url, parts);
    }

    /** multipart/related 전문을 만들어 POST 한다. */
    public void post(String url, List<Part> parts) {
        String boundary = UUID.randomUUID().toString();
        byte[] body = buildBody(boundary, parts);

        System.out.println("========== REQUEST ==========");
        System.out.println("POST " + url);
        System.out.println("Content-Type: " + contentTypeHeader(boundary));
        System.out.println("Content-Length: " + body.length);
        System.out.println(preview(boundary, parts));
        System.out.println("=============================");

        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setInstanceFollowRedirects(false);

            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(60_000);

            conn.setRequestProperty("Connection", "close");
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("Content-Type", contentTypeHeader(boundary));

            // 바이너리 파트가 섞여있으므로 chunked 대신 고정 길이로 전송
            conn.setFixedLengthStreamingMode(body.length);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body);
                os.flush();
            }

            int status = conn.getResponseCode();
            InputStream is = (status >= 400) ? conn.getErrorStream() : conn.getInputStream();
            byte[] respBytes = (is != null) ? readAllBytes(is) : new byte[0];
            String respStr = new String(respBytes, StandardCharsets.UTF_8);

            System.out.println("========== RESPONSE =========");
            System.out.println("status=" + status);
            System.out.println(respStr);
            System.out.println("=============================");
        } catch (Exception e) {
            System.err.println("request failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String contentTypeHeader(String boundary) {
        return "multipart/related; type=\"application/json\"; charset=\"utf-8\"; boundary=" + boundary;
    }

    /** 파트들을 CRLF 규격에 맞춰 하나의 바이트 배열로 조립한다. */
    private byte[] buildBody(String boundary, List<Part> parts) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            for (Part part : parts) {
                baos.write((DASH + boundary).getBytes(StandardCharsets.UTF_8));
                baos.write(CRLF);
                baos.write(part.headerBytes());
                baos.write(CRLF);   // 헤더와 바디 구분용 빈 줄
                baos.write(part.content);
                baos.write(CRLF);
            }
            baos.write((DASH + boundary + DASH).getBytes(StandardCharsets.UTF_8));
            baos.write(CRLF);
        } catch (IOException e) {
            // ByteArrayOutputStream 은 IOException 이 발생하지 않지만 시그니처상 처리
            throw new IllegalStateException("multipart body build failed", e);
        }
        return baos.toByteArray();
    }

    /** 콘솔 확인용 전문 미리보기 (바이너리 파트는 길이만 표기). */
    private String preview(String boundary, List<Part> parts) {
        StringBuilder sb = new StringBuilder();
        for (Part part : parts) {
            sb.append(DASH).append(boundary).append("\r\n");
            sb.append(new String(part.headerBytes(), StandardCharsets.UTF_8));
            sb.append("\r\n");
            if (part.textPart) {
                sb.append(new String(part.content, StandardCharsets.UTF_8));
            } else {
                sb.append("<binary ").append(part.content.length).append(" bytes>");
            }
            sb.append("\r\n");
        }
        sb.append(DASH).append(boundary).append(DASH);
        return sb.toString();
    }

    /** multipart 파트 하나. */
    public static class Part {

        private final String name;
        private final String fileName;      // 파일 파트가 아니면 null
        private final String contentType;
        private final String transferEncoding;
        private final byte[] content;
        private final boolean textPart;

        private Part(String name, String fileName, String contentType, String transferEncoding,
                     byte[] content, boolean textPart) {
            this.name = name;
            this.fileName = fileName;
            this.contentType = contentType;
            this.transferEncoding = transferEncoding;
            this.content = content;
            this.textPart = textPart;
        }

        public static Part json(String name, byte[] content) {
            return new Part(name, null, "application/json; charset=UTF-8", "8bit", content, true);
        }

        public static Part file(String name, String fileName, byte[] content) {
            return new Part(name, fileName, "application/octet-stream", "binary", content, false);
        }

        public static Part of(String name, String fileName, String contentType,
                              String transferEncoding, byte[] content, boolean textPart) {
            return new Part(name, fileName, contentType, transferEncoding, content, textPart);
        }

        private byte[] headerBytes() {
            StringBuilder sb = new StringBuilder();
            sb.append("Content-Disposition: form-data; name=\"").append(name).append("\"");
            if (fileName != null) {
                sb.append("; filename=\"").append(fileName).append("\"");
            }
            sb.append("\r\n");
            sb.append("Content-Type: ").append(contentType).append("\r\n");
            sb.append("Content-Transfer-Encoding: ").append(transferEncoding).append("\r\n");
            return sb.toString().getBytes(StandardCharsets.UTF_8);
        }
    }

    /** 첨부파일 없이 바로 테스트할 수 있도록 최소 크기의 유효한 JPEG(1x1 흰색) 바이트를 만든다. */
    private static byte[] dummyJpeg() {
        int[] jpeg = {
            0xFF, 0xD8, 0xFF, 0xE0, 0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01, 0x01, 0x00,
            0x00, 0x01, 0x00, 0x01, 0x00, 0x00, 0xFF, 0xDB, 0x00, 0x43, 0x00, 0xFF, 0xFF, 0xFF,
            0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF,
            0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF,
            0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF,
            0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF,
            0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xC0, 0x00, 0x0B, 0x08, 0x00, 0x01, 0x00, 0x01, 0x01,
            0x01, 0x11, 0x00, 0xFF, 0xC4, 0x00, 0x14, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x03, 0xFF, 0xC4, 0x00,
            0x14, 0x10, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00, 0x00, 0xFF, 0xDA, 0x00, 0x08, 0x01, 0x01, 0x00, 0x00, 0x3F,
            0x00, 0x37, 0xFF, 0xD9
        };
        byte[] bytes = new byte[jpeg.length];
        for (int i = 0; i < jpeg.length; i++) {
            bytes[i] = (byte) jpeg[i];
        }
        return bytes;
    }

    private static String arg(String[] args, int index, String defaultValue) {
        if (args.length > index && args[index] != null && !args[index].isBlank()) {
            return args[index];
        }
        return defaultValue;
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        try (InputStream input = is; ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
