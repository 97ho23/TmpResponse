package org.example;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CtrCharTest {


	public static void main(String[] args) {
		String input = "This is a \\u0003 control \\u0007 character \\u0008 test. \\u000D";
		String regex = "(?!\\\\u000[9AD])\\\\u00[0-1][0-F]";
//		String regex = "[\\u0000-\\u0008\\u000C-\\u000B\\u000E-\\u001F]";

		Pattern pattern = Pattern.compile(regex);
		Matcher matcher = pattern.matcher(input);

		while (matcher.find()) {
			System.out.println("컨트롤 캐릭터: " + matcher.group());
		}
	}

}



