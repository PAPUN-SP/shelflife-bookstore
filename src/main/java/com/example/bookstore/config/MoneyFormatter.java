package com.example.bookstore.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Used in templates as ${@fmt.money(book.price)} to print amounts like ₹1,299 or ₹499.50. */
@Component("fmt")
public class MoneyFormatter {

    private static final Locale INDIA = new Locale("en", "IN");

    public String money(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        boolean whole = amount.stripTrailingZeros().scale() <= 0;
        NumberFormat format = NumberFormat.getNumberInstance(INDIA);
        format.setMinimumFractionDigits(whole ? 0 : 2);
        format.setMaximumFractionDigits(whole ? 0 : 2);
        return "₹" + format.format(amount);
    }
}
