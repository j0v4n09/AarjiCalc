/**
 * Represents a logarithmic function of the form c * log_b(x) or c * log_b(g(x)).
 *
 * @author Jovan Nadar
 */
import java.util.*;
import java.lang.*;
public class LogFunction extends MathFunction {

    private double b;           // logarithm base (Math.E = natural log)
    private double coefficient; // scalar multiplier out front
    private MathFunction inner; // optional inner function for compositions like ln(x^2)

    /** Simple constructor for c * log_b(x) with no inner function. */
    public LogFunction(double base, double coefficient)
    {
        b = base;
        this.coefficient = coefficient;
    }

    /** Constructor for compositions like c * ln(g(x)). */
    public LogFunction(double base, double coefficient, MathFunction inner)
    {
        this(base, coefficient);
        this.inner = inner;
    }

    /** Evaluates c * log_b(inner(x)) or c * log_b(x). */
    public double evaluate(double x) {
        double input = (inner != null) ? inner.evaluate(x) : x;

        if(input <= 0) throw new DomainError("Logarithm undefined for input=" + input);

        if(b == Math.E) return coefficient * Math.log(input);
        else return coefficient * Math.log(input) / Math.log(b);
    }

    /** Returns the symbolic derivative. */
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

    /** Returns the symbolic integral when there's no inner function. */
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

        // other composition integrals are too complex for symbolic approach, Taylor handles
        // it
        return null;
    }

    /** Returns a string like "ln(x)", "2ln(x^2)", or "log_10(x)". */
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