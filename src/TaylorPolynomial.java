/**
 * Computes a Taylor or Maclaurin series approximation of any MathFunction by repeatedly
 * differentiating to find coefficients a = f⁽ⁿ⁾(a) / n!.
 *
 * @author Jovan Nadar
 */

import java.util.*;
public class TaylorPolynomial extends MathFunction
{
    // instance variables - replace the example below with your own
    private MathFunction f;
    private double center;
    private List<Double> coefficients;
    private int currentTerms;
    private Map<Integer, Long> factCache;

     /** Constructs a Taylor series approximation centered at the given point. */
    public TaylorPolynomial(MathFunction function, int nTerms, double center)
    {
        // initialise instance variables
        this.center = center;
        factCache = new HashMap<>();
        f = function;
        coefficients = new ArrayList<>();
        for(int i = 0; i < nTerms; i++) addTerm();
    }

    /** Constructs a Maclaurin series (center = 0). */

    public TaylorPolynomial(MathFunction function, int nTerms) {
        this(function, nTerms, 0.0); // default center = 0
    }

    public int getCurrentTerms() { return currentTerms; }

    public double evaluate(double x) {
        if(currentTerms > 0) {
        double err = errorBound(x, currentTerms - 1);
        if(!Double.isNaN(err) && err > 1e-3) {
            throw new ConvergenceError(
                "Approximation error too large at x=" + x +
                " (error bound=" + err + ", try more terms)");
        }
        }
        return getCurrentApprox().evaluate(x);
    }

    public MathFunction getDerivative() {
        return getCurrentApprox().getDerivative();
    }

    public MathFunction getIntegral() {
        return getCurrentApprox().getIntegral();
    }

    public String toString() {
        return getCurrentApprox().toString();
    }

    /**
     * Estimates the Taylor remainder error bound at x using: LaGrange Error Bound: |Rn(x)|
     * <= M * |x-center|^(n+1) / (n+1)! where M = |f⁽ⁿ⁺¹⁾(x)| estimated numerically.
     */

    public double errorBound(double x, int n) {
        // get (n+1)th derivative numerically
        MathFunction current = f;
        for(int i = 0; i <= n; i++) {
            current = current.getDerivative();
            if(current == null) return Double.NaN;
        }
        double M = Math.abs(current.evaluate(x)); // rough estimate
        return M * Math.pow(Math.abs(x - center), n+1) / factorial(n+1);
    }

    /**
     * Builds a TaylorPolynomial by adding terms until the error bound falls below the given
     * tolerance, or until 50 terms are reached.
     */

    public static TaylorPolynomial buildUntilAccurate(MathFunction f, double center,double x, double tolerance) {
        TaylorPolynomial t = new TaylorPolynomial(f, 0, center);
        int maxTerms = 50; // safety cap
        for(int i = 0; i < maxTerms; i++) {
            t.addTerm();
            if(t.errorBound(x, i) < tolerance) break;
        }
        return t;
    }

    /** Computes the nth Taylor coefficient: f⁽ⁿ⁾(center) / n! */

    public double computeCoefficient(int n)
    {
        MathFunction current = f;
        for(int i = 0; i<n; i++)
        {
            current = current.getDerivative();
            if(current == null) return 0.0;
        }
        double ret = current.evaluate(center)/factorial(n);

        return ret;
    }

    /** Computes n! using a cached and recursive implementation. */

    public long factorial(int n)
    {
        if(factCache.containsKey(n)) return factCache.get(n);
        else if(n == 0) return 1;

        long fNew =  n * factorial(n-1);
        factCache.put(n, fNew);

        return fNew;
    }

    /**
     * Computes the definite integral from a to b using the polynomial antiderivative: F(b)
     * - F(a) where F = getCurrentApprox().getIntegral().
     */

    public double definiteIntegral(double a, double b, int numTerms)
    {
        while(currentTerms < numTerms) addTerm();
        Polynomial approx = getCurrentApprox();
        Polynomial integrated = (Polynomial) approx.getIntegral();
        try{
            return integrated.evaluate(b) - integrated.evaluate(a);
        } catch(MathError e){
            return Double.NaN;
        }

    }

    /** Returns the numerical derivative at a given input. */
    public double derivative(double x)
    {
        double h = Math.pow(10, -7);
        double res =  (f.evaluate(x+h) - f.evaluate(x))/h;

        return res;
    }

    /** Adds the next term to the series, incrementing currentTerms. */
    public void addTerm()
    {
        double coeff = computeCoefficient(currentTerms);
        coefficients.add(coeff);
        currentTerms++;
    }

    /**
     * Helper method that uses binomial theorem to convert Taylor Series into something
     * representatble
     */
    private long binomial(int n, int k)
    {
        return factorial(n) / (factorial(k) * factorial(n-k));
    }

    private Polynomial expandShift(int n)
    {
        List<Double> coeffs = new ArrayList<>(Collections.nCopies(n+1, 0.0));
        for(int k = 0; k<=n; k++)
        {
            double coeff = binomial(n, k) * Math.pow(-center, n-k);
            coeffs.set(k, coeff);
        }
        return new Polynomial(coeffs);
    }


    private Polynomial scalePolynomial(Polynomial p, double scalar)
    {
        List<Double> scaled = new ArrayList<>();
        for(double coeff : p.getCoefficients())
        {
            scaled.add(coeff*scalar);
        }
        return new Polynomial(scaled);
    }

    /** Returns the current partial sum as a Polynomial in standard form. */

    public Polynomial getCurrentApprox()
    {
        if(center == 0)
        {
            return new Polynomial(coefficients);
        }

        Polynomial result = new Polynomial(Arrays.asList(0.0));
        for(int n = 0; n < currentTerms; n++)
        {
            Polynomial shifted = expandShift(n);

            Polynomial scaled = scalePolynomial(shifted, coefficients.get(n));

            result = Polynomial.add(result, scaled);

        }
        return result;

    }


}
