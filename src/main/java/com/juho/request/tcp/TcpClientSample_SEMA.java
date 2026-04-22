package com.juho.request.tcp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;

// 과학기술인공제회 우리은행 세션 유지 방식 연계 테스트 용 클라이언트 모듈
public class TcpClientSample_SEMA {

    public static void main(String[] args) {
        String serverAddress = "192.168.10.211";
        int port = 10102;
        Path filePath = Paths.get(".//input//K702HeartBeatReq.txt");
        int intervalMillis = 100000;
        int commonHeaderLength = 92;
        int datalenOffset = 47;
        int datalenLength = 4;

        if (!Files.exists(filePath)) {
            System.out.println("❌ " + filePath.toAbsolutePath() + " 파일을 찾을 수 없습니다.");
            return;
        }

        try (Socket socket = new Socket(serverAddress, port);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {

            String sessionInfo = String.format("[%s:%d ➔ %s:%d]",
                                               socket.getLocalAddress().getHostAddress(), socket.getLocalPort(),
                                               socket.getInetAddress().getHostAddress(), socket.getPort());

            System.out.println("✅ 서버와 연결되었습니다!");
            System.out.println("🔗 세션 정보: " + sessionInfo);

            // 💡 수신 스레드 (작성해주신 로직 적용)
            CompletableFuture.runAsync(() -> {
                try {
                    while (true) {
                        byte[] headerBytes = new byte[commonHeaderLength];
                        in.readFully(headerBytes);

                        String lenStr = new String(headerBytes, datalenOffset, datalenLength, StandardCharsets.UTF_8);
                        int dataLen = Integer.parseInt(lenStr);

                        byte[] dataBytes = new byte[dataLen];
                        in.readFully(dataBytes);

                        String headerStr = new String(headerBytes, StandardCharsets.UTF_8);
                        String bodyStr = new String(dataBytes, StandardCharsets.UTF_8);

                        System.out.println(sessionInfo + " Server (메가웨어) > [" + headerStr + bodyStr + "]");
                        System.out.println("--------------------------------------------------");
                    }
                } catch (java.io.EOFException e) {
                    System.out.println("❌ 서버가 연결을 정상적으로 종료했습니다.");
                } catch (Exception e) {
                    System.out.println("⚠️ 수신 중 오류 발생: " + e.getMessage());
                }
            });

            String message = Files.readString(filePath);

            while (true) {
                if (message.trim().isEmpty()) continue;

                // 1. 파일에서 읽은 통짜 메시지를 바이트 배열로 변환
                byte[] fullMessageBytes = message.getBytes(StandardCharsets.UTF_8);

                // 💡 안전 장치: 읽어온 메시지가 최소한 헤더 길이(92)는 넘는지 확인
                if (fullMessageBytes.length < commonHeaderLength) {
                    System.out.println("⚠️ [경고] 메시지가 헤더 길이(92바이트)보다 짧아 전송을 생략합니다: " + message);
                    continue;
                }

                // 2. 바디 길이 계산 (전체 길이 - 헤더 길이)
                int dataLen = fullMessageBytes.length - commonHeaderLength;

                // 3. 계산된 길이를 4자리 문자열(바이트)로 변환
                String lenStr = String.format("%0" + datalenLength + "d", dataLen);
                byte[] lenBytes = lenStr.getBytes(StandardCharsets.UTF_8);

                // 4. 💡 통짜 메시지 배열의 47번 인덱스부터 4바이트를 새로운 길이로 '덮어쓰기'
                System.arraycopy(lenBytes, 0, fullMessageBytes, datalenOffset, datalenLength);

                // 콘솔 출력 및 전송
                System.out.println(
                    sessionInfo + " Client (손보협회) > [" + new String(fullMessageBytes, StandardCharsets.UTF_8) + "]");

                out.write(fullMessageBytes);
                out.flush();

                Thread.sleep(intervalMillis);
            }

        } catch (Exception e) {
            System.err.println("통신 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}