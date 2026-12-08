package mall.util;

import static mall.util.Text.*;

/** 所有计算使用整数分，不使用 double。 */
public class Money {
    public static final long MAX_MONEY = 1000000000000L;

    public static long parse(String text) {
        if (text == null || !text.trim().matches("[0-9]{1,11}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException(MONEY_FORMAT.text());
        }
        String[] parts = text.trim().split("\\.");
        long cents = Long.parseLong(parts[0]) * 100;
        if (parts.length == 2) {
            String decimal = parts[1];
            if (decimal.length() == 1) decimal = decimal + "0";
            cents = cents + Long.parseLong(decimal);
        }
        if (cents > MAX_MONEY) throw new IllegalArgumentException(MONEY_LIMIT.text());
        return cents;
    }

    public static String format(long cents) {
        long remainder = cents % 100;
        return (cents / 100) + "." + (remainder < 10 ? "0" : "") + remainder;
    }

    private Money() { }
}
