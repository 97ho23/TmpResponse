package com.juho.request.http;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.megatus.jmwc.MegawareInvoker;
import com.megatus.jmwc.exception.JmwcException;

public class HwgiJmwcHttpClient {

    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        String formatted = now.format(DateTimeFormatter.ofPattern("[HH:mm:ss.SSS]"));
        HwgiJmwcHttpClient client = new HwgiJmwcHttpClient();
        System.out.println(Thread.currentThread().getName() + " [" + formatted + "] TASKS START !!!");
        client.multiCall();
    }

/*    private void singleCall() {
        MegawareInvoker invoker = new MegawareInvoker();
        LocalDateTime now = LocalDateTime.now();
        String formatted = now.format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        System.out.println(Thread.currentThread().getName() + " [" + formatted + "] REQUEST START !!!");
        byte[] response = invoker.sendAndReceive("SGWCX0810000001_TEST", jsonMessage.getBytes());
        System.out.println(
            Thread.currentThread().getName() + " [" + formatted + "] response : " + new String(response));
    }*/

    public void multiCall() throws JmwcException {
        MegawareInvoker megawareInvoker = new MegawareInvoker();
        ExecutorService executor = Executors.newFixedThreadPool(26);
        for (int i = 0; i < 30; i++) {
            executor.execute(new Request(megawareInvoker));
            try {
                Thread.sleep(500); // 1초 대기
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }
        executor.shutdown();
        try {
            // 최대 30초 동안 대기
            if (!executor.awaitTermination(180, TimeUnit.SECONDS)) {
                executor.shutdownNow(); // 강제 종료 시도
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        megawareInvoker.shutdown();
    }

    class Request implements Runnable {

        private final MegawareInvoker megawareInvoker;

        public Request(MegawareInvoker megawareInvoker) {
            this.megawareInvoker = megawareInvoker;
        }

        @Override
        public void run() {
            LocalDateTime now = LocalDateTime.now();
            String formatted = now.format(DateTimeFormatter.ofPattern("[HH:mm:ss.SSS]"));
            Random random = new Random();
            int randomInt = random.nextInt(9999);
            String jsonMessage = "{\n" +
                                 "    \"header\":\n" +
                                 "    {\n" +
                                 "        \"ifGlobalNo\": \"" + randomInt + "\",\n" +
                                 "        \"chnlSysCd\": \"" + formatted + "\",\n" +
                                 "        \"ifOrgCd\": \"SGW\",\n" +
                                 "        \"applCd\": \"CX08\",\n" +
                                 "        \"ifKindCd\": \"1000\",\n" +
                                 "        \"ifTxCd\": \"0001\",\n" +
                                 "        \"stfno\": \"8095321\",\n" +
                                 "        \"respCd\": \"\",\n" +
                                 "        \"respMsg\": \"\"\n" +
                                 "    },\n" +
                                 "    \"payload\":\n" +
                                 "    {\n" +
                                 "        \"JSONData\": \"{\\\"API_KEY\\\":\\\"ABC123\\\", \\\"API_ID\\\": \\\"1399\\\"}\"\n" +
                                 "    }\n" +
                                 "}";

            System.out.println(Thread.currentThread().getName() + " [" + formatted + "] REQUEST "+ randomInt + " START !!!");
            byte[] response = new byte[0];
            try {
                response = this.megawareInvoker.sendAndReceive("SGWCX0810000001_TEST", jsonMessage.getBytes());
            } catch (JmwcException e) {
                e.printStackTrace();
            }
            System.out.println(
                Thread.currentThread().getName() + " [" + formatted + "] RESPONSE : " + new String(response));
        }
    }
}
