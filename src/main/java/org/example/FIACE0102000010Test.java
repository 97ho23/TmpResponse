package org.example;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class FIACE0102000010Test {

	public static void main(String[] args) throws IOException {
		String packet = "00025        N02 02000010";
		Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
		InputStream is = socket.getInputStream();
		OutputStream os = socket.getOutputStream();

		System.out.println("* FIACE0102000010Test Ver.20240620");
		System.out.println("* send packet");
		os.write(packet.getBytes("EUC-KR"));
		os.flush();

		int totRead = 0;
		byte[] lengthBytes = new byte[5];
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
		System.out.println("* receive packet");
		System.out.println("[" + bos.toString("MS949") + "]");

		bos.close();
		is.close();
		os.close();
		socket.close();
	}
}
