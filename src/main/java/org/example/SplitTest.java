package org.example;

import java.net.URI;
import java.net.URISyntaxException;

public class SplitTest {

	public static void main(String[] args) {

/*		String originUrl = "http://192.168.0.1:8080/hwgi/ivrt003";
//		String originUrl = "http://192.168.0.1:8080/ivr";
//		String originUrl = "http://example.com/ivr?param1=value1&param2=value2";

		originUrl = originUrl.

		String[] uri = originUrl.split("/");
		String lastUri = "";
		if (uri.length > 0) {
			lastUri = uri[uri.length - 1].split("\\?")[0].toUpperCase().trim();
		}

		System.out.println(lastUri);*/


/*		String uri = "http://192.168.0.1/hwgi/ivrt003"; // 포트 번호가 생략된 예시

		// ':' 다음으로 오는 첫 번째 '/'의 인덱스 찾기
		int colonIndex = uri.indexOf(':');
		int firstSlashIndex = uri.indexOf('/', colonIndex);

		// 해당 인덱스부터 끝까지의 부분 추출
		String extractedURI = uri.substring(firstSlashIndex);

		// 추출된 URI 출력
		System.out.println("추출된 URI: " + extractedURI);*/

		String[] urls = {
				"http://example.com/page?param1=value1&param2=value2",
				"http://192.168.0.1:8080/hwgi/ivrt003",
				"http://192.168.0.1:8080/hwgi/ivrt0031",
				"http://192.168.0.1:8080/ivr",
				"http://192.168.0.1:8080"
		};

		for (String url : urls) {
			try {
				URI uri = new URI(url);
//				String pathAndQuery = uri.getPath() + (uri.getQuery() != null ? "?" + uri.getQuery() : "");
//				System.out.println("추출된 URI + Query: " + pathAndQuery);

				String pathAndQuery = uri.getPath();
				System.out.println("추출된 URI: " + pathAndQuery);
				// URI가 '/hwgi'로 시작하고, 마지막 '/' 뒤의 값이 7자리 이상인지 확인
				if (pathAndQuery.startsWith("/hwgi/") && pathAndQuery.substring(pathAndQuery.lastIndexOf('/') + 1).length() == 7) {
					System.out.println("조건에 부합하는 URI입니다.");
				} else {
					System.out.println("조건에 부합하지 않는 URI입니다.");
				}
			} catch (URISyntaxException e) {
				System.err.println("유효하지 않은 URI입니다: " + url);
			}
		}
	}

}
