/**
 * Represents a logarithmic function of the form c * log_b(x) or c * log_b(g(x)).
 * Supports any base, with Math.E giving the natural log (ln).
 *
 * The inner function field allows compositions like ln(x^2) or log(sin(x)).
 * Derivative uses the 1/x rule, adjusted for base and chain rule.
 * Integral of ln(x) = x*ln(x) - x, built using CompositeFunction.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;
import java.lang.*;
public class LogFunction extends MathFunction {

    private double b;           // logarithm base (Math.E = natural log)
    private double coefficient; // scalar multiplier out front
    private MathFunction inner; // optional inner function for compositions like ln(x^2)

    /**
     * Simple constructor for c * log_b(x) with no inner function.
     * Use Math.E as the base for natural log.
     */
    public LogFunction(double base, double coefficient) 
    {
        b = base;
        this.coefficient = coefficient;
    }

    /**
     * Constructor for compositions like c * ln(g(x)).
     * The inner function gets evaluated first, then the log is applied.
     */
    public LogFunction(double base, double coefficient, MathFunction inner) 
    { 
        this(base, coefficient);
        this.inner = inner;
    }

    /**
     * Evaluates c * log_b(inner(x)) or c * log_b(x).
     * Throws a DomainError if the input is zero or negative
     * you can't take the log of a non-positive number.
     * Uses change-of-base formula for non-natural logs: log_b(x) = ln(x)/ln(b)
     */
    public double evaluate(double x) {
        double input = (inner != null) ? inner.evaluate(x) : x;
        
        if(input <= 0) throw new DomainError("Logarithm undefined for input=" + input);

        // Math.log() is natural log — use change-of-base for other bases
        if(b == Math.E) return coefficient * Math.log(input);
        else return coefficient * Math.log(input) / Math.log(b);
    }

    /**
     * Returns the symbolic derivative.
     *
     * For ln(x): d/dx = 1/x
     * For log_b(x): d/dx = 1/(x*ln(b)) extra ln(b) from change-of-base
     *
     * For linear inner functions like ln(2x), the chain rule factor (2)
     * cancels with the denominator, so d/dx[ln(ax)] = 1/x regardless of a.
     *
     * For general non-linear inner: returns f'(x)/f(x) using CompositeFunction.
     */
    public MathFunction getDerivative() 
    {
        // d/dx[c * log_b(u)] = (c / ln b) * u' / u
        double scale = (b == Math.E) ? coefficient : coefficient / Math.log(b);
        MathFunction constant = new Polynomial(Arrays.asList(scale));
        if(inner == null)
        {
            return new CompositeFunction(constant, new Polynomial(Arrays.asList(0.0, 1.0)), Operation.DIVIDE);
        }
        MathFunction top = inner.getDerivative();
        if(scale != 1.0) top = new CompositeFunction(constant, top, Operation.MULTIPLY);
        return new CompositeFunction(top, inner, Operation.DIVIDE);
    }

    /**
     * Returns the symbolic integral when there's no inner function.
     *
     * integral of ln(x)dx = x*ln(x) - x
     * integral of log_b(x)dx = x*log_b(x) - x/ln(b)
     *
     * These are built as CompositeFunction trees so they can be evaluated
     * and differentiated just like any other MathFunction.
     *
     * If there's an inner function, returns null, Taylor handles it.
     */
    public MathFunction getIntegral() 
    {
        List<Double> x = new ArrayList<>();
        x.add(0.0);
        x.add(1.0); // represents the polynomial x

        if(inner == null)
        {
            // second term coefficient: 1 for ln, 1/ln(b) for other bases
            double secondCoeff = (b == Math.E) ? coefficient : coefficient / Math.log(b);
            List<Double> xScaled = new ArrayList<>();
            xScaled.add(0.0);
            xScaled.add(secondCoeff); // secondCoeff * x

            // builds x*ln(x) - secondCoeff*x as a CompositeFunction tree
            return new CompositeFunction(
                new CompositeFunction(new Polynomial(x), new LogFunction(b, coefficient), Operation.MULTIPLY),
                new Polynomial(xScaled),
                Operation.SUBTRACT
            );
        }
        
        // linear inner function u = ax+b: integral is (u*log(u) - u/ln(b)) / a
        if(CompositeFunction.isLinear(inner) && inner.evaluate(1) != inner.evaluate(0))
        {
            double a = inner.evaluate(1) - inner.evaluate(0); // slope
            double k = (b == Math.E) ? coefficient : coefficient / Math.log(b);
            return new CompositeFunction(
                new CompositeFunction(inner, new LogFunction(b, coefficient / a, inner), Operation.MULTIPLY),
                new CompositeFunction(new Polynomial(Arrays.asList(k / a)), inner, Operation.MULTIPLY),
                Operation.SUBTRACT
            );
        }

        // other composition integrals are too complex for symbolic approach — Taylor handles it
        return null;
    }

    /**
     * Returns a string like "ln(x)", "2ln(x^2)", or "log_10(x)".
     * Skips the coefficient if it's 1, shows "-" for -1.
     */
    public String toString() {
        String arg     = (inner != null) ? inner.toString() : "x";
        String baseStr = (b == Math.E) ? "ln" : "log_" + b;
        String ce      = coefficient == 1.0 ? "" : (coefficient == -1.0 ? "-" : String.valueOf(coefficient));
        
        StringBuilder sb = new StringBuilder();
        sb.append(ce);
        sb.append(baseStr + "(" + arg + ")");
        
        return sb.toString();
    }
}