package com.pank.loan_approval_service.util;

import java.time.LocalDate;

public class PersonalCodeUtil {
    public static void validate(String code) {
        if (code == null || !code.matches("\\d{11}")) {
            throw new IllegalArgumentException("Isikukood peab koosnema 11 numbrist.");
        }

        try {
            // LocalDate.of viskab ise vea, kui kuu on > 12 või päev vigane (nt 31. veebruar)
            getBirthDateFromPersonalCode(code);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error: date in personal code is invalid/vigane kuupäev.");
        }
    }

    public static LocalDate getBirthDateFromPersonalCode(String code) {
        if (code == null || code.length() != 11) {
            throw new IllegalArgumentException("Error: personal code is invalid/vigane isikukood.");
        }

        int genderDigit = Character.getNumericValue(code.charAt(0));
        int yearTwoDigits = Integer.parseInt(code.substring(1, 3));
        int month = Integer.parseInt(code.substring(3, 5));
        int day = Integer.parseInt(code.substring(5, 7));

        int yearPrefix;
        if (genderDigit == 1 || genderDigit == 2) yearPrefix = 1800;
        else if (genderDigit == 3 || genderDigit == 4) yearPrefix = 1900;
        else if (genderDigit == 5 || genderDigit == 6) yearPrefix = 2000;
        else if (genderDigit == 7 || genderDigit == 8) yearPrefix = 2100;
        else throw new IllegalArgumentException("Error: personal code is invalid/vigane isikukoodi esimene number");

        return LocalDate.of(yearPrefix + yearTwoDigits, month, day);
    }
}
