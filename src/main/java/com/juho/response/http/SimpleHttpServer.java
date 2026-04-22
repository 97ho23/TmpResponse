package com.juho.response.http;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.impl.bootstrap.HttpServer;
import org.apache.http.impl.bootstrap.ServerBootstrap;
import org.apache.http.message.BasicHttpEntityEnclosingRequest;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpRequestHandler;
import org.apache.http.protocol.HttpRequestHandlerMapper;

public class SimpleHttpServer {

	private static Logger logger = Logger.getLogger("SimpleHttpServer");

	public static void main(String[] args) throws Exception {
		ServerBootstrap serverBootstrap = ServerBootstrap.bootstrap()
				.setListenerPort(8888)
				.setHandlerMapper(new MyHandlerMapper());

		HttpServer server = serverBootstrap.create();
		server.start();
	}

	static class MyHandlerMapper implements HttpRequestHandlerMapper {

		// 요청 URI에 따라 적절한 핸들러를 반환합니다.
		@Override
		public HttpRequestHandler lookup(HttpRequest request) {
			String uri = request.getRequestLine().getUri();
			String[] parts = uri.split("\\?", 2); // '?'를 기준으로 문자열을 분할하며, 최대 2개의 요소로 분할합니다.
			String[] lastUris = parts[0].split("/");
			String result = lastUris[lastUris.length - 1]; // 첫 번째 요소를 선택합니다.
			logger.info("REQEUST INFO : [" + request.getRequestLine() + "]");
			logger.info("REQEUST URL : [" + uri + "]");

			StringBuilder reqHeaderLoggingBuilder = new StringBuilder();
			reqHeaderLoggingBuilder
					.append("============================ REQUEST HEADER Logging Start ============================")
					.append("\n");
			Header[] headers = request.getAllHeaders();
			if ((logger.isLoggable(Level.INFO))) {
				for (Header header : headers) {
					CharSequence key = header.getName();
					CharSequence value = header.getValue();
					reqHeaderLoggingBuilder.append("HEADER: ").append(key).append(" = ")
							.append(value)
							.append("\r\n");
				}
				reqHeaderLoggingBuilder
						.append("============================ REQUEST HEADER Logging End ============================");
				logger.info(reqHeaderLoggingBuilder.toString());
			}

			if (request instanceof BasicHttpEntityEnclosingRequest) {
				try (InputStream is = ((BasicHttpEntityEnclosingRequest) request).getEntity()
						.getContent()) {
					StringBuilder httpReqLoggingBuilder = new StringBuilder();
					httpReqLoggingBuilder
							.append("============================ REQUEST BODY Logging Start ============================")
							.append("\n");
					int byteData;
					while ((byteData = is.read()) != -1) {
						httpReqLoggingBuilder.append((char) byteData); // 데이터 출력
					}
					httpReqLoggingBuilder
							.append("\n")
							.append("============================ REQUEST BODY Logging End ============================");
					logger.info(httpReqLoggingBuilder.toString());
				} catch (Exception e) {
					e.printStackTrace();
				}
			}

			switch (result) {
				case "smssend":     // SMS 사용자 인증 테스트
					return new SmsSendHandler();
				case "appsend":     // APP 사용자 인증 테스트
					return new AppSendHandler();
				case "construct":     // Fxd 메시지 테스트
					return new ConstructHandler();
				case "channel":     // Construct 메시지 테스트
					return new ChannelFxdHandler();
				case "soap":     // Construct 메시지 테스트
					return new SoapSendHandler();
				case "json":     // json 메시지 테스트
					return new JsonHandler();
				case "keyapi":     // json 메시지 테스트
					return new KeyApiHandler();
				case "mac":     // json 메시지 테스트
					return new MacHandler();
				case "seqtest":     // json 메시지 테스트
					return new SeqHandler();
				case "mothlyFile":     // json 메시지 테스트
					return new MothlyFileHandler();
				case "xml":     // json 메시지 테스트
					return new XmlHandler();
				case "slt":     // json 메시지 테스트
					return new SLTHandler();
				case "inter901.asp":     // 과기공 금호리조트 테스트
					return new SLTHandler();
				case "sema":     // 과기공 금호리조트 테스트
					return new JsonHandler();
				case "sematoken":     // 과기공 금호리조트 테스트
					return new SemaTokenHandler();
				case "semaPds":     // 과기공 PDS 테스트
					return new SemaPdsHandler();
				case "saptest":     // 한화손보 SAP 테스트
					return new SapHandler();
				case "umstest01":     // 한화손보 SAP 테스트
					return new HwgiUmsHandler();
				default:     // 로그인 테스트
					return new DefaultHandler();
			}
		}

		static class SmsSendHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
//				logger.info("REQUEST MESSAGE : ["	+ httpRequestToString(request) + "]");
				// "/otpsend"에 대한 처리 로직
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정
				response.setHeader("Custom-Header", "CustomValue"); // 사용자 정의 헤더 설정
				response.setHeader("Set-Cookie", "Set-Cookie"); // 사용자 정의 헤더 설정
				String reqStr = "{\"header\":{\"pfmAnswBasc\":\"pfmAnswBasc\"},\"payload\":{\"payload\":{\"inqAutno\":\"123456\",\"anscd\":\"true\"}}}"; // 성공 테스트

				HttpEntity entity = new ByteArrayEntity(reqStr.getBytes("UTF-8"));
				response.setEntity(entity);
			}
		}

		static class AppSendHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
//				logger.info("REQUEST MESSAGE : ["	+ httpRequestToString(request) + "]");
				// "/otpsend"에 대한 처리 로직
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/xml; charset=UTF-8");  // 예시: Content-Type 헤더 설정
				response.setHeader("Custom-Header", "CustomValue"); // 사용자 정의 헤더 설정
				response.setHeader("Set-Cookie", "Set-Cookie"); // 사용자 정의 헤더 설정
				String resStr = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
						+ "<epMsn cmd=\"alarm\" updateversion=\"2.0\">\n"
						+ "\t<contents kind=\"linkMemo\">\n"
						+ "\t\t<title lang=\"ko\"><![CDATA[알람]]></title>\n"
						+ "\t\t<title lang=\"두\"><![CDATA[Alert]]></title>\n"
						+ "\t\t<sender>\n"
						+ "\t\t\t<id><![CDATA[hwgiadmin]]></id>\n"
						+ "\t\t\t<name><![CDATA[그룹웨어운영자]]></name>\n"
						+ "\t\t\t<companyId><![CDATA[201]]></companyId>\n"
						+ "\t\t\t<companyName><![CDATA[한화손해보험]]></companyName>\n"
						+ "\t\t</sender>\n"
						+ "\t\t<receiver idType=\"user\">6013507</receiver>\n"
						+ "\t\t<sendTime>2024-04-09 10:50:38</sendTime>\n"
						+ "\t\t<body>W+uplOqwgOybqOyWtF0g7IKs7Jqp7J6QIOyduOymneuyiO2YuCA6IDEyMzQ1Ng==</body>\n"
						+ "\t</contents>\n"
						+ "</epMsn>"; // 성공 테스트

/*				String resStr = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
						+ "<epMsn cmd=\"alarm\" updateversion=\"2.0\">\n"
						+ "\t<message>FAILED</message>\n"
						+ "</epMsn>"; // 실패 테스트*/

				HttpEntity entity = new ByteArrayEntity(resStr.getBytes("UTF-8"));
				response.setEntity(entity);
			}
		}

		static class ChannelFxdHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
//				logger.info("REQUEST MESSAGE : ["	+ httpRequestToString(request) + "]");
				// "/channel"에 대한 처리 로직
				// GAGSERV010010000_INT
				response.setStatusCode(200);
				String reqStr = "01  10000       0000003044                                       20240205155306                      10.1.131.102                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        1302056                     UA20240205                                                                                                                                                                                                                                                                         1302128   112        0246      3056      11                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     13021281302128109                                            000000000000000000000000                                                                                            RA2024020000403    001                                                                000000000000000                 0000                                                                                                                                     000000000000000000000000000000000000000000000                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           0     0                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      ";

				HttpEntity entity = new ByteArrayEntity(reqStr.getBytes("UTF-8"));
				response.setEntity(entity);
			}
		}

		static class ConstructHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
				// 랜덤으로 에러 발생
				/*Random random = new Random();
				int randomInt = random.nextInt(3);
				if (randomInt % 3 == 0) {
					response.setStatusCode(500);
				} else {
					response.setStatusCode(200);
				}*/

				response.setStatusCode(200);
				response.addHeader("Set-Cookie", "Domain=Domain01; cookie1=value1; Initech=Initech01; Expires=Wed, 21 Oct 2015 07:28:00 GMT");
				response.setHeader("Content-Type", "application/json; charset=EUC-KR");
				response.addHeader("Set-Cookie", "Initech=Initech02; Domain=Domain02; eam=eam1; Path=/; Secure");

				// String resStr = "{\"header\":{\"header01\":\"aaa\",\"header02\":\"bbb\"},\"body\":{\"header\":{\"bodyHeader01\":\"aaa\",\"bodyHeader02\":\"bbb\"},\"body\":{\"field01\":[null,null,null,null,null,null,\"첫번째\",null,null],\"field02\":[null,null,null,null,null,null,\"두번째\",null,null],\"field03\":[11111,22222,33333,44444,null,null,77777,88888,99999]}}}"; // 채널 JSON

				String resStr = "{\n" +
								"    \"Common\" : {\n" +
								"      \"value1\" : \"응답1\",\n" +
								"      \"value2\" : \"응답2\",\n" +
								"      \"value3\" : \"응답3\"\n" +
								"    },\n" +
								"    \"value4\" : true,\n" +
								"    \"value5\" : \"false\",\n" +
								"    \"array\" : [ {\n" +
								"      \"value6\" : \"\"\n" +
								"    } ]\n" +
								"}";
//				HttpEntity entity = new ByteArrayEntity(resStr.getBytes("UTF-8"));
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes("EUC-KR"));

				response.setEntity(entity);
			}
		}

		static class SoapSendHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
//				logger.info("REQUEST MESSAGE : ["	+ httpRequestToString(request) + "]");
				// "/otpsend"에 대한 처리 로직
				response.setStatusCode(200);
				response.setHeader("Content-Type", "text/xml;charset=UTF-8");  // 예시: Content-Type 헤더 설정
//				response.setHeader("Content-Type", "text/xml;charset=UTF-8");
//				response.setHeader("Keep-Alive", "timeout=60"); // 사용자 정의 헤더 설정
//				response.setHeader("Connection", "keep-alive"); // 사용자 정의 헤더 설정
				String resStr = "<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:faul=\"urn:megaware:/mediate/megaware/COMMON/FAULT_TEST_01/FAULT_TEST_01.wsdl\">\n"
						+ "   <soapenv:Header/>\n"
						+ "   <soapenv:Body>\n"
						+ "      <soapenv:root>\n"
						+ "         <id><![CDATA[<?xml version='1.0' encoding='euc-kr'?><LTIS><COMMON name='ComModel'></COMMON><CONTENT><DATA name='ThrSInfo'><FILE_NAME>GE140909</FILE_NAME><FILE_SIZE>2400</FILE_SIZE><AP_MESSAGE_CODE>CM_TAX_45_340</AP_MESSAGE_CODE></DATA></CONTENT></LTIS>]]></id>\n"
						+ "         <name>222</name>\n"
						+ "      </soapenv:root>\n"
						+ "   </soapenv:Body>\n"
						+ "</soapenv:Envelope>"; // 성공 테스트

/*				String resStr = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
						+ "<epMsn cmd=\"alarm\" updateversion=\"2.0\">\n"
						+ "\t<message>FAILED</message>\n"
						+ "</epMsn>"; // 실패 테스트*/

				HttpEntity entity = new ByteArrayEntity(resStr.getBytes("UTF-8"));
				response.setEntity(entity);
			}
		}

		static class JsonHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				// 에러 테스트
/*				Random random = new Random();
				int randomInt = random.nextInt(10);
				try {
					if (randomInt % 2 == 0) {
						Thread.sleep(20000);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt(); // 인터럽트 상태 복원
					throw new IOException("Thread interrupted", e);
				}*/
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정
/*				response.setHeader("Custom-Header", "CustomValue"); // 사용자 정의 헤더 설정
				response.setHeader("Set-Cookie", "Set-Cookie"); // 사용자 정의 헤더 설정*/

				String resStr = "{\n" +
								"    \"COMMHD\": {\n" +
								"        \"msgDemandTmstmp\": \"20260406164202999\",\n" +
								"        \"guid\": \"18774cde-318c-11f1-9a12-4a1d4a882fd1\",\n" +
								"        \"instCd\": \"101\",\n" +
								"        \"srvcCd\": null,\n" +
								"        \"intrnlExtrnlMsgDscd\": \"02\",\n" +
								"        \"lngCd\": \"KSC5601\",\n" +
								"        \"staffId\": \"EAI\",\n" +
								"        \"app\": null,\n" +
								"        \"svc\": null,\n" +
								"        \"oper\": null\n" +
								"    },\n" +
								"    \"DATA\": {\n" +
								"        \"rspnsCode\": \"100\",\n" +
								"        \"rspnsMssage\": \"정상 처리되었습니다.\",\n" +
								"        \"encData\": \"XsSQcolerklyjkqlqwlkqwekqwe=\"\n" +
								"    }\n" +
								"}"; // 과기공 공마데 테스트
				
				// String resStr = "{\"payload\":[{\"ntncd\":\"09\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"15\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"19\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"32\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"33\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"38\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"51\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"52\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"53\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"56\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"57\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"58\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"62\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"67\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"71\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"77\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"82\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"83\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"86\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"87\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"A4\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"A9\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"B2\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"G8\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"L1\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"N1\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"O9\",\"dlRjNtnYn\":\"Y\"},{\"ntncd\":\"Q2\",\"dlRjNtnYn\":\"Y\"}]}"; // 성공 테스트

/*				String resStr = "{\n" +
								"    \"Common\" : {\n" +
								"      \"value1\" : \"1111\",\n" +
								"      \"2번항목\" : \"2222\",\n" +
								"      \"value3\" : \"3333\"\n" +
								"    },\n" +
								"    \"value4\" : true,\n" +
								"    \"value5\" : \"false\",\n" +
								"    \"array\" : [ {\n" +
								"      \"value6\" : \"\"\n" +
								"    } ]\n" +
								"}";*/

/*				String resStr = "{\n" +
								"  \"payload\" : {\n" +
								"    \"Common\" : {\n" +
								"      \"value1\" : \"응답1\",\n" +
								"      \"value2\" : \"응답2\",\n" +
								"      \"value3\" : \"응답3\"\n" +
								"    },\n" +
								"    \"value4\" : true,\n" +
								"    \"value5\" : \"false\",\n" +
								"    \"array\" : [ {\n" +
								"      \"value6\" : \"\"\n" +
								"    } ]\n" +
								"  }\n" +
								"}";*/

/*				String resStr = "{\n" +
								"    \"1번Common\" : {\n" +
								"      \"value1\" : \"1111\",\n" +
								"      \"2번항목\" : \"2222\",\n" +
								"      \"3번항목\" : \"3333\"\n" +
								"    },\n" +
								"    \"value4\": true,\n" +
								"    \"value5\": {\n" +
								"        \"array\": [\n" +
								"            {\n" +
								"                \"value6\": \"6666\"\n" +
								"            }\n" +
								"        ]\n" +
								"    }\n" +
								"}";*/
				/*String resStr = "{\n" +
								"    \"header\": {\n" +
								"        \"pfmAgycd\": \"pfmAgycd\",\n" +
								"        \"pfmAnswBasc\": \"pfmAnswBasc\",\n" +
								"        \"pfmAnswCode\": \"pfmAnswCode\",\n" +
								"        \"pfmAnswDtal\": \"pfmAnswDtal\",\n" +
								"        \"pfmAnswLogcd\": \"pfmAnswLogcd\",\n" +
								"        \"pfmAnswTitle\": \"pfmAnswTitle\",\n" +
								"        \"pfmChnlType\": \"pfmChnlType\",\n" +
								"        \"pfmClntIp\": \"pfmClntIp\",\n" +
								"        \"pfmCrntOrgcd\": \"pfmCrntOrgcd\",\n" +
								"        \"pfmEnvrFlag\": \"pfmEnvrFlag\",\n" +
								"        \"pfmFiller\": \"pfmFiller\",\n" +
								"        \"pfmFnCd\": \"pfmFnCd\",\n" +
								"        \"pfmGlobalNo\": \"pfmGlobalNo\",\n" +
								"        \"pfmNxtPprOrgcd\": \"pfmNxtPprOrgcd\",\n" +
								"        \"pfmPprOrgcd\": \"pfmPprOrgcd\",\n" +
								"        \"pfmScrno\": \"pfmScrno\",\n" +
								"        \"pfmStfno\": \"pfmStfno\",\n" +
								"        \"pfmTermnNo\": \"pfmTermnNo\",\n" +
								"        \"pfmTermnPstn\": \"pfmTermnPstn\",\n" +
								"        \"pfmTrDate\": \"pfmTrDate\",\n" +
								"        \"pfmTrFlag\": \"pfmTrFlag\",\n" +
								"        \"pfmTrTime\": \"pfmTrTime\",\n" +
								"        \"pfmTxCode\": \"pfmTxCode\"\n" +
								"    },\n" +
								"    \"payload\": {\n" +
								"        \"carnm\": \"carnm\",\n" +
								"        \"carno\": \"carno\",\n" +
								"        \"inqCarno\": \"inqCarno\",\n" +
								"        \"inqCtmDscno\": \"inqCtmDscno\"\n" +
								"    }\n" +
								"}";*/

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class KeyApiHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
				// "/keyapi"에 대한 처리 로직
				response.setStatusCode(200);
				response.setHeader("Content-Type", "text/xml; charset=UTF-8");  // 예시: Content-Type 헤더 설정
				response.setHeader("Custom-Header", "CustomValue"); // 사용자 정의 헤더 설정
				response.setHeader("Set-Cookie", "Set-Cookie"); // 사용자 정의 헤더 설정
				String reqStr = "<ResponseMessage>\n"
						+ "\t<ResponseHeader>\n"
						+ "\t\t<ProtocolVersion>\n"
						+ "\t\t\t<ProtocolVersionMajor type=\"Integer\" value=\"3\"/>\n"
						+ "\t\t\t<ProtocolVersionMinor type=\"Integer\" value=\"0\"/>\n"
						+ "\t\t</ProtocolVersion>\n"
						+ "\t\t<TimeStamp type=\"DateTime\" value=\"2024-08-27T08:56:50+00:00\"/>\n"
						+ "\t\t<ServerCorrelationValue type=\"TextString\" value=\"66cd94d2-c7dc-7de8-53ab-a5b900000000\"/>\n"
						+ "\t</ResponseHeader>\n"
						+ "\t<BatchItem>\n"
						+ "\t\t<Operation type=\"Enumeration\" value=\"Get\"/>\n"
						+ "\t\t<ResultStatus type=\"Enumeration\" value=\"Success\"/>\n"
						+ "\t\t<ResponsePayload>\n"
						+ "\t\t\t<ObjectType type=\"Enumeration\" value=\"SymmetricKey\"/>\n"
						+ "\t\t\t<UniqueIdentifier type=\"Identifier\" value=\"66cd7da8-c7dc-7de8-53ab-a56700000000\"/>\n"
						+ "\t\t\t<SymmetricKey>\n"
						+ "\t\t\t\t<KeyBlock>\n"
						+ "\t\t\t\t\t<KeyFormatType type=\"Enumeration\" value=\"Raw\"/>\n"
						+ "\t\t\t\t\t<KeyValue>\n"
						+ "\t\t\t\t\t\t<KeyMaterial type=\"ByteString\" value=\"2175aa3a7e784d1bbf5b726b4a6d415a5c3013f616eb1915\"/>\n"
						+ "\t\t\t\t\t</KeyValue>\n"
						+ "\t\t\t\t\t<CryptographicAlgorithm type=\"Enumeration\" value=\"AES\"/>\n"
						+ "\t\t\t\t\t<CryptographicLength type=\"Integer\" value=\"192\"/>\n"
						+ "\t\t\t\t</KeyBlock>\n"
						+ "\t\t\t</SymmetricKey>\n"
						+ "\t\t</ResponsePayload>\n"
						+ "\t</BatchItem>\n"
						+ "</ResponseMessage>"; // 암호화 키 연동 GET 메서드 테스트

				HttpEntity entity = new ByteArrayEntity(reqStr.getBytes("UTF-8"));
				response.setEntity(entity);
			}
		}

		static class MacHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정

				String resStr = "{\"res_cd\":200,\"res_msg\":\"SUCCESS\",\"res_tm\":20250702070002}";

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class SeqHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정

				String resStr = "{\n" +
								"  \"seq02\" : \"999\",\n" +
								"  \"trim02\" : \" trimTestRes \"\n" +
								"}";

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class MothlyFileHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정

				String resStr = "{\"header\":{\"ifGlobalNo\":\"20260113152007804KFTBi22340708\",\"chnlSysCd\":\"BAT\",\"ifOrgCd\":\"KFT\",\"applCd\":\"Bi22\",\"ifKindCd\":\"BAT\",\"ifTxCd\":\"AA1010\",\"stfno\":\"9999999\",\"respCd\":\"\",\"respMsg\":\"\"},\"payload\":{\"header\":{\"apiTrxNo\":\"00000004540113152019\",\"apiTrxDtm\":\"20260113152019300\"},\"payload\":{\"rspCode\":\"A0000\",\"rspMessage\":\"정상 완료\"}}}";

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class XmlHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				response.setStatusCode(200);
				response.setHeader("Content-Type", "text/xml;charset=EUC-KR");  // 예시: Content-Type 헤더 설정

				/*String resStr = "<?xml version=\"1.0\" encoding=\"EUC-KR\"?>" +
								"<root>\n" +
								"  <header>\n" +
								"    <tlmSpecd></tlmSpecd>\n" +
								"    <txCode></txCode>\n" +
								"    <tlmLngth></tlmLngth>\n" +
								"    <globalNo></globalNo>\n" +
								"    <trsOrgcd></trsOrgcd>\n" +
								"    <rcvOrgcd></rcvOrgcd>\n" +
								"    <trFlag></trFlag>\n" +
								"    <trsDthms></trsDthms>\n" +
								"    <rcvDthms></rcvDthms>\n" +
								"    <clntIp></clntIp>\n" +
								"    <termnNo></termnNo>\n" +
								"    <termnPstn></termnPstn>\n" +
								"    <answCode></answCode>\n" +
								"    <answBasc></answBasc>\n" +
								"    <answDtal></answDtal>\n" +
								"    <stfno></stfno>\n" +
								"    <scrno></scrno>\n" +
								"    <crntOrgcd></crntOrgcd>\n" +
								"    <pprOrgcd></pprOrgcd>\n" +
								"    <nxPprOrgcd></nxPprOrgcd>\n" +
								"    <agncy></agncy>\n" +
								"    <fnCd></fnCd>\n" +
								"    <lginDt></lginDt>\n" +
								"    <lginHms></lginHms>\n" +
								"    <authCookie></authCookie>\n" +
								"  </header>\n" +
								"  <payload>\n" +
								"    <usrId></usrId>\n" +
								"    <usrScrno></usrScrno>\n" +
								"    <array01cnt></array01cnt>\n" +
								"    <array01>\n" +
								"      <arrayName>arrayName01</arrayName>\n" +
								"      <arrayAmt>arrayAmt01</arrayAmt>\n" +
								"    </array01>\n" +
								"  </payload>\n" +
								"</root>";
*/

				String resStr = "<?xml version=\"1.0\" encoding=\"EUC-KR\"?>\n" +
								"<submitApprovalResponse>\n" +
								"\t<submitApprovalReturn>success</submitApprovalReturn>\n" +
								"</submitApprovalResponse>";
				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class SLTHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				// 에러 테스트
/*				Random random = new Random();
				int randomInt = random.nextInt(10);
				try {
					if (randomInt % 2 == 0) {
						Thread.sleep(20000);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt(); // 인터럽트 상태 복원
					throw new IOException("Thread interrupted", e);
				}*/
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정
/*				response.setHeader("Custom-Header", "CustomValue"); // 사용자 정의 헤더 설정
				response.setHeader("Set-Cookie", "Set-Cookie"); // 사용자 정의 헤더 설정*/

				Path path = Paths.get(".//input//test_payload.txt"); // 실제 파일 경로로 수정
				String resStr = Files.readString(path);

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class SemaTokenHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				// 에러 테스트
/*				Random random = new Random();
				int randomInt = random.nextInt(10);
				try {
					if (randomInt % 2 == 0) {
						Thread.sleep(20000);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt(); // 인터럽트 상태 복원
					throw new IOException("Thread interrupted", e);
				}*/
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정
				// response.setHeader("apiUtlinsttTrnsmisNo", "YYYYMMDDHH24MISSSabcdefgh"); // 사용자 정의 헤더 설정
				// response.setHeader("Set-Cookie", "Set-Cookie"); // 사용자 정의 헤더 설정

				String resStr = "{\n" +
								"    \"rspnsCode\": \"100\",\n" +
								"    \"rspnsMssage\": \"정상 처리되었습니다.\",\n" +
								"    \"encData\": \"XsSQcolerklyjkqlqwlkqwekqwe=\"\n" +
								"}"; // 과기공 공마데 테스트

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class HwgiUmsHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				// 에러 테스트
/*				Random random = new Random();
				int randomInt = random.nextInt(10);
				try {
					if (randomInt % 2 == 0) {
						Thread.sleep(20000);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt(); // 인터럽트 상태 복원
					throw new IOException("Thread interrupted", e);
				}*/
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정

				String resStr = "{\n" +
								"\n" +
								"  \"data\" : \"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\",\n" +
								"\n" +
								"  \"success\" : true\n" +
								"\n" +
								"}"; // 과기공 공마데 테스트

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}

		static class SemaPdsHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				// 에러 테스트
/*				Random random = new Random();
				int randomInt = random.nextInt(10);
				try {
					if (randomInt % 2 == 0) {
						Thread.sleep(20000);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt(); // 인터럽트 상태 복원
					throw new IOException("Thread interrupted", e);
				}*/
				response.setStatusCode(200);
				response.setHeader("Content-Type", "application/json; charset=UTF-8");  // 예시: Content-Type 헤더 설정

				String resStr = "{\n" +
								"\n" +
								"  \"data\" : \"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\",\n" +
								"\n" +
								"  \"success\" : true\n" +
								"\n" +
								"}"; // 과기공 공마데 테스트

				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}


		static class SapHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
				throws HttpException, IOException {

				response.setStatusCode(500);
				response.setHeader("Content-Type", "application/soap+xml;charset=UTF-8");

				String resStr = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"><soapenv:Body><soapenv:Fault><faultcode>soapenv:Server.generalException</faultcode><faultstring>&#xC0C1;&#xC2E0;&#xB41C; &#xACB0;&#xC7AC;&#xAC00; &#xC5C6;&#xC2B5;&#xB2C8;&#xB2E4;. (systemId:201SAP001, misDocId:201SAPEL202404110000000000032921); nested exception is: \n" +
								"\tjava.lang.Exception</faultstring><detail><ns1:fault xmlns:ns1=\"http://axisws.approval.ss.branch.neo.hanwha\"><ns2:exceptionMessage xmlns:ns2=\"http://vo.common.ss.branch.neo.hanwha\">&#xC0C1;&#xC2E0;&#xB41C; &#xACB0;&#xC7AC;&#xAC00; &#xC5C6;&#xC2B5;&#xB2C8;&#xB2E4;. (systemId:201SAP001, misDocId:201SAPEL202404110000000000032921)</ns2:exceptionMessage></ns1:fault><ns3:hostname xmlns:ns3=\"http://xml.apache.org/axis/\">THGI-DEV02T</ns3:hostname></detail></soapenv:Fault></soapenv:Body></soapenv:Envelope>";
				System.out.println("Processing on thread: " + Thread.currentThread().getName());
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes(StandardCharsets.UTF_8));
				response.setEntity(entity);
			}
		}


		static class DefaultHandler implements HttpRequestHandler {

			@Override
			public void handle(HttpRequest request, HttpResponse response, HttpContext context)
					throws HttpException, IOException {
				// Random 객체 생성
				Random random = new Random();

				// 0부터 99 사이의 랜덤한 정수 생성
				int randomInt = random.nextInt(3);

				// 기본적인 처리 로직
				if (randomInt % 3 == 0) {
					response.setStatusCode(500);
				} else {
					response.setStatusCode(200);
				}

//				response.setStatusCode(200);
// 				response.setStatusCode(400);
				response.addHeader("Set-Cookie", "Domain=Domain01; cookie1=value1; Initech=Initech01; Expires=Wed, 21 Oct 2015 07:28:00 GMT");
				response.setHeader("Content-Type", "application/json; charset=EUC-KR");
				response.addHeader("Set-Cookie", "Initech=Initech02; Domain=Domain02; eam=eam1; Path=/; Secure");

				// String path = "input/현대차500에러응답.txt";
				// String resStr = new String(Files.readAllBytes(Paths.get(path)), "UTF-8");
				String resStr =	"{\"header\":{\"answCode\":\"9999\"},\"payload\":{\"usrId\":\"메르세데스벤츠\",\"usrScrno\":\"" + randomInt + "\"}}"; // 채널 JSON
				// String resStr = "{\"header\":{\"pfmAnswBasc\":\"pfmAnswBasc\"},\"payload\":{\"payload\":{\"usrId\":\"메르세데스벤츠\",\"usrScrno\":\"" + randomInt + "\"}}}"; // HTTP_FXD_TEST_02
//				String resStr = "{\"header\":{\"pfmAnswBasc\":\"pfmAnswBasc\"},\"payload\":{\"payload\":{\"usrId\":\"메르세데스벤츠\001A\",\"usrScrno\":\"10\"}}}"; // 컨트롤 캐릭터 테스트
//				String resStr = "{\"header\":{\"pfmAnswBasc\":\"pfmAnswBasc\"},\"payload\":{\"payload\":{\"pwdErrCnt\":\"0\",\"anscd\":\"1\"}}}"; // 로그인 테스트
//				String resStr = "{\"header\":{\"pfmAnswBasc\":\"pfmAnswBasc\"}}"; // 로그인 에러 테스트

				System.out.println("RESPONSE : " + resStr);
				HttpEntity entity = new ByteArrayEntity(resStr.getBytes("UTF-8"));
// 				HttpEntity entity = new ByteArrayEntity(resStr.getBytes("EUC-KR"));

				response.setEntity(entity);
			}
		}
	}
}
