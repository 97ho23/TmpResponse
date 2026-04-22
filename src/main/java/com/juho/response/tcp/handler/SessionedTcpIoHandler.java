package com.juho.response.tcp.handler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import com.juho.response.tcp.dto.TcpSession;
import com.juho.response.tcp.server.InChannelTcpServer;

public class SessionedTcpIoHandler implements Runnable {

    private final TcpSession session;

    public SessionedTcpIoHandler(TcpSession session) {
        this.session = session;
    }

    @Override
    public void run() {
        Socket clientSocket = session.getSocket();
        try (
            InputStream in = clientSocket.getInputStream();
            OutputStream out = clientSocket.getOutputStream()
        ) {
            byte[] lengthBuffer = new byte[5];
            while (true) {
                int readLen = in.read(lengthBuffer);
                if (readLen == -1) break;

                if (readLen < 5) {
                    System.err.println("길이 필드 부족. 세션: " + session.getSessionId());
                    break;
                }

                String lengthStr = new String(lengthBuffer, StandardCharsets.UTF_8);
                int bodyLength;
                try {
                    bodyLength = Integer.parseInt(lengthStr);
                } catch (NumberFormatException e) {
                    System.err.println("길이 파싱 오류. 세션: " + session.getSessionId());
                    break;
                }

                byte[] bodyBuffer = new byte[bodyLength];
                int totalRead = 0;
                while (totalRead < bodyLength) {
                    int r = in.read(bodyBuffer, totalRead, bodyLength - totalRead);
                    if (r == -1) break;
                    totalRead += r;
                }

                String inputMessage = new String(bodyBuffer, StandardCharsets.UTF_8);
                System.out.println("[" + session.getSessionId() + "] 메시지 수신: " + inputMessage);

                // 응답 생성
                String responseJson = "{\"status\":\"OK\",\"sessionId\":\"" + session.getSessionId() + "\"}";
                byte[] responseBody = responseJson.getBytes(StandardCharsets.UTF_8);
                String responseLength = String.format("%05d", responseBody.length);

                out.write(responseLength.getBytes(StandardCharsets.UTF_8));
                out.write(responseBody);
                out.flush();
            }

        } catch (IOException e) {
            System.err.println("세션 I/O 오류: " + session.getSessionId());
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            InChannelTcpServer.removeSession(session.getSessionId());
        }
    }
}
