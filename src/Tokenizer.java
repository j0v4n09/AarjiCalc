
/**
 * Write a description of class Tokenizer here.
 *
 * @author Jovan Nadar
 * @version (a version number or a date)
 */
import java.util.*;

/**
 * Converts a raw mathematical expression string into a list of tokens.
 * This is the first phase of parsing the input so the calculator can interpret
 * it breaks the input into meaningful
 * units (numbers, operators, function names) before the Parser builds
 * the MathFunction tree.
 *
 * Example:
 *   Input:  "sin(x^2) + 3x"
 *   Output: [SIN, LPAREN, VARIABLE, CARET, NUMBER(2), RPAREN, PLUS, NUMBER(3), VARIABLE, EOF]
 *
 * The tokenizer is case-insensitive and ignores whitespace.
 * Multi-character function names (sin, cos, ln, etc.) are matched
 * using startsWith() in a specific order to avoid prefix conflicts.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
public class Tokenizer {

    /** The input string, lowercased and stripped of whitespace */
    private String input;

    /** Current position in the input string */
    private int pos;

    /**
     * Constructs a Tokenizer for the given mathematical expression.
     * Converts to lowercase and removes all whitespace so the rest
     * of the tokenizer doesn't need to handle spacing.
     *
     * Example: "Sin( X^2 ) + 3" becomes "sin(x^2)+3"
     *
     * @param input the raw mathematical expression string
     */
    public Tokenizer(String input) {
        // normalize: lowercase and strip spaces so "Sin( X )" == "sin(x)"
        this.input = input.toLowerCase().replaceAll("\\s+", "");
        this.pos = 0;
    }

    /**
     * Tokenizes the entire input string and returns an ordered list of tokens.
     * Reads left to right, identifying each token by the current character(s).
     * The last token is always EOF to signal the end of input to the Parser.
     *
     * Token identification priority:
     * 1. Digits/decimal → NUMBER token (read full number)
     * 2. 'x' → VARIABLE token
     * 3. Multi-char function names → SIN, COS, TAN, etc. (checked before single chars)
     * 4. Standalone 'e' → NUMBER(Math.E) for Euler's number
     * 5. Single-char operators → PLUS, MINUS, MULTIPLY, DIVIDE, CARET
     * 6. Parentheses → LPAREN, RPAREN
     * 7. Anything else → throws DomainError
     *
     * @return ordered list of tokens representing the input expression
     * @throws DomainError if an unrecognized character is encountered
     */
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

            // --- FUNCTION NAMES: checked with startsWith() ---
            // longer/overlapping names checked first to avoid
            // prefix conflicts. For example, "sec" must be checked before
            // any single-char match, and "sin" before "sec" doesn't matter
            // here but "ln" must be checked before any 'l' single-char match.

            // sin(x) — derivative: cos(x)
            else if(input.startsWith("sin", pos)) {
                tokens.add(new Token(TokenType.SIN));
                pos += 3; // advance past "sin"
            }
            // cos(x) — derivative: -sin(x)
            else if(input.startsWith("cos", pos)) {
                tokens.add(new Token(TokenType.COS));
                pos += 3;
            }
            // tan(x) — derivative: sec^2(x)
            else if(input.startsWith("tan", pos)) {
                tokens.add(new Token(TokenType.TAN));
                pos += 3;
            }
            // sec(x) — derivative: sec(x)tan(x)
            else if(input.startsWith("sec", pos)) {
                tokens.add(new Token(TokenType.SEC));
                pos += 3;
            }
            // csc(x) — derivative: -csc(x)cot(x)
            else if(input.startsWith("csc", pos)) {
                tokens.add(new Token(TokenType.CSC));
                pos += 3;
            }
            // cot(x) — derivative: -csc^2(x)
            else if(input.startsWith("cot", pos)) {
                tokens.add(new Token(TokenType.COT));
                pos += 3;
            }
            // ln(x) — natural log, base e — checked BEFORE "log" since
            // "ln" doesn't conflict, but good practice to handle shorter
            // unique prefixes early
            else if(input.startsWith("ln", pos)) {
                tokens.add(new Token(TokenType.LN));
                pos += 2; // "ln" is 2 chars not 3
            }
            // log(x) — log base 10 by default, or log_b(x)
            else if(input.startsWith("log", pos)) {
                tokens.add(new Token(TokenType.LOG));
                pos += 3;
            }
            // exp(x) — same as e^x, written as a function call
            else if(input.startsWith("exp", pos)) {
                tokens.add(new Token(TokenType.EXP));
                pos += 3;
            }

            // --- EULER'S NUMBER: standalone 'e' not part of a word ---
            // Check that 'e' is not followed by another letter (which would
            // mean it's part of an unrecognized function name like "exp"
            // already handled above, or a typo)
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

    /**
     * Reads a complete numeric literal starting at the current position.
     * Handles integers (42), decimals (3.14), and leading decimals (.5).
     * Advances pos past all digits and the optional decimal point.
     *
     * Example: input "3.14+x", pos=0 → reads "3.14", returns NUMBER(3.14), pos=4
     *
     * @return a NUMBER token containing the parsed double value
     */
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