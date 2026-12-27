package com.stackminds.odc_connect.model;

import java.util.regex.Pattern;

/** Forme unique des numéros : sans indicatif 226, pour qu'un numéro ne serve qu'à un compte. */
public final class PhoneNumbers {

    private static final Pattern COUNTRY_CODE = Pattern.compile("^(\\+|00)?226(?=[0-9]{8}$)");

    private PhoneNumbers() {
    }

    public static String normalize(String phone) {
        return phone == null ? null : COUNTRY_CODE.matcher(phone.trim()).replaceFirst("");
    }
}
