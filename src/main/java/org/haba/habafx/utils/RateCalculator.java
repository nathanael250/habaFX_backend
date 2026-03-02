package org.haba.habafx.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RateCalculator {
    public static BigDecimal calculateLocalAmount(BigDecimal tradedAmount, BigDecimal rate) {
        return tradedAmount.multiply(rate).setScale(6, RoundingMode.HALF_UP);
    }
}

