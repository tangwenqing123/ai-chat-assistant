package com.example.aichatassistant.tool;

import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Component
public class CalculatorTool {

    @Tool("进行数学计算，支持加减乘除和括号")
    public String calculate(String expression) {
        log.info("Calculating expression: {}", expression);
        try {
            String result = evaluateExpression(expression);
            log.info("Calculation result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("Calculation error: {}", e.getMessage());
            return "计算错误: " + e.getMessage();
        }
    }

    @Tool("加法运算")
    public String add(double a, double b) {
        BigDecimal result = BigDecimal.valueOf(a).add(BigDecimal.valueOf(b));
        return result.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    @Tool("减法运算")
    public String subtract(double a, double b) {
        BigDecimal result = BigDecimal.valueOf(a).subtract(BigDecimal.valueOf(b));
        return result.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    @Tool("乘法运算")
    public String multiply(double a, double b) {
        BigDecimal result = BigDecimal.valueOf(a).multiply(BigDecimal.valueOf(b));
        return result.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    @Tool("除法运算")
    public String divide(double a, double b) {
        if (b == 0) {
            return "错误：除数不能为零";
        }
        BigDecimal result = BigDecimal.valueOf(a).divide(BigDecimal.valueOf(b), 10, RoundingMode.HALF_UP);
        return result.stripTrailingZeros().toPlainString();
    }

    @Tool("计算平方")
    public String square(double a) {
        BigDecimal result = BigDecimal.valueOf(a).multiply(BigDecimal.valueOf(a));
        return result.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    @Tool("计算平方根")
    public String sqrt(double a) {
        if (a < 0) {
            return "错误：不能计算负数的平方根";
        }
        return String.valueOf(Math.sqrt(a));
    }

    private String evaluateExpression(String expression) {
        expression = expression.replaceAll("\\s+", "");
        return new ExpressionEvaluator().evaluate(expression);
    }

    private static class ExpressionEvaluator {
        private int pos = 0;
        private String expr;

        public String evaluate(String expression) {
            this.expr = expression;
            this.pos = 0;
            double result = parseExpression();
            if (pos < expr.length()) {
                throw new IllegalArgumentException("表达式格式错误");
            }
            BigDecimal bd = BigDecimal.valueOf(result);
            return bd.stripTrailingZeros().toPlainString();
        }

        private double parseExpression() {
            double result = parseTerm();
            while (pos < expr.length()) {
                char op = expr.charAt(pos);
                if (op == '+') {
                    pos++;
                    result += parseTerm();
                } else if (op == '-') {
                    pos++;
                    result -= parseTerm();
                } else {
                    break;
                }
            }
            return result;
        }

        private double parseTerm() {
            double result = parseFactor();
            while (pos < expr.length()) {
                char op = expr.charAt(pos);
                if (op == '*') {
                    pos++;
                    result *= parseFactor();
                } else if (op == '/') {
                    pos++;
                    double divisor = parseFactor();
                    if (divisor == 0) {
                        throw new ArithmeticException("除零错误");
                    }
                    result /= divisor;
                } else {
                    break;
                }
            }
            return result;
        }

        private double parseFactor() {
            if (pos >= expr.length()) {
                throw new IllegalArgumentException("表达式不完整");
            }
            char c = expr.charAt(pos);
            if (c == '(') {
                pos++;
                double result = parseExpression();
                if (pos >= expr.length() || expr.charAt(pos) != ')') {
                    throw new IllegalArgumentException("缺少右括号");
                }
                pos++;
                return result;
            } else if (c == '-') {
                pos++;
                return -parseFactor();
            } else if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (pos < expr.length() && (Character.isDigit(expr.charAt(pos)) || expr.charAt(pos) == '.')) {
                    sb.append(expr.charAt(pos));
                    pos++;
                }
                return Double.parseDouble(sb.toString());
            } else {
                throw new IllegalArgumentException("未知字符: " + c);
            }
        }
    }
}