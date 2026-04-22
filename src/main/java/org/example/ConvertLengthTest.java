package org.example;

import java.util.Arrays;

public class ConvertLengthTest {

	static final double PX_PER_CENTIMETER = 37.795;

	public static void main(String[] args) {

		ConvertLengthTest convertLengthTest = new ConvertLengthTest();

		//가로위치, 세로위치, 가로너비, 세로높이
		convertLengthTest.printLength("dialog", 0, 0, 12.94, 7.75);
		convertLengthTest.printLength("header", 0, 0, 12.94, 0.83);

		convertLengthTest.printLength("explainIcon01", 3.81, 1.3, 0.61, 0.61);
		convertLengthTest.printLength("explainText01", 4.33, 1.31, 4.69, 0.64);

		convertLengthTest.printLength("rowLine01", 1, 2.25, 12, 2.25);
		convertLengthTest.printLength("rowLine02", 1, 3.45, 12, 3.45);
		convertLengthTest.printLength("rowLine03", 1, 5.05, 12, 5.05);
		convertLengthTest.printLength("rowLine04", 1, 6.25, 12, 6.25);
		convertLengthTest.printLength("rowRect01", 1, 2.25, 3.41, 4);

		convertLengthTest.printLength("radio01", 1.36, 2.74, 0.36, 0.36);
		convertLengthTest.printLength("radioText01", 1.76, 2.55, 1.58, 0.68);
		convertLengthTest.printLength("explainText01", 4.5, 2.34, 4.37, 1.03);

		convertLengthTest.printLength("radio02", 1.36, 4.05, 0.36, 0.36);
		convertLengthTest.printLength("radioText02", 1.76, 3.86, 1.58, 0.68);
		convertLengthTest.printLength("explainText02", 4.5, 3.54, 7.64, 1.41);

		convertLengthTest.printLength("radio03", 1.36, 5.45, 0.36, 0.36);
		convertLengthTest.printLength("radioText03", 1.76, 5.26, 7.75, 12.94);
		convertLengthTest.printLength("explainText03", 4.5, 5.12, 4.86, 1.03);

		convertLengthTest.printLength("xButton", 5.6, 6.71, 0.73, 0.73);
		convertLengthTest.printLength("goButton", 6.56, 6.71, 0.73, 0.73);







/*		double[] dialog = {0, 0, 13.2, 8.73};
		double[] header = {0, 0, 13.2, 0.86};

		double[] explainText01 = {0.93, 1.37, 11.32, 0.66};

		double[] rowLine01 = {1.02, 2.4, 11.22+1.02, 2.4};
		double[] rowLine02 = {1.02, 3.69, 11.22+1.02, 3.69};
		double[] rowLine03 = {1.02, 6.43, 11.22+1.02, 6.43};
		double[] rowRect01 = {1.02, 2.4, 3.05, 4.03};

		double[] otpText = {1.45, 2.62, 2.24, 0.79};
		double[] radio01 = {4.87, 2.86, 0.37, 0.37};
		double[] radioText01 = {5.39, 2.61, 1.4, 0.79};
		double[] radio02 = {7.86, 2.86, 0.37, 0.37};
		double[] radioText02 = {8.38, 2.63, 1.83, 0.79};

		double[] authText = {1.43, 4.14, 2.27, 0.79};
		double[] authInputBox = {4.87, 4.14, 3.5, 0.79};
		double[] authInputButton = {8.77, 4.14, 2.67, 0.79};
		double[] remainSecText = {4.62, 5.2, 7.29, 1.03};

		double[] commitButton = {4.18, 7.25, 1.77, 0.77};
		double[] cancelButton = {7.31, 7.25, 1.77, 0.77};


		System.out.println("dialog : " + Arrays.toString(convertLengthTest.convertLength(dialog)));
		System.out.println("header : " + Arrays.toString(convertLengthTest.convertLength(header)));

		System.out.println("explainText01 : " + Arrays.toString(convertLengthTest.convertLength(explainText01)));

		System.out.println("rowLine01 : " + Arrays.toString(convertLengthTest.convertLength(rowLine01)));
		System.out.println("rowLine02 : " + Arrays.toString(convertLengthTest.convertLength(rowLine02)));
		System.out.println("rowLine03 : " + Arrays.toString(convertLengthTest.convertLength(rowLine03)));
		System.out.println("rowRect01 : " + Arrays.toString(convertLengthTest.convertLength(rowRect01)));

		System.out.println("otpText : " + Arrays.toString(convertLengthTest.convertLength(otpText)));
		System.out.println("radio01 : " + Arrays.toString(convertLengthTest.convertLength(radio01)));
		System.out.println("radioText01 : " + Arrays.toString(convertLengthTest.convertLength(radioText01)));
		System.out.println("radio02 : " + Arrays.toString(convertLengthTest.convertLength(radio02)));
		System.out.println("radioText02 : " + Arrays.toString(convertLengthTest.convertLength(radioText02)));

		System.out.println("authText : " + Arrays.toString(convertLengthTest.convertLength(authText)));
		System.out.println("authInputBox : " + Arrays.toString(convertLengthTest.convertLength(authInputBox)));
		System.out.println("authInputButton : " + Arrays.toString(convertLengthTest.convertLength(authInputButton)));
		System.out.println("remainSecText : " + Arrays.toString(convertLengthTest.convertLength(remainSecText)));

		System.out.println("commitButton : " + Arrays.toString(convertLengthTest.convertLength(commitButton)));
		System.out.println("cancelButton : " + Arrays.toString(convertLengthTest.convertLength(cancelButton)));*/

	}

	private int[] convertLength(double[] rectInfo) {
		int[] convertedInfo = new int[rectInfo.length];

		for (int i = 0; i < rectInfo.length; i++) {
			double temp = rectInfo[i] * PX_PER_CENTIMETER;
			convertedInfo[i] = (int) Math.round(temp * 100) / 100;
		}
		return convertedInfo;
	}

	private void printLength(String name, double x, double y, double w, double h) {
		System.out.println(name + " : " + Arrays.toString(convertLength(new double[]{x, y, w, h})));
	}
}
