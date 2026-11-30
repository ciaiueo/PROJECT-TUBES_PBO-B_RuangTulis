package com.atkstore.util;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilitas pemformatan mata uang Rupiah, tanggal, dan teks CSV.
 */
public final class FormatUtil {

    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final NumberFormat RUPIAH_FORMAT = NumberFormat.getNumberInstance(LOCALE_ID);
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", LOCALE_ID);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);

    static {
        RUPIAH_FORMAT.setMaximumFractionDigits(0);
        RUPIAH_FORMAT.setMinimumFractionDigits(0);
    }

    private FormatUtil() {
    }

    public static String formatRupiah(double nominal) {
        return "Rp " + RUPIAH_FORMAT.format(Math.round(nominal));
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return dateTime.format(DATE_TIME_FMT);
    }

    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return dateTime.format(DATE_FMT);
    }

    public static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
