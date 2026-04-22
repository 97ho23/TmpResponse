package com.juho.response.tcp.handler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TcpIoHandler implements Runnable {

    private final Socket clientSocket;  // 인스턴스 변수로 선언하지만, 접근은 제한

    public TcpIoHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
            InputStream in = clientSocket.getInputStream();
            OutputStream out = clientSocket.getOutputStream()
        ) {
            byte[] lengthBuffer = new byte[5];
            while (true) {
                // 1. 길이 필드 5바이트 읽기
                int readLen = in.read(lengthBuffer);
                if (readLen == -1) break;

                // 연결이 끊긴 경우 처리
                if (readLen < 5) {
                    System.err.println("길이 필드가 부족합니다. 읽은 바이트 수: " + readLen);
                    break;
                }

                String lengthStr = new String(lengthBuffer, StandardCharsets.UTF_8);
                int bodyLength;
                try {
                    bodyLength = Integer.parseInt(lengthStr);
                } catch (NumberFormatException e) {
                    System.err.println("잘못된 길이 필드: " + lengthStr);
                    break;
                }

                // 2. 본문 데이터 읽기
                byte[] bodyBuffer = new byte[bodyLength];
                int totalRead = 0;
                while (totalRead < bodyLength) {
                    int r = in.read(bodyBuffer, totalRead, bodyLength - totalRead);
                    if (r == -1) {
                        System.err.println("본문 데이터 도중 연결 종료");
                        break;
                    }
                    totalRead += r;
                }

                String inputMessage = new String(bodyBuffer, StandardCharsets.UTF_8);
                System.out.println("클라이언트로부터 받은 메시지: " + inputMessage);

                // 3. 응답
                String tempResponseBody = "valuevaluevaluevaluevalue{\"uafRequest\":\"{\\\"uafProtocolMessage\\\" : \\\"{\\\\\\\"header\\\\\\\" : \\\\\\\"value\\\\\\\",\\\\\\\"value2\\\\\\\" : \\\\\\\"value\\\\\\\"}\\\"}\",\"op\":\"Reg\",\"statusCode\":1200}";
                byte[] responseBody = tempResponseBody.getBytes(StandardCharsets.UTF_8);
                String responseLengthStr = String.format("%05d", responseBody.length);
                out.write(responseLengthStr.getBytes(StandardCharsets.UTF_8));
                out.write(responseBody);
                out.flush();
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
