
/**
 * Write a description of class Tokenizer here.
 *
 * @author Jovan Nadar
 */
import java.util.*;

/**
 * Converts a raw mathematical expression string into a list of tokens.
 *
 * @author Jovan Nadar
 */
public class Tokenizer {

    /** The input string, lowercased and stripped of whitespace */
    private String input;

    /** Current position in the input string */
    private int pos;

    /** Constructs a Tokenizer for the given mathematical expression. */
    public Tokenizer(String input) {
        // normalize: lowercase and strip spaces so "Sin( X )" == "sin(x)"
        this.input = input.toLowerCase().replaceAll("\\s+", "");
        this.pos = 0;
    }

    /** Tokenizes the entire input string and returns an ordered list of tokens. */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        // process characters until end of input
        while(pos < input.length()) {
            char c = input.charAt(pos);

            // --- NUMBER: digit or decimal point starts a numeric literal ---
            if(Character.isDigit(c) || c == '.') {
                tokens.add(readNumber());
            }

            // --- VARIABLE: 'x' is the only variable supported ---
            else if(c == 'x') {
                tokens.add(new Token(TokenType.VARIABLE));
                pos++;
            }

            // --- FUNCTION NAMES: checked with startsWith() --- longer/overlapping names
            // checked first to avoid prefix conflicts.

            else if(input.startsWith("sin", pos)) {
                tokens.add(new Token(TokenType.SIN));
                pos += 3; // advance past "sin"
            }
            else if(input.startsWith("cos", pos)) {
                tokens.add(new Token(TokenType.COS));
                pos += 3;
            }
            else if(input.startsWith("tan", pos)) {
                tokens.add(new Token(TokenType.TAN));
                pos += 3;
            }
            else if(input.startsWith("sec", pos)) {
                tokens.add(new Token(TokenType.SEC));
                pos += 3;
            }
            else if(input.startsWith("csc", pos)) {
                tokens.add(new Token(TokenType.CSC));
                pos += 3;
            }
            else if(input.startsWith("cot", pos)) {
                tokens.add(new Token(TokenType.COT));
                pos += 3;
            }
            // ln(x), natural log, base e, checked BEFORE "log" since "ln" doesn't conflict,
            // but good practice to handle shorter unique prefixes early
            else if(input.startsWith("ln", pos)) {
                tokens.add(new Token(TokenType.LN));
                pos += 2; // "ln" is 2 chars not 3
            }
            else if(input.startsWith("log", pos)) {
                tokens.add(new Token(TokenType.LOG));
                pos += 3;
            }
            else if(input.startsWith("exp", pos)) {
                tokens.add(new Token(TokenType.EXP));
                pos += 3;
            }

            // --- EULER'S NUMBER: standalone 'e' not part of a word ---
            else if(c == 'e' && (pos + 1 >= input.length() ||
                    !Character.isLetter(input.charAt(pos + 1)))) {
                // treat standalone 'e' as the numeric constant 2.718...
                tokens.add(new Token(TokenType.NUMBER, Math.E));
                pos++;
            }

            // --- OPERATORS: single character symbols ---

            // addition: f(x) + g(x)
            else if(c == '+') {
                tokens.add(new Token(TokenType.PLUS));
                pos++;
            }
            // subtraction or unary minus: f(x) - g(x) or -f(x)
            // Note: unary minus (e.g. "-sin(x)") is handled in the Parser
            else if(c == '-') {
                tokens.add(new Token(TokenType.MINUS));
                pos++;
            }
            // multiplication: f(x) * g(x)
            // Note: implicit multiplication like "3x" is handled in Parser
            else if(c == '*') {
                tokens.add(new Token(TokenType.MULTIPLY));
                pos++;
            }
            // division: f(x) / g(x)
            else if(c == '/') {
                tokens.add(new Token(TokenType.DIVIDE));
                pos++;
            }
            // exponentiation: x^2, e^x
            else if(c == '^') {
                tokens.add(new Token(TokenType.CARET));
                pos++;
            }

            // --- PARENTHESES ---

            // left paren: opens a group or function argument
            else if(c == '(') {
                tokens.add(new Token(TokenType.LPAREN));
                pos++;
            }
            // right paren: closes a group or function argument
            else if(c == ')') {
                tokens.add(new Token(TokenType.RPAREN));
                pos++;
            }

            // --- ERROR: unrecognized character ---
            else {
                throw new DomainError("Unknown character '" + c +
                    "' at position " + pos + " in: " + input);
            }
        }

        // always end with EOF so Parser knows when to stop
        tokens.add(new Token(TokenType.EOF));
        return tokens;
    }

    /** Reads a complete numeric literal starting at the current position. */
    private Token readNumber() {
        StringBuilder sb = new StringBuilder();

        // consume digits and at most one decimal point
        while(pos < input.length() &&
              (Character.isDigit(input.charAt(pos)) ||
               input.charAt(pos) == '.')) {
            sb.append(input.charAt(pos));
            pos++;
        }

        // scientific notation in the form this app prints, e.g. 2.51e-08.
        // Anything else, like 2e-x or 3e^x, still means the constant e.
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("e[+-]\\d\\d(?!\\d)").matcher(input).region(pos, input.length());
        if(sb.indexOf(".") >= 0 && m.lookingAt()) {
            sb.append(m.group());
            pos += m.group().length();
        }

        // convert accumulated string to double and wrap in token
        return new Token(TokenType.NUMBER, Double.parseDouble(sb.toString()));
    }
}