/**
 * Computes a Taylor or Maclaurin series approximation of any MathFunction
 * by repeatedly differentiating to find coefficients a = f⁽ⁿ⁾(a) / n!.
 *
 * Extends MathFunction so it can be used anywhere a MathFunction is expected.
 * Supports adaptive term expansion, error bound estimation, and definite
 * integration via polynomial antiderivatives.
 *
 * A Maclaurin series is a Taylor series centered at 0.
 * For center != 0, uses binomial expansion (via binomial theorem) of (x-a)^n to convert to
 * standard polynomial form.
 *
 * @author Jovan Nadar
 * @version 1.0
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

     /**
     * Constructs a Taylor series approximation centered at the given point.
     * Immediately computes nTerms terms of the series.
     * @param function the function to approximate
     * @param nTerms the number of terms to compute initially
     * @param center the center point a (0 for Maclaurin)
     */
    public TaylorPolynomial(MathFunction function, int nTerms, double center)
    {
        // initialise instance variables
        this.center = center;
        factCache = new HashMap<>();
        f = function;
        coefficients = new ArrayList<>();
        for(int i = 0; i < nTerms; i++) addTerm();
    }
    
    /**
     * Constructs a Maclaurin series (center = 0).
     * @param function the function to approximate
     * @param nTerms the number of terms to compute initially
     */
    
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
     * Estimates the Taylor remainder error bound at x using:
     * LaGrange Error Bound: |Rn(x)| ≤ M * |x-center|^(n+1) / (n+1)!
     * where M = |f⁽ⁿ⁺¹⁾(x)| estimated numerically.
     * Returns Double.NaN if the derivative chain breaks.
     * @param x the evaluation point
     * @param n the current number of terms
     * @return estimated upper bound on approximation error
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
     * Builds a TaylorPolynomial by adding terms until the error bound
     * falls below the given tolerance, or until 50 terms are reached.
     * @param f the function to approximate
     * @param center the expansion center
     * @param x the point at which to check error
     * @param tolerance the desired accuracy
     * @return a TaylorPolynomial with sufficient terms for the given tolerance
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

    /**
     * Computes the nth Taylor coefficient: f⁽ⁿ⁾(center) / n!
     * Returns 0.0 if the nth derivative is not computable (returns null).
     * @param n the term index
     * @return the nth Taylor coefficient
     */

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
    
    /**
     * Computes n! using a cached and recursive implementation.
     * Results are stored in factCache to avoid recomputation.
     * @param n the non-negative integer to compute factorial for
     * @return n!
     */
    
    public long factorial(int n)
    {
        if(factCache.containsKey(n)) return factCache.get(n);
        else if(n == 0) return 1;
        
        long fNew =  n * factorial(n-1);
        factCache.put(n, fNew);
        
        return fNew;
    }
    
    /**
     * Computes the definite integral from a to b using the polynomial
     * antiderivative: F(b) - F(a) where F = getCurrentApprox().getIntegral(). (Fundamental Theorem of Calculus)
     * Expands series to numTerms if needed.
     * @param a lower bound
     * @param b upper bound
     * @param numTerms minimum terms to use
     * @return approximate value of ∫[a,b] f(x)dx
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
    
    /**
     * Returns the numerical derivative at a given input.
     * @params x input
     * @return the numberical derivative
     */
    public double derivative(double x)
    {
        double h = Math.pow(10, -7);
        double res =  (f.evaluate(x+h) - f.evaluate(x))/h;
        
        return res;
    }
    
    /**
     * Adds the next term to the series, incrementing currentTerms.
     * Calls computeCoefficient(currentTerms) and appends to the list.
     */
    public void addTerm()
    {
        double coeff = computeCoefficient(currentTerms);
        coefficients.add(coeff);
        currentTerms++;
    }
    
    /**
     * Helper method that uses binomial theorem to convert Taylor Series into something representatble
     * @return currentTerms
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
    
    /**
     * Returns the current partial sum as a Polynomial in standard form.
     * For center=0: coefficients list maps directly to Polynomial.
     * For center!=0: uses binomial expansion of (x-a)^n for each term.
     * @return the current Taylor approximation as a Polynomial
     */
    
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
