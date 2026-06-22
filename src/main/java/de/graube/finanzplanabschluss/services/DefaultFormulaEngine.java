package de.graube.finanzplanabschluss.services;

import de.graube.finanzplanabschluss.exception.CalculationException;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

public class DefaultFormulaEngine implements FormulaEngine {

    private static final MathContext MATH_CONTEXT = new MathContext(16, RoundingMode.HALF_UP);
    private static final Set<String> ALLOWED_FUNCTIONS = Set.of("abs", "min", "max", "round", "ceil", "floor", "pow");

    @Override
    public ParsedFormula parse(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new CalculationException("Formel darf nicht leer sein");
        }
        DefaultFormulaEngine.Parser parser = new DefaultFormulaEngine.Parser(tokenize(expression));
        FormulaNode root = parser.parseExpression();
        parser.expectEnd();
        return new ParsedFormula(expression, root, root.dependencies());
    }


    @Override
    public BigDecimal evaluate(ParsedFormula formula, Map<String, BigDecimal> variables) {
        return formula.root().evaluate(variables);
    }

    private List<DefaultFormulaEngine.Token> tokenize(String expression) {
        List<DefaultFormulaEngine.Token> tokens = new ArrayList<>();
        int index = 0;
        while (index < expression.length()) {
            char ch = expression.charAt(index);
            if (Character.isWhitespace(ch)) {
                index++;
                continue;
            }
            if (isOperator(ch)) {
                tokens.add(new DefaultFormulaEngine.Token(DefaultFormulaEngine.TokenType.OPERATOR, String.valueOf(ch)));
                index++;
                continue;
            }
            if (ch == '(') {
                tokens.add(new DefaultFormulaEngine.Token(DefaultFormulaEngine.TokenType.LPAREN, "("));
                index++;
                continue;
            }
            if (ch == ')') {
                tokens.add(new DefaultFormulaEngine.Token(DefaultFormulaEngine.TokenType.RPAREN, ")"));
                index++;
                continue;
            }
            if (ch == ',') {
                tokens.add(new DefaultFormulaEngine.Token(DefaultFormulaEngine.TokenType.COMMA, ","));
                index++;
                continue;
            }
            if (Character.isDigit(ch) || ch == '.') {
                int start = index;
                boolean dotSeen = ch == '.';
                index++;
                while (index < expression.length()) {
                    char current = expression.charAt(index);
                    if (Character.isDigit(current)) {
                        index++;
                    } else if (current == '.' && !dotSeen) {
                        dotSeen = true;
                        index++;
                    } else {
                        break;
                    }
                }
                tokens.add(new DefaultFormulaEngine.Token(DefaultFormulaEngine.TokenType.NUMBER, expression.substring(start, index)));
                continue;
            }
            if (Character.isLetter(ch) || ch == '_') {
                int start = index;
                index++;
                while (index < expression.length()) {
                    char current = expression.charAt(index);
                    if (Character.isLetterOrDigit(current) || current == '_') {
                        index++;
                    } else {
                        break;
                    }
                }
                tokens.add(new DefaultFormulaEngine.Token(DefaultFormulaEngine.TokenType.IDENTIFIER, expression.substring(start, index)));
                continue;
            }
            throw new CalculationException("Ungültiges Zeichen in Formel: '" + ch + "'");
        }
        return tokens;
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^';
    }

    private static final class Parser {
        private final List<DefaultFormulaEngine.Token> tokens;
        private int position;

        private Parser(List<DefaultFormulaEngine.Token> tokens) {
            this.tokens = tokens;
        }

        private FormulaNode parseExpression() {
            return parseAddition();
        }

        private FormulaNode parseAddition() {
            FormulaNode node = parseMultiplication();
            while (matchOperator("+") || matchOperator("-")) {
                String operator = previous().text();
                FormulaNode right = parseMultiplication();
                node = new DefaultFormulaEngine.BinaryNode(operator, node, right);
            }
            return node;
        }

        private FormulaNode parseMultiplication() {
            FormulaNode node = parsePower();
            while (matchOperator("*") || matchOperator("/")) {
                String operator = previous().text();
                FormulaNode right = parsePower();
                node = new DefaultFormulaEngine.BinaryNode(operator, node, right);
            }
            return node;
        }

        private FormulaNode parsePower() {
            FormulaNode node = parseUnary();
            if (matchOperator("^")) {
                String operator = previous().text();
                FormulaNode right = parsePower();
                node = new DefaultFormulaEngine.BinaryNode(operator, node, right);
            }
            return node;
        }

        private FormulaNode parseUnary() {
            if (matchOperator("+")) {
                return new DefaultFormulaEngine.UnaryNode("+", parseUnary());
            }
            if (matchOperator("-")) {
                return new DefaultFormulaEngine.UnaryNode("-", parseUnary());
            }
            return parsePrimary();
        }

        private FormulaNode parsePrimary() {
            if (match(DefaultFormulaEngine.TokenType.NUMBER)) {
                return new DefaultFormulaEngine.NumberNode(new BigDecimal(previous().text()));
            }
            if (match(DefaultFormulaEngine.TokenType.IDENTIFIER)) {
                String name = previous().text();
                if (match(DefaultFormulaEngine.TokenType.LPAREN)) {
                    return parseFunction(name);
                }
                return new DefaultFormulaEngine.VariableNode(name);
            }
            if (match(DefaultFormulaEngine.TokenType.LPAREN)) {
                FormulaNode node = parseExpression();
                consume(DefaultFormulaEngine.TokenType.RPAREN, "')' erwartet");
                return node;
            }
            throw new CalculationException("Unerwartetes Token in Formel");
        }

        private FormulaNode parseFunction(String name) {
            String functionName = name.toLowerCase(Locale.ROOT);
            if (!ALLOWED_FUNCTIONS.contains(functionName)) {
                throw new CalculationException("Nicht erlaubte Funktion: " + name);
            }
            List<FormulaNode> arguments = new ArrayList<>();
            if (!check(DefaultFormulaEngine.TokenType.RPAREN)) {
                do {
                    arguments.add(parseExpression());
                } while (match(DefaultFormulaEngine.TokenType.COMMA));
            }
            consume(DefaultFormulaEngine.TokenType.RPAREN, "')' erwartet nach Funktionsaufruf");
            return new DefaultFormulaEngine.FunctionNode(functionName, arguments);
        }

        private boolean matchOperator(String operator) {
            if (check(DefaultFormulaEngine.TokenType.OPERATOR) && operator.equals(peek().text())) {
                position++;
                return true;
            }
            return false;
        }

        private boolean match(DefaultFormulaEngine.TokenType type) {
            if (check(type)) {
                position++;
                return true;
            }
            return false;
        }

        private DefaultFormulaEngine.Token consume(DefaultFormulaEngine.TokenType type, String message) {
            if (check(type)) {
                return tokens.get(position++);
            }
            throw new CalculationException(message);
        }

        private void expectEnd() {
            if (!isAtEnd()) {
                throw new CalculationException("Unerwartete Token am Ende der Formel");
            }
        }

        private boolean check(DefaultFormulaEngine.TokenType type) {
            if (isAtEnd()) {
                return false;
            }
            return peek().type() == type;
        }

        private DefaultFormulaEngine.Token peek() {
            return tokens.get(position);
        }

        private DefaultFormulaEngine.Token previous() {
            return tokens.get(position - 1);
        }

        private boolean isAtEnd() {
            return position >= tokens.size();
        }
    }

    private enum TokenType {
        NUMBER,
        IDENTIFIER,
        OPERATOR,
        LPAREN,
        RPAREN,
        COMMA
    }

    private record Token(DefaultFormulaEngine.TokenType type, String text) {
    }

    private static final class NumberNode implements FormulaNode {
        private final BigDecimal value;

        private NumberNode(BigDecimal value) {
            this.value = value;
        }

        @Override
        public BigDecimal evaluate(Map<String, BigDecimal> variables) {
            return value;
        }

        @Override
        public Set<String> dependencies() {
            return Set.of();
        }
    }

    private static final class VariableNode implements FormulaNode {
        private final String name;

        private VariableNode(String name) {
            this.name = name;
        }

        @Override
        public BigDecimal evaluate(Map<String, BigDecimal> variables) {
            BigDecimal value = variables.get(name);
            if (value == null) {
                throw new CalculationException("Fehlende Variable: " + name);
            }
            return value;
        }

        @Override
        public Set<String> dependencies() {
            return Set.of(name);
        }
    }

    private static final class UnaryNode implements FormulaNode {
        private final String operator;
        private final FormulaNode operand;

        private UnaryNode(String operator, FormulaNode operand) {
            this.operator = operator;
            this.operand = operand;
        }

        @Override
        public BigDecimal evaluate(Map<String, BigDecimal> variables) {
            BigDecimal value = operand.evaluate(variables);
            if ("-".equals(operator)) {
                return value.negate(MATH_CONTEXT);
            }
            return value;
        }

        @Override
        public Set<String> dependencies() {
            return operand.dependencies();
        }
    }

    private static final class BinaryNode implements FormulaNode {
        private final String operator;
        private final FormulaNode left;
        private final FormulaNode right;

        private BinaryNode(String operator, FormulaNode left, FormulaNode right) {
            this.operator = operator;
            this.left = left;
            this.right = right;
        }

        @Override
        public BigDecimal evaluate(Map<String, BigDecimal> variables) {
            BigDecimal leftValue = left.evaluate(variables);
            BigDecimal rightValue = right.evaluate(variables);
            return switch (operator) {
                case "+" -> leftValue.add(rightValue, MATH_CONTEXT);
                case "-" -> leftValue.subtract(rightValue, MATH_CONTEXT);
                case "*" -> leftValue.multiply(rightValue, MATH_CONTEXT);
                case "/" -> divide(leftValue, rightValue);
                case "^" -> pow(leftValue, rightValue);
                default -> throw new CalculationException("Nicht unterstützter Operator: " + operator);
            };
        }

        @Override
        public Set<String> dependencies() {
            Set<String> dependencies = new HashSet<>(left.dependencies());
            dependencies.addAll(right.dependencies());
            return dependencies;
        }

        private BigDecimal divide(BigDecimal leftValue, BigDecimal rightValue) {
            if (rightValue.compareTo(BigDecimal.ZERO) == 0) {
                throw new CalculationException("Division durch Null");
            }
            return leftValue.divide(rightValue, MATH_CONTEXT);
        }

        private BigDecimal pow(BigDecimal base, BigDecimal exponent) {
            try {
                int intExponent = exponent.intValueExact();
                if (intExponent >= 0) {
                    return base.pow(intExponent, MATH_CONTEXT);
                }
                BigDecimal positive = base.pow(Math.abs(intExponent), MATH_CONTEXT);
                if (positive.compareTo(BigDecimal.ZERO) == 0) {
                    throw new CalculationException("Division durch Null");
                }
                return BigDecimal.ONE.divide(positive, MATH_CONTEXT);
            } catch (ArithmeticException ex) {
                throw new CalculationException("Exponent muss eine ganze Zahl sein");
            }
        }
    }

    private static final class FunctionNode implements FormulaNode {
        private final String functionName;
        private final List<FormulaNode> arguments;

        private FunctionNode(String functionName, List<FormulaNode> arguments) {
            this.functionName = functionName;
            this.arguments = arguments;
        }

        @Override
        public BigDecimal evaluate(Map<String, BigDecimal> variables) {
            List<BigDecimal> values = arguments.stream().map(node -> node.evaluate(variables)).toList();
            return switch (functionName) {
                case "abs" -> requireArgs(1, values, functionName).get(0).abs(MATH_CONTEXT);
                case "min" ->
                        values.stream().min(Comparator.naturalOrder()).orElseThrow(() -> new CalculationException("min benötigt mindestens einen Wert"));
                case "max" ->
                        values.stream().max(Comparator.naturalOrder()).orElseThrow(() -> new CalculationException("max benötigt mindestens einen Wert"));
                case "round" -> round(values);
                case "ceil" -> requireArgs(1, values, functionName).get(0).setScale(0, RoundingMode.CEILING);
                case "floor" -> requireArgs(1, values, functionName).get(0).setScale(0, RoundingMode.FLOOR);
                case "pow" -> pow(values);
                default -> throw new CalculationException("Nicht unterstützte Funktion: " + functionName);
            };
        }

        @Override
        public Set<String> dependencies() {
            Set<String> dependencies = new HashSet<>();
            for (FormulaNode argument : arguments) {
                dependencies.addAll(argument.dependencies());
            }
            return dependencies;
        }

        private List<BigDecimal> requireArgs(int expected, List<BigDecimal> values, String name) {
            if (values.size() != expected) {
                throw new CalculationException(name + " erwartet genau " + expected + " Argument(e)");
            }
            return values;
        }

        private BigDecimal round(List<BigDecimal> values) {
            if (values.isEmpty() || values.size() > 2) {
                throw new CalculationException("round erwartet 1 oder 2 Argumente");
            }
            BigDecimal value = values.get(0);
            int scale = values.size() == 2 ? values.get(1).intValueExact() : 0;
            return value.setScale(scale, RoundingMode.HALF_UP);
        }

        private BigDecimal pow(List<BigDecimal> values) {
            requireArgs(2, values, functionName);
            BigDecimal base = values.get(0);
            BigDecimal exponent = values.get(1);
            try {
                int intExponent = exponent.intValueExact();
                if (intExponent >= 0) {
                    return base.pow(intExponent, MATH_CONTEXT);
                }
                BigDecimal positive = base.pow(Math.abs(intExponent), MATH_CONTEXT);
                if (positive.compareTo(BigDecimal.ZERO) == 0) {
                    throw new CalculationException("Division durch Null");
                }
                return BigDecimal.ONE.divide(positive, MATH_CONTEXT);
            } catch (ArithmeticException ex) {
                throw new CalculationException("pow erwartet einen ganzzahligen Exponenten");
            }
        }
    }
}
