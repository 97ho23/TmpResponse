package com.juho.response.tcp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import com.juho.response.tcp.handler.TcpIoHandler;

public class LessTcpServer {

    public static void main(String[] args) {
        int serverPort = 19999;
        if (args.length != 0 && args[0] != null) {
            serverPort = Integer.parseInt(args[0]);
        }
        try (ServerSocket serverSocket = new ServerSocket(serverPort)) {
            System.out.println("서버가 시작되었습니다. 클라이언트를 기다리고 있습니다...");

            while (true) {
                Socket clientSocket = serverSocket.accept();  // 클라이언트 연결 대기
                System.out.println("새 클라이언트가 연결되었습니다.");

                // 클라이언트 요청을 처리할 새로운 스레드 생성
                TcpIoHandler TcpIoHandler = new TcpIoHandler(clientSocket);
                new Thread(TcpIoHandler).start();  // 스레드 시작
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


