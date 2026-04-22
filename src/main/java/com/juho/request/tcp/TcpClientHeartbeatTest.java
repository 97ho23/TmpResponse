package com.juho.request.tcp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TcpClientHeartbeatTest {

    private static final int COMMON_HEADER_LENGTH = 92;
    private static final int DATALEN_OFFSET = 47;
    private static final int DATALEN_LENGTH = 4;

    public static void main(String[] args) {
        String serverAddress = "192.168.10.211";
        int port = 10102;
        Path heartBeatFilePath = Paths.get(".//input//K702HeartBeatReq.txt");
        long intervalMillis = 100000;

        if (!Files.exists(heartBeatFilePath)) {
            System.out.println("❌ " + heartBeatFilePath.toAbsolutePath() + " 파일을 찾을 수 없습니다.");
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

            // 1️⃣ 수신 전담 스레드 (서버 응답 비동기 대기)
            CompletableFuture.runAsync(() -> {
                try {
                    while (true) {
                        byte[] headerBytes = new byte[COMMON_HEADER_LENGTH];
                        in.readFully(headerBytes);

                        String lenStr = new String(headerBytes, DATALEN_OFFSET, DATALEN_LENGTH, StandardCharsets.UTF_8);
                        int dataLen = Integer.parseInt(lenStr);

                        byte[] dataBytes = new byte[dataLen];
                        in.readFully(dataBytes);

                        String headerStr = new String(headerBytes, StandardCharsets.UTF_8);
                        String bodyStr = new String(dataBytes, StandardCharsets.UTF_8);

                        System.out.println("\n[RCV] " + sessionInfo + " Server > [" + headerStr + bodyStr + "]");
                        System.out.println("--------------------------------------------------");
                    }
                } catch (java.io.EOFException e) {
                    System.out.println("\n❌ 서버가 연결을 정상적으로 종료했습니다.");
                    System.exit(0);
                } catch (Exception e) {
                    System.out.println("\n⚠️ 수신 중 오류 발생: " + e.getMessage());
                }
            });

            // 2️⃣ 하트비트 전담 스레드 (주기적 전송)
            String heartBeatMessage = Files.readString(heartBeatFilePath);
            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    sendMessage(out, heartBeatMessage, sessionInfo, "HeartBeat");
                } catch (IOException e) {
                    System.out.println("⚠️ 하트비트 전송 실패: " + e.getMessage());
                }
            }, 0, intervalMillis, TimeUnit.MILLISECONDS);

            // 3️⃣ 메인 스레드 (수동 데이터 전송용 프롬프트)
            Scanner scanner = new Scanner(System.in);
            System.out.println("\n⌨️ 일반 데이터 전송 모드입니다.");
            System.out.println("보낼 전문 내용이나 파일 경로(.txt)를 입력하세요. (종료하려면 'exit' 입력)");

            while (true) {
                System.out.print("> ");
                String input = scanner.nextLine();

                if ("exit".equalsIgnoreCase(input.trim())) {
                    System.out.println("프로그램을 종료합니다.");
                    scheduler.shutdown();
                    break;
                }

                if (input.trim().isEmpty()) continue;

                String dataToSend = input;

                // 만약 입력한 값이 존재하는 파일 경로라면 파일 내용을 읽어서 전송
                Path inputPath = Paths.get(input);
                if (Files.exists(inputPath) && !Files.isDirectory(inputPath)) {
                    dataToSend = Files.readString(inputPath);
                    System.out.println("📄 파일 내용을 전송합니다: " + inputPath.getFileName());
                }

                // 일반 데이터 전송
                sendMessage(out, dataToSend, sessionInfo, "Data");
            }

        } catch (Exception e) {
            System.err.println("통신 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    // 💡 메시지 조립 및 전송을 담당하는 공통 메서드
    private static void sendMessage(DataOutputStream out, String message, String sessionInfo, String logPrefix) throws IOException {
        if (message.trim().isEmpty()) return;

        byte[] fullMessageBytes = message.getBytes(StandardCharsets.UTF_8);

        if (fullMessageBytes.length < COMMON_HEADER_LENGTH) {
            System.out.println("\n⚠️ [경고] 전문 길이가 짧습니다. 전송 생략: " + message);
            return;
        }

        int dataLen = fullMessageBytes.length - COMMON_HEADER_LENGTH;
        String lenStr = String.format("%0" + DATALEN_LENGTH + "d", dataLen);
        byte[] lenBytes = lenStr.getBytes(StandardCharsets.UTF_8);

        System.arraycopy(lenBytes, 0, fullMessageBytes, DATALEN_OFFSET, DATALEN_LENGTH);

        System.out.println("\n[SND:" + logPrefix + "] " + sessionInfo + " Client > [" + new String(fullMessageBytes, StandardCharsets.UTF_8) + "]");

        // 동기화 블록으로 두 스레드(하트비트, 메인)가 동시에 쓰는 것을 방지
        synchronized (out) {
            out.write(fullMessageBytes);
            out.flush();
        }
    }
}