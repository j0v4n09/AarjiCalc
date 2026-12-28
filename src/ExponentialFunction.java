/**
 * Represents an exponential function of the form c * b^x or c * b^(g(x)).
 * The base can be anything, use Math.E for the natural exponential e^x.
 *
 * The inner function allows compositions like e^(x^2) or 2^(sin(x)).
 * Derivative uses d/dx[b^x] = b^x * ln(b), with chain rule when inner is present.
 * Integral uses the reverse: integral of b^x dx = b^x / ln(b).
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;
import java.lang.*;
public class ExponentialFunction extends MathFunction
{
    private double b;       // the base (Math.E for e^x, 2.0 for 2^x, etc.)
    private MathFunction i; // optional inner function for e^(x^2)  compositions
    private double c;       // coefficient out front

    /**
     * Simple constructor for c * b^x with no inner function.
     */
    public ExponentialFunction(double base, double coefficient)
    {
        b = base;
        c = coefficient;
    }
    
    /**
     * Constructor for compositions like c * b^(g(x)).
     * The inner function gets evaluated first and its result becomes the exponent.
     */
    public ExponentialFunction(double base, double coefficient, MathFunction inner)
    {
        this(base, coefficient);
        i = inner;
    }
    
    /**
     * Evaluates c * b^(inner(x)) or c * b^x.
     * Uses Math.pow() which handles all bases correctly.
     */
    public double evaluate(double x)
    {
        double input = (i != null) ? i.evaluate(x) : x;
        return c * Math.pow(b, input);  
    }

    /**
     * Returns the symbolic derivative.
     *
     * For e^x: d/dx = e^x - the coefficient stays the same (this is the magic of e)
     * For b^x: d/dx = b^x * ln(b) - multiply coefficient by ln(b)
     *
     * Chain rule fires automatically when there's an inner function —
     * the outer derivative gets multiplied by inner.getDerivative().
     */
    public MathFunction getDerivative() {
        ExponentialFunction outerDeriv;

        // e^x is its own derivative - coefficient doesn't change
        // for other bases, multiply by ln(b)
        if(b == Math.E) outerDeriv = new ExponentialFunction(b, c, i);
        else             outerDeriv = new ExponentialFunction(b, c * Math.log(b), i);
        
        // chain rule: d/dx[b^(g(x))] = b^(g(x)) * ln(b) * g'(x)
        if(i != null) {
            return new CompositeFunction(outerDeriv, i.getDerivative(), Operation.MULTIPLY);
        }
        return outerDeriv;
    }

    /**
     * Returns the symbolic integral.
     *
     * For e^x: ∫e^x dx = e^x - same function back
     * For b^x: ∫b^x dx = b^x / ln(b) - divide coefficient by ln(b)
     *
     * For linear inner functions like e^(2x), u-substitution gives e^(2x)/2.
     * For non-linear inner functions, returns null and lets Taylor handle it.
     */
    public MathFunction getIntegral() {
        if(i != null) {
            // linear inner, u-substitution: divide by the slope of the inner function
            if(i instanceof Polynomial && ((Polynomial)i).degree() == 1) {
                double k = i.getDerivative().evaluate(0); // slope of the linear inner
                if(b == Math.E) return new ExponentialFunction(b, c / k, i);
                else             return new ExponentialFunction(b, c / (k * Math.log(b)), i);
            }
            // non-linear inner, no clean closed form, Taylor handles it
            return null;
        }

        // no inner function — straightforward antiderivative
        if(b == Math.E) return new ExponentialFunction(b, c, i);      // integral of e^x = e^x
        else             return new ExponentialFunction(b, c / Math.log(b), i); // integral of b^x = b^x/ln(b)
    }

    /**
     * Returns a string like "e^x", "2e^(x^2)", or "3.0^x".
     * Uses "e" for base Math.E instead of showing the decimal.
     * Shows the inner function in parentheses if there is one.
     */
    public String toString()
    {
        StringBuilder sb = new StringBuilder("");

        // format coefficient — skip 1, show - for -1, otherwise show the number
        if(c == 1.0)       sb.append("");
        else if(c == -1.0) sb.append("-");
        else if(b == Math.E) sb.append(c);
        else sb.append(c + " * "); // keep "0.69 * 2.0^x" readable
        
        String baseStr = (b == Math.E) ? "e" : String.valueOf(b);
        String exp     = (i != null) ? "(" + i.toString() + ")" : "x";

        sb.append(baseStr);
        sb.append("^");
        sb.append(exp);
        
        return sb.toString();
    }
}