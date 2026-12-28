/**
 * Represents a binary combination of two MathFunctions using one of four
 * operations: ADD, SUBTRACT, MULTIPLY, or DIVIDE.
 *
 * This is the backbone of how complex expressions get built up.
 * For example, sin(x) + x^2 is a CompositeFunction with sin on the left,
 * x^2 on the right, and ADD as the operation.
 *
 * It also handles all the calculus rules that involve two functions:
 * product rule, quotient rule, and sum/difference rule.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;

public class CompositeFunction extends MathFunction {

    private MathFunction left;   // left side of the expression
    private MathFunction right;  // right side of the expression
    private Operation op;        // which operation connects them

    /**
     * Builds a composite expression from two functions and an operation.
     * For example: new CompositeFunction(sin, x^2, ADD) represents sin(x) + x^2
     */
    public CompositeFunction(MathFunction left, MathFunction right, Operation op) {
        this.left = left;
        this.right = right;
        this.op = op;
    }

    /**
     * Evaluates both sides at x and applies the operation.
     * Division throws a DomainError instead of returning infinity
     * so the graphing code can catch it and skip the point cleanly.
     */
    public double evaluate(double x) {
        double l = left.evaluate(x);
        double r = right.evaluate(x);
        
        if(op == Operation.ADD)      return l + r;
        else if(op == Operation.SUBTRACT) return l - r;
        else if(op == Operation.MULTIPLY) return l * r;
        else if(op == Operation.DIVIDE) {
            if(r == 0) throw new DomainError("Division by zero at x=" + x);
            return l / r;
        }
        return 0.0;
    }

    /**
     * Returns the symbolic derivative using the appropriate calculus rule.
     *
     * ADD/SUBTRACT: sum rule - just differentiate each side independently
     * MULTIPLY: product rule - f'g + fg'
     * DIVIDE: quotient rule -(f'g - fg') / g^2
     *
     * The result is always another CompositeFunction tree, which can itself
     * be differentiated again if you need higher-order derivatives.
     */
    public MathFunction getDerivative() 
    {
        // sum/difference rule: (f ± g)' = f' ± g'
        if(op == Operation.ADD || op == Operation.SUBTRACT)
            return new CompositeFunction(left.getDerivative(), right.getDerivative(), op);
        
        // product rule: (fg)' = f'g + fg'
        else if(op == Operation.MULTIPLY) 
        {
            return new CompositeFunction(
                new CompositeFunction(left.getDerivative(), right, Operation.MULTIPLY),
                new CompositeFunction(right.getDerivative(), left, Operation.MULTIPLY),
                Operation.ADD
            );
        }
        
        // quotient rule: (f/g)' = (f'g - fg') / g^2
        else 
        {
            CompositeFunction numeratorLeft  = new CompositeFunction(left.getDerivative(), right, Operation.MULTIPLY);
            CompositeFunction numeratorRight = new CompositeFunction(left, right.getDerivative(), Operation.MULTIPLY);
            CompositeFunction numerator      = new CompositeFunction(numeratorLeft, numeratorRight, Operation.SUBTRACT);
            CompositeFunction denominator    = new CompositeFunction(right, right, Operation.MULTIPLY); // g^2
            return new CompositeFunction(numerator, denominator, Operation.DIVIDE);
        }
    }

    /**
     * Returns the symbolic integral where possible.
     * ADD and SUBTRACT are easy, just integrate each side.
     * A constant times (or dividing) a function pulls out front.
     * Other products and quotients don't have general algebraic solutions,
     * so those return null and let the Taylor series handle it.
     */
    public MathFunction getIntegral() {
        if(op == Operation.ADD || op == Operation.SUBTRACT) {
            MathFunction l = left.getIntegral();
            MathFunction r = right.getIntegral();
            if(l == null || r == null) return null; // one side needs Taylor, so the whole sum does
            return new CompositeFunction(l, r, op);
        }

        // integral of k*f(x)dx = k * F(x)
        if(op == Operation.MULTIPLY) {
            if(isConstant(left))  return scaled(left.evaluate(0), right.getIntegral());
            if(isConstant(right)) return scaled(right.evaluate(0), left.getIntegral());
        }

        if(op == Operation.DIVIDE) {
            // integral of f(x)/k dx = F(x) / k
            if(isConstant(right) && right.evaluate(0) != 0)
                return scaled(1.0 / right.evaluate(0), left.getIntegral());

            // integral of k/(ax+b)dx = (k/a) * ln(ax+b)
            if(isConstant(left) && isLinear(right)) {
                double slope = right.evaluate(1) - right.evaluate(0);
                if(slope != 0)
                    return new LogFunction(Math.E, left.evaluate(0) / slope, right);
            }
        }

        return null; // other products/quotients need Taylor or integration by parts
    }

    // k * f, or null if f is null
    private static MathFunction scaled(double k, MathFunction f) {
        if(f == null) return null;
        return new CompositeFunction(new Polynomial(Arrays.asList(k)), f, Operation.MULTIPLY);
    }

    // true for plain numbers, and for sums/products of plain numbers like 2*3
    private static boolean isConstant(MathFunction f) {
        if(f instanceof Polynomial) return ((Polynomial) f).degree() <= 0;
        if(f instanceof CompositeFunction) {
            CompositeFunction c = (CompositeFunction) f;
            return isConstant(c.left) && isConstant(c.right);
        }
        return false;
    }

    // true for ax + b, whether it is one Polynomial or a sum like (x + 1)
    static boolean isLinear(MathFunction f) {
        if(f instanceof Polynomial) return ((Polynomial) f).degree() <= 1;
        if(f instanceof CompositeFunction) {
            CompositeFunction c = (CompositeFunction) f;
            if(c.op == Operation.ADD || c.op == Operation.SUBTRACT)
                return isLinear(c.left) && isLinear(c.right);
            if(c.op == Operation.MULTIPLY)
                return (isConstant(c.left) && isLinear(c.right))
                    || (isLinear(c.left) && isConstant(c.right));
        }
        return false;
    }

    /**
     * Returns a readable string like "(sin(x) + x^2)".
     * Also handles some obvious simplifications so the output
     * doesn't look messy
     * and "0 + x" becomes "x".
     */
    public String toString() {
        String symbol;
        if(op == Operation.ADD)      symbol = " + ";
        else if(op == Operation.SUBTRACT) symbol = " - ";
        else if(op == Operation.MULTIPLY) symbol = " * ";
        else symbol = " / ";
    
        String l = left.toString();
        String r = right.toString();
    
        // clean up  multiply cases so output doesn't look messy
        if(op == Operation.MULTIPLY) {
            if(l.equals("0") || r.equals("0")) return "0"; // anything times zero is zero
            if(l.equals("1")) return r;  // 1 * f(x) = f(x)
            if(r.equals("1")) return l;  // f(x) * 1 = f(x)
        }
        
        // clean up  add cases
        if(op == Operation.ADD) {
            if(l.equals("0")) return r;  // 0 + f(x) = f(x)
            if(r.equals("0")) return l;  // f(x) + 0 = f(x)
        }
        
        // clean up  subtract cases
        if(op == Operation.SUBTRACT) {
            if(r.equals("0")) return l;  // f(x) - 0 = f(x)
        }
    
        return "(" + l + symbol + r + ")";
    }
}