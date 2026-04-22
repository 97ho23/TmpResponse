package com.juho.response.tcp.dto;

import java.net.Socket;

public class TcpSession {
    private final String sessionId;
    private final Socket socket;

    public TcpSession(String sessionId, Socket socket) {
        this.sessionId = sessionId;
        this.socket = socket;
    }

    public String getSessionId() {
        return sessionId;
    }

    public Socket getSocket() {
        return socket;
    }
}
