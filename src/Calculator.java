
/**
 * Static utility class providing the main calculus operations.
 * Acts as the glue between the symbolic class hierarchy and
 * Taylor series fallback for functions without closed-form antiderivatives.
 *
 * All methods are static — no instantiation needed.
 * Symbolic operations are always attempted first; Taylor fallback
 * is used automatically when symbolic returns null.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;

public class Calculator {
    
    /**
     * Returns the symbolic derivative of f.
     * Delegates to f.getDerivative() — returns null if not computable.
     * @param f the function to differentiate
     * @return f'(x) as a MathFunction, or null
     */
    
    public static MathFunction differentiate(MathFunction f) {
        MathFunction result = f.getDerivative();
        if(result == null) throw new UndefinedDerivativeError(
            "No symbolic derivative for " + f.toString());
        return result;
    }
    
    /**
     * Returns the integral of f. Uses the symbolic answer when there is one.
     * Otherwise builds the Taylor series of f at 0 and integrates that term by term,
     * so the result is an approximation that is best near x = 0.
     * Throws a MathError if f has no usable series at 0 (like x*ln(x)).
     */
    
    public static MathFunction integrate(MathFunction f) {
        return integrate(f, 10);
     }
    public static MathFunction integrate(MathFunction f, int taylorTerms) {
        MathFunction result = f.getIntegral();
        if(result != null) return result;

        // derivatives of a product or quotient grow very fast, so stop adding
        // terms once they get too slow instead of running out of memory
        TaylorPolynomial t = new TaylorPolynomial(f, 0, 0);
        long start = System.nanoTime();
        try {
            while(t.getCurrentTerms() < taylorTerms) {
                t.addTerm();
                if(System.nanoTime() - start > 50_000_000L) break;
            }
            for(double c : t.getCurrentApprox().getCoefficients())
                if(Double.isNaN(c) || Double.isInfinite(c))
                    throw new ConvergenceError("No Taylor series at 0 for " + f);
        } catch(NullPointerException e) {
            throw new ConvergenceError("No Taylor series at 0 for " + f);
        }
        return t.getIntegral();
    }
    
    // Numeric derivative at a point
    public static double derivativeAt(MathFunction f, double x) {
        return f.numericalDerivative(x); 
    }
    
    // Numeric definite integral [a, b]
    
    public static double definiteIntegral(MathFunction f, double a, double b) {
        return definiteIntegral(f, a, b, 10);
    }
    public static double definiteIntegral(MathFunction f, double a, double b, int terms) {
        // check for asymptotes first
        if(likelyDiverges(f, a, b)) return Double.NaN;
        
        MathFunction antideriv = f.getIntegral();
        if(antideriv != null) {
            try {
                return antideriv.evaluate(b) - antideriv.evaluate(a);
            } catch(MathError e) {
                // like ln(x) for negative x: f is fine here, so add it up numerically below
            }
        }
        // no symbolic antiderivative: use a very fine midpoint Riemann sum
        return riemannSum(f, a, b, 10000, RiemannType.MID);
    }

    // helper
    private static boolean likelyDiverges(MathFunction f, double a, double b) {
        int checks = 200;
        double step = (b - a) / checks;
        for(int i = 0; i <= checks; i++) {
            double x = a + i * step;
            try {
                double y = f.evaluate(x);
                if(Double.isNaN(y) || Double.isInfinite(y) || 
                   Math.abs(y) > 1e6) return true;
            } catch(MathError e) {
                return true; // domain error = diverges
            }
        }
        return false;
    }
    
    /**
     * Computes a Riemann sum approximation of ∫[a,b] f(x)dx using n rectangles.
     * @param f the function
     * @param a lower bound
     * @param b upper bound
     * @param n number of rectangles
     * @param type LEFT, RIGHT, or MID sample point selection
     * @return Riemann sum approximation
     */
    public static double riemannSum(MathFunction f, double a, double b, int n, RiemannType type) {
        double width = (b - a) / n;
        double sum = 0;
        int validCount = 0;
        for(int i = 0; i < n; i++) {
            double sampleX;
            if(type == RiemannType.LEFT)        sampleX = a + i * width;
            else if(type == RiemannType.RIGHT)  sampleX = a + (i+1) * width;
            else                                sampleX = a + (i+0.5) * width;
    
            try {
                double y = f.evaluate(sampleX);
                if(!Double.isNaN(y) && !Double.isInfinite(y) && 
                   Math.abs(y) < 1e6) {
                    sum += y * width;
                    validCount++;
                } else {
                    return Double.NaN; // asymptote detected
                }
            } catch(MathError e) {
                return Double.NaN; // domain error
            }
        }
        return sum;
    }
    
    /**
     * Computes the slope of the secant line through (x, f(x)) and (x+h, f(x+h)).
     * As h → 0, this approaches f'(x).
     * @param f the function
     * @param x the base point
     * @param h the horizontal distance
     * @return slope of the secant line
     */
    
    public static double secantSlope(MathFunction f, double x, double h) {
        return (f.evaluate(x + h) - f.evaluate(x)) / h;
        // limit definition of derivative
    }
    
    /**
     * Returns the signed error between a Riemann sum and the Taylor integral.
     * Positive means Riemann overestimates; negative means underestimate.
     * @param f the function
     * @param a lower bound
     * @param b upper bound
     * @param n number of rectangles
     * @param type Riemann type
     * @param taylorTerms Taylor terms for exact value
     * @return riemannSum - definiteIntegral
     */
    public static double riemannError(MathFunction f, double a, double b, int n, 
                                       RiemannType type, int taylorTerms) {
        double riemann = riemannSum(f, a, b, n, type);
        double exact = definiteIntegral(f, a, b, taylorTerms);
        return riemann-exact;
    }
}