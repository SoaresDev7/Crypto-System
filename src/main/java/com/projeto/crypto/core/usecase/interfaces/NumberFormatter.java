package com.projeto.crypto.core.usecase.interfaces;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class NumberFormatter {

    public static String formatCurrency(Object value) {
        DecimalFormat df = new DecimalFormat("#,##0.00", new DecimalFormatSymbols(new Locale("pt", "BR")));
        return df.format(value);
    }

    public static String formatCrypto(Object value) {
        DecimalFormat df = new DecimalFormat("0.########");
        return df.format(value);
    }
}
