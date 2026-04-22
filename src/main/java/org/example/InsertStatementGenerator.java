package org.example;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class InsertStatementGenerator {
	public static void main(String[] args) throws IOException {
		int recordCount = 1000; // 생성할 레코드 수
		String tableName = "VW_USER_SYNC_TODAY";
		String fileName = "insert_statements.sql"; // 결과 파일 이름

		// 난수 생성 및 중복 방지
		Random random = new Random();
		Set<String> uniqueIds = new HashSet<>();

		// 오늘 날짜 생성
		String today = new SimpleDateFormat("yyyyMMdd").format(new Date());

		// 샘플 이름 목록 (한글 3글자)
		String[] names = {"이동국", "이천수", "박지성", "홍명보", "황선홍", "송중국", "차두리", "김남일", "이운재"};

		try (FileWriter writer = new FileWriter(fileName)) {
			for (int i = 0; i < recordCount; i++) {
				// 7자리 난수 생성
				String userId;
				do {
					userId = String.format("%07d", random.nextInt(10000000)); // 7자리 난수
				} while (!uniqueIds.add(userId)); // 중복 방지

				// 이름 랜덤 선택
				String name = names[random.nextInt(names.length)];

				// WORKTYPE 값 선택
				String workType = random.nextBoolean() ? "X" : "D";

				// INSERT 문 생성
				String insertStatement = String.format(
						"INSERT INTO %s VALUES ('%s', '%s', '%s', '%s');",
						tableName, userId, name, today, workType
				);

				// 파일에 쓰기
				System.out.println(insertStatement);
			}
		}

	}
}
