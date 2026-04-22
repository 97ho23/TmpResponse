package com.juho.request.tcp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TcpClientHwgiKnia {

    private static final int COMMON_HEADER_LENGTH = 92;
    private static final int DATALEN_OFFSET = 47;
    private static final int DATALEN_LENGTH = 4;

    // 💡 개별 세션을 관리하는 내부 클래스 (static 변수를 제거하고 객체화)
    static class TcpSession {
        private final int sessionId;
        private final String serverAddress;
        private final int port;
        private final String heartBeatMessage;
        private final long intervalMillis;
        private final String charset;

        private volatile Socket socket;
        private volatile DataOutputStream out;
        private volatile String sessionInfo = "";
        private ScheduledExecutorService heartbeatScheduler;

        public TcpSession(int sessionId, String serverAddress, int port, String heartBeatMessage, long intervalMillis, String charset) {
            this.sessionId = sessionId;
            this.serverAddress = serverAddress;
            this.port = port;
            this.heartBeatMessage = heartBeatMessage;
            this.intervalMillis = intervalMillis;
            this.charset = charset;
        }

        // 세션별 연결 스레드 시작
        public void start() {
            Thread connectionManager = new Thread(() -> {
                while (true) {
                    try {
                        socket = new Socket(serverAddress, port);
                        out = new DataOutputStream(socket.getOutputStream());
                        DataInputStream in = new DataInputStream(socket.getInputStream());

                        sessionInfo = String.format("[Session-%02d | %s:%d ➔ %s:%d]",
                                                    sessionId, socket.getLocalAddress().getHostAddress(), socket.getLocalPort(),
                                                    socket.getInetAddress().getHostAddress(), socket.getPort());

                        System.out.println("✅ " + sessionInfo + " 연결 성공!");

                        startHeartbeat();
                        readLoop(in);

                    }catch (java.io.EOFException e) {
                        // 💡 원인: 서버 측에서 소켓을 닫았을 때 발생. getMessage()가 null이므로 직접 메시지 출력
                        System.out.println("⚠️ [Session-" + String.format("%02d", sessionId) + "] 서버 측에서 연결을 종료했습니다 (EOF).");
                    } catch (Exception e) {
                        // 💡 e.getMessage() 대신 e.toString()을 사용하여 Exception 종류(예: SocketException)까지 출력
                        System.out.println("⚠️ [Session-" + String.format("%02d", sessionId) + "] 연결 끊김: " + e.toString());
                    } finally {
                        cleanupConnection();
                        try { Thread.sleep(5000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    }
                }
            });
            connectionManager.setDaemon(true);
            connectionManager.start();
        }

        private void readLoop(DataInputStream in) throws IOException {
            while (true) {
                byte[] headerBytes = new byte[COMMON_HEADER_LENGTH];
                in.readFully(headerBytes);

                String lenStr = new String(headerBytes, DATALEN_OFFSET, DATALEN_LENGTH, this.charset);
                int dataLen = Integer.parseInt(lenStr);

                byte[] dataBytes = new byte[dataLen];
                in.readFully(dataBytes);

                String headerStr = new String(headerBytes, this.charset);
                String bodyStr = new String(dataBytes, this.charset);

                System.out.println("\n[RCV] " + sessionInfo + " > [" + headerStr + bodyStr + "]");
            }
        }

        private void startHeartbeat() {
            if (heartbeatScheduler != null && !heartbeatScheduler.isShutdown()) heartbeatScheduler.shutdownNow();
            heartbeatScheduler = Executors.newSingleThreadScheduledExecutor();
            heartbeatScheduler.scheduleAtFixedRate(() -> {
                try {
                    if (out != null && !socket.isClosed()) {
                        sendMessage(heartBeatMessage, "HeartBeat");
                    }
                } catch (IOException e) {
                    cleanupConnection();
                }
            }, intervalMillis, intervalMillis, TimeUnit.MILLISECONDS);
        }

        private void cleanupConnection() {
            try {
                if (heartbeatScheduler != null) heartbeatScheduler.shutdownNow();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException ignored) {}
            out = null;
            socket = null;
        }

        // 해당 세션으로 데이터 전송
        public void sendMessage(String message, String logPrefix) throws IOException {
            if (message.trim().isEmpty() || out == null) return;
            byte[] fullMessageBytes = message.getBytes(this.charset);

            if (fullMessageBytes.length < COMMON_HEADER_LENGTH) return;

            int dataLen = fullMessageBytes.length - COMMON_HEADER_LENGTH;
            String lenStr = String.format("%0" + DATALEN_LENGTH + "d", dataLen);
            byte[] lenBytes = lenStr.getBytes(this.charset);

            System.arraycopy(lenBytes, 0, fullMessageBytes, DATALEN_OFFSET, DATALEN_LENGTH);

            // 일반 데이터 전송 시에만 로그 출력 (하트비트로 콘솔이 도배되는 것을 방지하려면 logPrefix 조건 추가 가능)
            // if (!logPrefix.equals("HeartBeat")) {
                System.out.println("\n[SND:" + logPrefix + "] " + sessionInfo + " > [" + new String(fullMessageBytes, this.charset) + "]");
            // }

            synchronized (this) {
                out.write(fullMessageBytes);
                out.flush();
            }
        }

        public boolean isConnected() {
            return out != null && socket != null && !socket.isClosed();
        }
    }

    // 💡 메인 실행 영역
    public static void main(String[] args) {
        String serverAddress = "192.168.10.31";
        int port = 10102;
        int targetSessionCount = 10; // 🚀 원하는 다중 세션 개수 설정
        long intervalMillis = 100000;
        String charset = "EUC-KR";

        Path heartBeatFilePath = Paths.get(".//input//K702HeartBeatReq.txt");

        if (!Files.exists(heartBeatFilePath)) {
            System.out.println("❌ 하트비트 파일을 찾을 수 없습니다.");
            return;
        }

        String heartBeatMessage;
        try {
            heartBeatMessage = Files.readString(heartBeatFilePath);
        } catch (IOException e) {
            System.out.println("❌ 파일 읽기 오류: " + e.getMessage());
            return;
        }

        System.out.println("🚀 총 " + targetSessionCount + "개의 다중 세션 연결을 시작합니다...");
        List<TcpSession> sessions = new ArrayList<>();

        // 지정된 개수만큼 세션 객체를 생성하고 독립적인 스레드로 구동
        for (int i = 1; i <= targetSessionCount; i++) {
            TcpSession session = new TcpSession(i, serverAddress, port, heartBeatMessage, intervalMillis, charset);
            sessions.add(session);
            session.start();

            // 서버에 너무 짧은 시간에 동시 연결이 몰려 Connection Refused가 나는 것을 방지 (0.1초 텀)
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        }

        // 콘솔 입력을 통해 모든 세션에 동시(Broadcast) 데이터 전송
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n⌨️ 전체 세션 Broadcast 모드 (종료: exit)");

        while (true) {
            String input = scanner.nextLine();
            if ("exit".equalsIgnoreCase(input.trim())) {
                System.out.println("프로그램을 종료합니다.");
                System.exit(0);
            }

            if (input.trim().isEmpty()) continue;

            String dataToSend = input;
            Path inputPath = Paths.get(input);
            if (Files.exists(inputPath) && !Files.isDirectory(inputPath)) {
                try {
                    dataToSend = Files.readString(inputPath);
                    System.out.println("📄 파일 내용을 전체 세션에 전송합니다: " + inputPath.getFileName());
                } catch (IOException e) {
                    continue;
                }
            }

            int activeCount = 0;
            for (TcpSession session : sessions) {
                if (session.isConnected()) {
                    try {
                        session.sendMessage(dataToSend, "Data");
                        activeCount++;
                    } catch (IOException ignored) {}
                }
            }
            System.out.println("✅ 총 " + activeCount + "개의 활성화된 세션에 전송을 완료했습니다.\n> ");
        }
    }
}