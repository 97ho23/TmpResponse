package com.juho.response.ftp;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.sshd.common.NamedFactory;
import org.apache.sshd.common.file.virtualfs.VirtualFileSystemFactory;
import org.apache.sshd.common.kex.KeyExchangeFactory;
import org.apache.sshd.common.signature.Signature;
import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;
import org.apache.sshd.server.subsystem.sftp.SftpSubsystemFactory;

public class SftpTestServer {

    public static void main(String[] args) throws Exception {
        SshServer sshd = SshServer.setUpDefaultServer();
        sshd.setPort(2222); // SFTP 포트

        // 🔑 호스트키: RSA 또는 DSA만 사용
        sshd.setKeyPairProvider(new SimpleGeneratorHostKeyProvider(Paths.get("hostkey_rsa.ser")));
        // DSS(DSA) 키도 추가하려면
        // sshd.setKeyPairProvider(new SimpleGeneratorHostKeyProvider(Paths.get("hostkey_dss.ser"), KeyUtils.DSS_ALGORITHM));


        // 사용자 인증 (간단 패스워드)
        sshd.setPasswordAuthenticator((username, password, session) ->
                                          "mgtuser".equals(username) && "megatus1!".equals(password));

        // SFTP 서브시스템
        sshd.setSubsystemFactories(Collections.singletonList(new SftpSubsystemFactory()));

        // 🔒 SignatureFactories: ssh-rsa + ssh-dss만 허용
        List<NamedFactory<Signature>> allowedSignatures = new ArrayList<>();
        for (NamedFactory<Signature> sig : sshd.getSignatureFactories()) {
            String name = sig.getName().toLowerCase();
            if ("ssh-rsa".equals(name) || "ssh-dss".equals(name)) {
                allowedSignatures.add(sig);
            }
        }
        sshd.setSignatureFactories(allowedSignatures);
        // sshd.setSignatureFactories(sshd.getSignatureFactories());

        // 🔒 KeyExchangeFactories: 기본 DH 그룹 포함
/*        List<KeyExchangeFactory> kexList = new ArrayList<>();
        for (KeyExchangeFactory kex : sshd.getKeyExchangeFactories()) {
            String name = kex.getName().toLowerCase();
            // ecdh 및 diffie-hellman 그룹 허용
            if (name.contains("diffie-hellman") || name.contains("ecdh")) {
                kexList.add(kex);
            }
        }*/
        sshd.setKeyExchangeFactories(sshd.getKeyExchangeFactories());


        /*sshd.setSignatureFactories(sshd.getSignatureFactories()); // 기본값 유지
        sshd.setKeyExchangeFactories(sshd.getKeyExchangeFactories()); // 기본값 유지*/

        // sftp-root 디렉토리를 루트로 사용하는 VirtualFileSystemFactory 생성
        sshd.setFileSystemFactory(new VirtualFileSystemFactory(
            Paths.get("C:\\Users\\YOON\\Documents\\VSCode workspace\\TmpResponse\\output")));

        for (NamedFactory<Signature> sig : sshd.getSignatureFactories()) {
            System.out.println("Server Signature: " + sig.getName());
        }
        for (KeyExchangeFactory kex : sshd.getKeyExchangeFactories()) {
            System.out.println("Server KEX: " + kex.getName());
        }

        sshd.start();
        System.out.println("✅ SFTP 서버 시작: sftp://juholocal:megatus1!@localhost:2222/");

        // 서버 종료 전까지 main 스레드 대기
        Thread.currentThread().join();

/*        // 서버 종료 전까지 main 스레드 대기
        Thread.sleep(Long.MAX_VALUE);*/
    }
}
