package com.juho.response.tcp.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.example.StringUtil;

public class DualPortTcpServer {

    private static OutputStream outputStream = null;
    private static final BlockingQueue<String> messageQueue = new LinkedBlockingQueue<>();
    private static final int DATA_LENGTH = 4;


    public static void main(String[] args) throws IOException {
        int inputPort = 19999;
        int outputPort = 20000;

        // Input 포트 처리 (클라이언트 → 서버)
        new Thread(() -> {
            try (ServerSocket inputServer = new ServerSocket(inputPort)) {
                System.out.println("Input 서버 대기 중 (port " + inputPort + ")");
                Socket socket = inputServer.accept();
                System.out.println("Input 연결 수락됨: " + socket.getRemoteSocketAddress());

                handleInput(socket);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();

        // Output 포트 처리 (서버 → 클라이언트)
        new Thread(() -> {
            try (ServerSocket outputServer = new ServerSocket(outputPort)) {
                System.out.println("Output 서버 대기 중 (port " + outputPort + ")");
                Socket socket = outputServer.accept();
                System.out.println("Output 연결 수락됨: " + socket.getRemoteSocketAddress());

                outputStream = socket.getOutputStream();
                handleOutput();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private static void handleInput(Socket socket) {
        try (InputStream in = socket.getInputStream()) {
            byte[] lengthBuffer = new byte[DATA_LENGTH];

            while (true) {
                int readLen = in.read(lengthBuffer);
                if (readLen == -1) break;
                if (readLen < DATA_LENGTH) continue;

                int bodyLen = Integer.parseInt(new String(lengthBuffer, StandardCharsets.UTF_8));
                byte[] bodyBuffer = new byte[bodyLen];
                int total = 0;

                while (total < bodyLen) {
                    int r = in.read(bodyBuffer, total, bodyLen - total);
                    if (r == -1) break;
                    total += r;
                }

                String message = new String(bodyBuffer, StandardCharsets.UTF_8);
                System.out.println("[수신] " + message);

                // 수신된 메시지를 큐에 저장
                messageQueue.offer(message);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleOutput() {
        try {
            while (true) {
                Thread.sleep(5000);
                String msg = messageQueue.take(); // blocking
                if (StringUtil.isNotEmpty(msg)) {
                    msg = "TEST00022025081415a123456789b123456789c123456RES";
                }
                if (outputStream != null) {
                    byte[] body = msg.getBytes(StandardCharsets.UTF_8);
                    String lenStr = String.format("%04d", body.length);
                    outputStream.write(lenStr.getBytes(StandardCharsets.UTF_8));
                    outputStream.write(body);
                    outputStream.flush();

                    System.out.println("[송신] " + msg);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
