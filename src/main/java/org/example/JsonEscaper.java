package org.example;

public class JsonEscaper {
	public static String escapeForJson(String input) {
		// 역슬래시를 먼저 이스케이프 처리 (\\ → \\\\)
		input = input.replace("\\", "\\\\");

		// 따옴표를 이스케이프 처리 ( " → \\" )
		input = input.replace("\"", "\\\"");

		return input;
	}

	public static void main(String[] args) {
		String original = "{\"originMsg\": \"{\\\"person\\\": {\\\"name\\\":\\\"John\\\",\\\"age\\\":30,\\\"city\\\":\\\"New York\\\"}}\"}";
		String escaped = escapeForJson(original);

		System.out.println("Original: " + original);
		System.out.println("Escaped: " + escaped);
	}
}
