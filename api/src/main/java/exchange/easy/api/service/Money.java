package exchange.easy.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class Money {
    private Money() {
    }

    public static String format(long minor) {
        BigDecimal major = BigDecimal.valueOf(minor, 2);
        return "₦" + NumberFormat.getNumberInstance(Locale.US).format(major);
    }

    public static long withFee(long amountMinor, double feePercent) {
        BigDecimal amount = BigDecimal.valueOf(amountMinor);
        BigDecimal fee = amount.multiply(BigDecimal.valueOf(feePercent))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        return amount.add(fee).longValueExact();
    }
}
