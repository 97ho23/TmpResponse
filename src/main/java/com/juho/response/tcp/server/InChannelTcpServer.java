package com.juho.response.tcp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.juho.response.tcp.dto.TcpSession;
import com.juho.response.tcp.handler.SessionedTcpIoHandler;

public class InChannelTcpServer {

    // 세션을 저장할 맵 (key: sessionId, value: TcpSession)
    private static final ConcurrentMap<String, TcpSession> sessionMap = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int serverPort = 19999;
        if (args.length != 0 && args[0] != null) {
            serverPort = Integer.parseInt(args[0]);
        }

        ExecutorService executorService = Executors.newFixedThreadPool(1);

        try (ServerSocket serverSocket = new ServerSocket(serverPort)) {
            System.out.println("서버가 시작되었습니다. 클라이언트를 기다리고 있습니다...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String sessionId = UUID.randomUUID().toString();
                TcpSession session = new TcpSession(sessionId, clientSocket);

                sessionMap.put(sessionId, session);
                System.out.println("새 클라이언트 연결됨. 세션 ID: " + sessionId);

                executorService.submit(new SessionedTcpIoHandler(session));
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown();
        }
    }

    // 세션 제거를 위한 헬퍼
    public static void removeSession(String sessionId) {
        sessionMap.remove(sessionId);
        System.out.println("세션 제거됨: " + sessionId);
    }
}
