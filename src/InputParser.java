import java.util.*;

/**
 * Converts a flat list of tokens into a callable MathFunction tree.
 * This is the second phase of parsing, the Tokenizer already broke the
 * input string into pieces, and now this class figures out what those
 * pieces mean mathematically and how they relate to each other.
 *
 * The core technique is called recursive descent parsing. Instead of one
 * big loop, there are four methods that call each other, each responsible
 * for one level of mathematical priority:
 *
 *   parseExpr   handles addition and subtraction (lowest priority)
 *   parseTerm   handles multiplication and division
 *   parseFactor handles exponentiation
 *   parseBase   handles individual numbers, x, and function calls (highest priority)
 *
 * The reason this works is that each method calls the one below it to get
 * its operands. So when parseExpr wants the left side of "3 + 2*x", it
 * calls parseTerm, which consumes up "2*x" as a single unit before returning.
 * The result is that "3 + 2*x" correctly parses as "3 + (2*x)" without
 * needing any special priority rules, the call hierarchy handles it.
 *
 * The output is a tree of MathFunction objects. Something like "sin(x^2) + 3x"
 * becomes a CompositeFunction with a TrigFunction on the left and a Polynomial
 * on the right. That tree can then be evaluated, differentiated, or integrated
 * using all the existing backend classes.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
public class InputParser {

    // the token list we are walking through
    private List<Token> tokens;

    // which token we are currently looking at
    private int pos;

    /**
     * Sets up the parser with the token list produced by Tokenizer.
     * Parsing starts at position zero and works left to right.
     */
    public InputParser(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
    }

    /**
     * Peeks at the current token without moving forward.
     * Used constantly to decide which branch of logic to take
     * before committing to consuming a token.
     */
    private Token current() {
        return tokens.get(pos);
    }

    /**
     * Returns the current token and steps forward to the next one.
     * Think of it like reading a word in a sentence and moving on.
     */
    private Token consume() {
        return tokens.get(pos++);
    }

    /**
     * The entry point. Kicks off parsing and returns the root MathFunction
     * that represents the entire expression. Everything else is called
     * from here through the recursive chain.
     */
    public MathFunction parse() {
        MathFunction result = parseExpr();
        
        // after parsing, we should be at EOF
        // if not, something was leftover (e.g. "x)")
        if(current().type != TokenType.EOF) {
            throw new DomainError("Unexpected token: " + current().type +
                " at position " + pos);
        }
        return result;
    }

    /**
     * Handles addition and subtraction, which have the lowest priority
     * in the precedence hierarchy. It first grabs a term, then checks
     * if a plus or minus follows. If so, it grabs another term and wraps
     * both in a CompositeFunction. This repeats until there are no more
     * plus or minus signs at this level.
     *
     * Because we always grab the left side first, "a + b + c" naturally
     * becomes "(a + b) + c", which is the correct left-to-right grouping.
     */
    private MathFunction parseExpr() {
        MathFunction left = parseTerm();

        while(current().type == TokenType.PLUS ||
              current().type == TokenType.MINUS) {

            TokenType opType = consume().type;
            Operation op = (opType == TokenType.PLUS) ? Operation.ADD : Operation.SUBTRACT;

            MathFunction right = parseTerm();
            left = new CompositeFunction(left, right, op);
        }

        return left;
    }

    /**
     * Handles multiplication and division. Works exactly like parseExpr
     * but for the next level up in priority. Because parseExpr calls this
     * method to get its operands, multiplication always binds tighter than
     * addition without any extra logic needed.
     *
     * For example, "2 * x / sin(x)" becomes:
     * CompositeFunction(CompositeFunction(2, x, MULTIPLY), sin(x), DIVIDE)
     */
    private MathFunction parseTerm() {
        // get the left side
        MathFunction left = parseFactor();

        // keep consuming * and / as long as they appear
        // two factors side by side also count as multiplication
        while(current().type == TokenType.MULTIPLY ||
              current().type == TokenType.DIVIDE || startsFactor()) {

            TokenType opType = startsFactor() ? TokenType.MULTIPLY : consume().type;
            Operation op = (opType == TokenType.MULTIPLY) ?
                            Operation.MULTIPLY : Operation.DIVIDE;

            MathFunction right = parseFactor();
            left = new CompositeFunction(left, right, op);
        }

        return left;
    }

    /**
     * Handles the caret (^) for exponentiation. Grabs the base first,
     * then checks if a caret follows. If the base is a plain x, it builds
     * a Polynomial with the right coefficient pattern. If the base is
     * something more complex like sin(x), it wraps it in a PowerFunction.
     *
     * A constant base with x in the exponent, like e^(x^2), becomes an
     * ExponentialFunction. x^x is not supported.
     */
    private MathFunction parseFactor() {
        MathFunction base = parseBase();
        if(current().type != TokenType.CARET) return base;
        consume(); // eat ^

        boolean negative = false;
        if(current().type == TokenType.MINUS &&
           tokens.get(pos + 1).type == TokenType.NUMBER) {
            consume(); // eat -
            negative = true;
        }

        // number exponent: x^3, sin(x)^2, x^-1
        if(current().type == TokenType.NUMBER) {
            double exp = consume().value;
            if(negative) exp = -exp;
            if(isConstant(base)) {
                return new Polynomial(Arrays.asList(Math.pow(base.evaluate(0), exp)));
            }
            // plain x to a whole power -> Polynomial
            if(isPlainX(base) && exp >= 0 && exp == Math.floor(exp)) {
                List<Double> coeffs = new ArrayList<>();
                for(int i = 0; i < (int) exp; i++) coeffs.add(0.0);
                coeffs.add(1.0);
                return new Polynomial(coeffs);
            }
            return new PowerFunction(base, exp);
        }

        // function exponent: e^x, e^(x^2), 2^(3x)
        MathFunction exponent = parseFactor();
        if(isConstant(base)) {
            return new ExponentialFunction(base.evaluate(0), 1.0, exponent);
        }
        if(isConstant(exponent)) {
            return new PowerFunction(base, exponent.evaluate(0));
        }
        throw new DomainError("Exponents like " + base + "^(" + exponent +
            ") are not supported");
    }

    private boolean startsFactor() {
        switch(current().type) {
            case NUMBER: case VARIABLE: case LPAREN:
            case SIN: case COS: case TAN: case SEC: case CSC: case COT:
            case EXP: case LN: case LOG:
                return true;
            default:
                return false;
        }
    }

    private boolean isConstant(MathFunction f) {
        return f instanceof Polynomial && ((Polynomial) f).degree() == 0;
    }

    private boolean isPlainX(MathFunction f) {
        if(!(f instanceof Polynomial)) return false;
        Polynomial p = (Polynomial) f;
        return p.degree() == 1 && p.getCoefficients().get(0) == 0.0
                               && p.getCoefficients().get(1) == 1.0;
    }

    /**
     * Handles the actual atoms of the expression: numbers, the variable x,
     * function calls, and parenthesized subexpressions. This is where the
     * MathFunction objects actually get created.
     *
     * There are a few special cases worth noting:
     *
     * Unary minus: something like -sin(x) is treated as 0 - sin(x). We call
     * parseFactor instead of parseBase so that -x^2 correctly becomes -(x^2)
     * rather than (-x)^2. The exponent has to bind before the negation.
     *
     * Implicit multiplication: writing "3x" or "4sin(x)" without a star is
     * standard math notation. The parser detects when a number is immediately
     * followed by a variable or function name and inserts the multiplication.
     *
     * Function composition: when the parser sees sin(x^2), it parses the
     * argument inside the parentheses and stores it as the inner function
     * on the TrigFunction object. This is what makes chain rule work later.
     */
    private MathFunction parseBase() {
        Token t = current();

        // unary minus: treat -f(x) as 0 - f(x)
        // calling parseFactor here instead of parseBase ensures -x^2 = -(x^2)
        if(t.type == TokenType.MINUS) {
            consume();
            MathFunction operand = parseFactor();
            return new CompositeFunction(
                new Polynomial(Arrays.asList(0.0)),
                operand,
                Operation.SUBTRACT
            );
        }

        // a number, possibly followed by x or a function name for implicit multiply
        if(t.type == TokenType.NUMBER) {
            consume();
            double value = t.value;

            // "3x" style implicit multiplication
            if(current().type == TokenType.VARIABLE) {
                consume();

                // "3x^2" — number, then x, then exponent
                if(current().type == TokenType.CARET) {
                    consume();
                    int n = (int) consume().value;
                    List<Double> coeffs = new ArrayList<>();
                    for(int i = 0; i < n; i++) coeffs.add(0.0);
                    coeffs.add(value);
                    return new Polynomial(coeffs);
                }

                return new Polynomial(Arrays.asList(0.0, value));
            }
            
            // "4sin(x)" style implicit multiplication with a function
            if(current().type == TokenType.SIN || current().type == TokenType.COS ||
               current().type == TokenType.TAN || current().type == TokenType.SEC ||
               current().type == TokenType.CSC || current().type == TokenType.COT ||
               current().type == TokenType.LN  || current().type == TokenType.LOG ||
               current().type == TokenType.EXP) {
                MathFunction func = parseBase();
                return new CompositeFunction(
                    new Polynomial(Arrays.asList(value)),
                    func,
                    Operation.MULTIPLY
                );
            }

            // standalone number with nothing after it
            return new Polynomial(Arrays.asList(value));
        }

        // standalone x with nothing before or after it
        if(t.type == TokenType.VARIABLE) {
            consume();
            return new Polynomial(Arrays.asList(0.0, 1.0));
        }

        // parenthesized expression: recursively parse whatever is inside
        if(t.type == TokenType.LPAREN) {
            consume();
            MathFunction inner = parseExpr();
            consume(); // closing paren
            return inner;
        }

        // trig functions all follow the same pattern: name, open paren, argument, close paren
        // the argument gets parsed and stored as the inner function for composition
        if(t.type == TokenType.SIN || t.type == TokenType.COS ||
           t.type == TokenType.TAN || t.type == TokenType.SEC ||
           t.type == TokenType.CSC || t.type == TokenType.COT) {
            consume();
            consume(); // open paren
            MathFunction inner = parseExpr();
            consume(); // close paren
            Trig trig = toTrig(t.type);
            return new TrigFunction(trig, Mode.RADIAN, 1.0, inner);
        }

        // natural log: ln(expr) becomes LogFunction with base e
        if(t.type == TokenType.LN) {
            consume();
            consume(); // open paren
            MathFunction inner = parseExpr();
            consume(); // close paren
            return new LogFunction(Math.E, 1.0, inner);
        }

        // log base 10 by default: log(expr)
        if(t.type == TokenType.LOG) {
            consume();
            consume(); // open paren
            MathFunction inner = parseExpr();
            consume(); // close paren
            return new LogFunction(10.0, 1.0, inner);
        }

        // exp(expr) is shorthand for e raised to a function, same as e^(expr)
        if(t.type == TokenType.EXP) {
            consume();
            consume(); // open paren
            MathFunction inner = parseExpr();
            consume(); // close paren
            return new ExponentialFunction(Math.E, 1.0, inner);
        }

        throw new DomainError("Unexpected token: " + t.type + " at position " + pos);
    }

    /**
     * Maps a trig token type to the Trig enum used by TrigFunction.
     * Just a lookup table so the rest of the code does not have to
     * repeat this conversion in multiple places.
     */
    private Trig toTrig(TokenType type) {
        switch(type) {
            case SIN: return Trig.SIN;
            case COS: return Trig.COS;
            case TAN: return Trig.TAN;
            case SEC: return Trig.SEC;
            case CSC: return Trig.CSC;
            case COT: return Trig.COT;
            default: throw new DomainError("Not a trig token: " + type);
        }
    }
}