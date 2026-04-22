package com.juho.request.tcp;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class LessTcpClient {

    public static void main(String[] args) throws IOException {
        String serverAddress = "192.168.10.75";
        int port = 21111;
        String reqPacket = "0250AE26     0001045220040040100000162110290939370000                                                   01188491358021                                                                                                                                        ";
        String reqCharset = "UTF-8";
        boolean isIncludeDataLength = false;
        boolean isSeparateDataLength = false;
        int datalenOffset = 0;
        int datalenLength = 4;

        // Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
        try (Socket socket = new Socket(serverAddress, port)) {
            socket.setSoTimeout(30000);
            InputStream is = socket.getInputStream();
            OutputStream os = socket.getOutputStream();

            System.out.println("* send Packet");
            os.write(reqPacket.getBytes(reqCharset));
            os.flush();

            int totRead = 0;
            byte[] lengthBytes = new byte[datalenLength];
            int read = is.read(lengthBytes);
            totRead += read;

            byte[] bytes = new byte[4096];
            int headerLength = Integer.parseInt(new String(lengthBytes));
            System.out.println("* header length : " + headerLength);

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bos.write(lengthBytes, 0, read);
            while ((read = is.read(bytes)) != -1) {
                bos.write(bytes, 0, read);
                totRead += read;
                if (headerLength <= totRead) {
                    break;
                }
            }
            bos.flush();

            System.out.println("* receive length : " + totRead);
            System.out.println("* receive Packet");
            System.out.println("[" + bos.toString("MS949") + "]");

            bos.close();
            is.close();
            os.close();
            socket.close();
        }
    }

}
