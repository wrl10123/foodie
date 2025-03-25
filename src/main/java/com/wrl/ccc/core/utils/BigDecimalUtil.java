package com.wrl.ccc.core.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BigDecimalUtil {

    /**
     * 加法运算
     *
     * @param num1 第一个数（字符串形式）
     * @param num2 第二个数（字符串形式）
     * @return 加法结果
     */
    public static BigDecimal add(String num1, String num2) {
        BigDecimal b1 = new BigDecimal(num1);
        BigDecimal b2 = new BigDecimal(num2);
        return b1.add(b2);
    }

    public static BigDecimal add(BigDecimal num1, BigDecimal num2) {
        return add(num1.toString(), num2.toString());
    }

    /**
     * 减法运算
     *
     * @param num1 第一个数（字符串形式）
     * @param num2 第二个数（字符串形式）
     * @return 减法结果
     */
    public static BigDecimal subtract(String num1, String num2) {
        BigDecimal b1 = new BigDecimal(num1);
        BigDecimal b2 = new BigDecimal(num2);
        return b1.subtract(b2);
    }

    /**
     * 乘法运算
     *
     * @param num1 第一个数（字符串形式）
     * @param num2 第二个数（字符串形式）
     * @return 乘法结果
     */
    public static BigDecimal multiply(String num1, String num2) {
        BigDecimal b1 = new BigDecimal(num1);
        BigDecimal b2 = new BigDecimal(num2);
        return b1.multiply(b2);
    }

    public static BigDecimal multiply(BigDecimal num1, BigDecimal num2) {
        return multiply(num1.toString(), num2.toString());
    }

    /**
     * 除法运算
     *
     * @param num1         被除数（字符串形式）
     * @param num2         除数（字符串形式）
     * @param scale        小数点后保留的位数
     * @param roundingMode 舍入模式
     * @return 除法结果
     */
    public static BigDecimal divide(String num1, String num2, int scale, RoundingMode roundingMode) {
        BigDecimal b1 = new BigDecimal(num1);
        BigDecimal b2 = new BigDecimal(num2);
        // 需要处理除数为0的情况
        if (b2.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("除数不能为0");
        }
        return b1.divide(b2, scale, roundingMode);
    }

    /**
     * 除法运算，四舍五入，保留2位小数
     *
     * @param num1 被除数（字符串形式）
     * @param num2 除数（字符串形式）
     * @return 除法结果
     */
    public static BigDecimal divide(String num1, String num2) {
        BigDecimal b1 = new BigDecimal(num1);
        BigDecimal b2 = new BigDecimal(num2);
        // 需要处理除数为0的情况
        if (b2.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("除数不能为0");
        }
        return b1.divide(b2, 2, RoundingMode.HALF_UP);
    }

    public static void main(String[] args) {
        // 测试工具类方法
        System.out.println("加法结果: " + add("1.23", "4.56"));
        System.out.println("减法结果: " + subtract("10.5", "5.2"));
        System.out.println("乘法结果: " + multiply("2.5", "3.4"));
        System.out.println("除法结果: " + divide("10", "3", 2, RoundingMode.HALF_UP));
    }
}