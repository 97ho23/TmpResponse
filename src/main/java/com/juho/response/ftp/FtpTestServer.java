package com.juho.response.ftp;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.ftpserver.FtpServer;
import org.apache.ftpserver.FtpServerFactory;
import org.apache.ftpserver.ftplet.Authority;
import org.apache.ftpserver.ftplet.UserManager;
import org.apache.ftpserver.listener.ListenerFactory;
import org.apache.ftpserver.usermanager.PropertiesUserManagerFactory;
import org.apache.ftpserver.usermanager.impl.BaseUser;
import org.apache.ftpserver.usermanager.impl.WritePermission;

public class FtpTestServer {

    public static void main(String[] args) {
        try {
            // 1. 서버 팩토리 생성
            FtpServerFactory serverFactory = new FtpServerFactory();

            // 2. 리스너(포트) 설정
            ListenerFactory factory = new ListenerFactory();
            factory.setPort(2222); // 21번은 관리자 권한 필요하므로 2121로 설정
            serverFactory.addListener("default", factory.createListener());

            // 3. 사용자 관리자 설정 (메모리 방식 아님, 파일 기반이지만 여기선 임시로 설정)
            PropertiesUserManagerFactory userManagerFactory = new PropertiesUserManagerFactory();
            UserManager userManager = userManagerFactory.createUserManager();

            // 4. 사용자 생성 (ID: megaware / PW: 1234)
            BaseUser user = new BaseUser();
            user.setName("megaware");
            user.setPassword("megatus1!");

            // 4-1. 홈 디렉토리 설정 (내 컴퓨터의 특정 폴더 지정)
            // 주의: 이 폴더가 실제로 존재해야 에러가 안 납니다!
            String homeDir = "C:\\Users\\YOON\\Downloads\\FTPTEST";
            new File(homeDir).mkdirs(); // 폴더 자동 생성
            user.setHomeDirectory(homeDir);

            // 4-2. 쓰기 권한 부여 (이게 없으면 업로드 불가)
            List<Authority> authorities = new ArrayList<>();
            authorities.add(new WritePermission());
            user.setAuthorities(authorities);

            // 5. 서버에 사용자 등록
            userManager.save(user);
            serverFactory.setUserManager(userManager);

            // 6. 서버 시작
            FtpServer server = serverFactory.createServer();
            server.start();

            System.out.println("========================================");
            System.out.println("FTP Server Started on Port 2222");
            System.out.println("Home Dir: " + new File(homeDir).getAbsolutePath());
            System.out.println("========================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}