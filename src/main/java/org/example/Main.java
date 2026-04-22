package org.example;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

// Shift을(를) 두 번 눌러 전체 검색 대화상자를 열고 'show whitespaces'를 입력한 다음,
// Enter를 누르세요. 그러면 코드 내에서 공백 문자를 확인할 수 있습니다.
public class Main {

	public static void main(String[] args) {
//		System.out.println(new String(Base64.getEncoder().encode("[메가웨어] 사용자 인증번호 : 123456".getBytes())));
//		System.out.println(new String(Base64.getDecoder().decode("ew0KICAiaGVhZGVyIiA6IHsNCiAgICAicGZtVHhDb2RlIiA6ICJ0YW5zQ29tQTEwMyIsDQogICAgInBmbUNobmxUeXBlIiA6ICJNV0kiLA0KICAgICJwZm1TdGZubyIgOiAiNjAxMzUwNyIsDQogICAgInBmbVRyRGF0ZSIgOiAiMjAyNDA0MTIiLA0KICAgICJwZm1UclRpbWUiIDogIjI4MTIxNTMxIiwNCiAgICAicGZtQ2xudElwIiA6ICIxOTIuMTY4LjExLjQ5IiwNCiAgICAicGZtRm5DZCIgOiAiUkEiDQogIH0sDQogICJwYXlsb2FkIiA6IHsNCiAgICAiaGVhZGVyIiA6ew0KICAgIH0sDQogICAgInBheWxvYWQiIDogew0KICAgICAgInVzZXJJZCIgOiAiNjAxMzUwNyIsDQogICAgICAidXNlclNjcm5vIiA6ICI0Ig0KICAgIH0NCiAgfQ0KfQ==".getBytes())));

		Date curDate = new Date(System.currentTimeMillis());
		int expireDays = 60;


		Main main = new Main();
		Date dropDate = main.addDays(curDate, -(expireDays) + 1);
		String dropDateStr = main.getDateFormat(dropDate, "yyyyMMdd");
		System.out.println("ALTER TABLE instance_attach_msg DROP PARTITION PT_INST_ATA_MSG_" + dropDateStr);
	}

	public Date addDays(Date date, int amount) {
		return add(date, 5, amount);
	}

	private Date add(Date date, int calendarField, int amount) {
		Calendar c = Calendar.getInstance();
		c.setTime(date);
		c.add(calendarField, amount);
		return c.getTime();
	}
	public String getDateFormat(Date date, String type) {
		if (date == null)
			return "null";
		SimpleDateFormat format = new SimpleDateFormat(type);
		return format.format(date);
	}
}