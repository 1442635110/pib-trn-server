package com.pib.common.core.util;

import java.math.BigDecimal;

public class SmsMathematicalUtils {

    /**
     * 累加
     */
    public static BigDecimal add(BigDecimal a, BigDecimal b) {
        BigDecimal sum = BigDecimal.ZERO;
        sum = a == null ? sum : sum.add(a);
        sum = b == null ? sum : sum.add(b);
        return sum;
    }

    /**
     * 累加
     * @param allowNegative 是否允许负数
     * @param nums 数组
     */
    public static BigDecimal add(boolean allowNegative, BigDecimal... nums) {
        BigDecimal sum = BigDecimal.ZERO;
        if (allowNegative){
            for (BigDecimal bigDecimal : nums) {
                sum = bigDecimal == null ? sum : sum.add(bigDecimal);
            }
        }else {
            for (BigDecimal bigDecimal : nums) {
                sum = (bigDecimal == null || bigDecimal.compareTo(BigDecimal.ZERO) <= 0) ? sum : sum.add(bigDecimal);
            }
        }
        return sum;
    }
}
