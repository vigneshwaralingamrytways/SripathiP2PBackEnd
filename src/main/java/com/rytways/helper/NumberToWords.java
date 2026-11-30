package com.rytways.helper;

public class NumberToWords {

	private static final String[] units = { "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
			"Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen",
			"Nineteen" };

	private static final String[] tens = { "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty",
			"Ninety" };

	/** MAIN METHOD: Converts Rupees + Paisa + adds "Only" */
	public static String convertAmount(double amount) {
		long rupees = (long) amount;
		int paisa = (int) Math.round((amount - rupees) * 100);

		String rupeeWords = convertToWords(rupees);

		String finalWords;
		if (paisa > 0) {
			String paisaWords = convertPaisa(paisa);
			finalWords = rupeeWords + " and " + paisaWords;
		} else {
			finalWords = rupeeWords;
		}

		return finalWords + " Only";
	}

	/** Convert only rupees */
	public static String convertToWords(long number) {
		if (number == 0)
			return "Zero Rupees";

		return convert(number).trim() + " Rupees";
	}

	/** Convert Paisa to words */
	public static String convertPaisa(int paisa) {
		return convert(paisa).trim() + " Paise";
	}

	/** INTERNAL number conversion logic */
	private static String convert(long number) {
		if (number < 20) {
			return units[(int) number];
		} else if (number < 100) {
			return tens[(int) number / 10] + " " + units[(int) number % 10];
		} else if (number < 1000) {
			return units[(int) number / 100] + " Hundred " + convert(number % 100);
		} else if (number < 100000) {
			return convert(number / 1000) + " Thousand " + convert(number % 1000);
		} else if (number < 10000000) {
			return convert(number / 100000) + " Lakh " + convert(number % 100000);
		} else {
			return convert(number / 10000000) + " Crore " + convert(number % 10000000);
		}
	}

	/** MAIN METHOD: USD amount to words */
	public static String convertUSD(long amount) {
		if (amount == 0) {
			return "Zero Only";
		}
		return convertForUsd(amount).trim() + " Only";
	}

	/** INTERNAL conversion logic (International system) */
	private static String convertForUsd(long number) {
		if (number < 20) {
			return units[(int) number];
		} else if (number < 100) {
			return tens[(int) number / 10] + " " + units[(int) number % 10];
		} else if (number < 1000) {
			return units[(int) number / 100] + " Hundred " + convert(number % 100);
		} else if (number < 1_000_000) {
			return convert(number / 1000) + " Thousand " + convert(number % 1000);
		} else if (number < 1_000_000_000) {
			return convert(number / 1_000_000) + " Million " + convert(number % 1_000_000);
		} else {
			return convert(number / 1_000_000_000) + " Billion " + convert(number % 1_000_000_000);
		}
	}

}
