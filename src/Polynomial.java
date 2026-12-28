/**
 * Represents a polynomial function using a list of coefficients
 * where the index corresponds to the power of x.
 * For example, [5.0, 2.0, 3.0] represents 3x^2 + 2x + 5.
 *
 * Supports exact symbolic differentiation and integration via
 * the power rule and reverse power rule respectively.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;
import java.lang.*;
public class Polynomial extends MathFunction
{
    // coefficient list where index i holds the coefficient for x^i
    // e.g. [5.0, 2.0, 3.0] = 3x^2 + 2x + 5
    private List<Double> c;

    /**
     * Constructs a Polynomial from a list of coefficients.
     * Index i in the list corresponds to the coefficient of x^i.
     * Uses LinkedList internally for efficient front insertion (used in getIntegral).
     * @param l list of coefficients, where index = power of x
     */
    public Polynomial(List<Double> l)
    {
        c = new LinkedList<>(l);
    }
    
    /**
     * Evaluates the polynomial at x by summing c[i] * x^i for all i.
     * Uses Math.pow() for exponentiation across all terms.
     * @param x the input value
     * @return the value of the polynomial at x
     */
    public double evaluate(double x)
    {
        double sum = 0;
        for(int i = 0; i < c.size(); i++)
        {
            // each term contributes coefficient * x^power
            sum += c.get(i) * Math.pow(x, i);
        }
        return sum;
    }

    /**
     * Returns the symbolic derivative using the power rule: d/dx[x^n] = n*x^(n-1).
     * Each coefficient c[i] becomes i*c[i] at index i-1.
     * The constant term (index 0) is dropped since its derivative is 0.
     * Example: 3x^2 + 2x + 5 → [5,2,3] → derivative [2,6] = 6x + 2
     * @return a new Polynomial representing f'(x)
     */
    public MathFunction getDerivative()
    {
        List<Double> deriv = new LinkedList<>();

        // start at i=1 to skip the constant term (derivative of constant = 0)
        for(int i = 1; i < c.size(); i++)
        {
            // power rule: coefficient at power i becomes i * coefficient at power i-1
            double d = i * c.get(i);
            deriv.add(d);
        }
        return new Polynomial(deriv);
    }

    /**
     * Returns the degree of this polynomial — the highest power with a non-zero coefficient.
     * Loops from the end of the list backward to find the first non-zero coefficient.
     * Example: [5.0, 0.0, 3.0] has degree 2 (the x^2 term is non-zero)
     * @return the degree of the polynomial, or 0 for the zero polynomial
     */
    public int degree()
    {
        // scan from highest power downward
        for(int i = c.size()-1; i >= 0; i--)
        {
            if(c.get(i) != 0.0) return i; // found highest non-zero term
        }
        return 0; // all coefficients are zero
    }

    /**
     * Returns the symbolic integral using the reverse power rule: integral of x^n dx = x^(n+1)/(n+1).
     * Each coefficient c[i] becomes c[i]/(i+1) at index i+1.
     * The constant of integration is set to 0.0 at index 0.
     * Example: 6x + 2 → [2,6] → integral [0,2,3] = 3x^2 + 2x + C (C=0)
     * @return a new Polynomial representing F(x) where F'(x) = this
     */
    public MathFunction getIntegral()
    {
        List<Double> integral = new LinkedList<>();

        // constant of integration, set to 0 by convention
        integral.add(0.0);

        for(int i = 0; i < c.size(); i++)
        {
            // reverse power rule: coefficient at power i becomes c[i]/(i+1) at power i+1
            double d = c.get(i) / (i + 1);
            integral.add(d);
        }
        
        return new Polynomial(integral);
    }
    
    /**
     * Returns the internal coefficient list.
     * Index i holds the coefficient for x^i.
     * Used by TaylorPolynomial and the static add() method.
     * @return the coefficient list (not a copy — handle with care)
     */
    public List<Double> getCoefficients()
    {
        return c;
    }

    /**
     * Adds two polynomials together and returns the result as a new Polynomial.
     * Handles polynomials of different degrees by treating missing coefficients as 0.
     * Example: (2x+1) + (x^2+3) = x^2 + 2x + 4
     * @param a the first polynomial
     * @param b the second polynomial
     * @return a new Polynomial representing a(x) + b(x)
     */
    public static Polynomial add(Polynomial a, Polynomial b) 
    {
        // result length matches the longer polynomial
        int maxLen = Math.max(a.c.size(), b.c.size());
        List<Double> result = new LinkedList<>();
        
        for(int i = 0; i < maxLen; i++) {
            // if one polynomial is shorter, treat missing coefficients as 0
            double valA = (i < a.getCoefficients().size()) ? a.getCoefficients().get(i) : 0.0;
            double valB = (i < b.getCoefficients().size()) ? b.getCoefficients().get(i) : 0.0;
            result.add(valA + valB);
        }
        return new Polynomial(result);
    }
   
    /**
     * Returns a human-readable string representation in descending power order.
     * Formatting rules:
     *   - Zero terms are skipped entirely
     *   - Coefficient 1.0 is omitted unless it's the constant term ("x^2" not "1x^2")
     *   - Negative coefficients use " - " separator instead of " + -"
     *   - Whole number coefficients show as integers (e.g. "3" not "3.0")
     *   - Non-integer coefficients show in scientific notation (e.g. "1.50e-01")
     *   - Returns "0" for the zero polynomial
     * Example: [5.0, 2.0, 3.0] → "3x^2 + 2x + 5"
     * @return string representation of the polynomial
     */
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        
        // iterate from highest power to lowest for standard math notation
        for(int i = c.size()-1; i >= 0; i--)
        {
            double coeff = c.get(i);
            
            // skip zero terms, they contribute nothing to the polynomial
            if(coeff == 0.0) continue;
            
            // handle sign separator between terms
            if(sb.length() > 0) {
                // not the first term, choose + or - separator
                sb.append(coeff > 0 ? " + " : " - ");
                coeff = Math.abs(coeff); // sign already handled above
            } else {
                // first term. prepend minus sign if negative
                if(coeff < 0) {
                    sb.append("-");
                    coeff = Math.abs(coeff);
                }
            }
            
            // only show coefficient if it's not 1 (unless constant term)
            // write "x^2" not "1x^2", but write "1" not "" for the constant
            if(coeff != 1.0 || i == 0) {
                if(coeff == Math.floor(coeff)) {
                    // whole number, show as int for cleanliness
                    sb.append((int) coeff);
                } else {
                    // decimal, trimmed; see formatDecimal
                    sb.append(formatDecimal(Math.abs(coeff)));
                }
            }
            
            // append the variable part based on power
            if(i > 1)       sb.append("x^" + i); // e.g. x^3
            else if(i == 1) sb.append("x");       // just x, not x^1
            // i == 0: constant term, no variable needed
        }
        
        // if nothing was appended, the polynomial is zero
        if(sb.length() == 0) return "0";
        return sb.toString();
    }

    /** Up to 6 decimals without trailing zeros; tiny values like 2.51e-08 stay scientific. */
    private static String formatDecimal(double d) {
        if(d < 0.001) return String.format("%.2e", d);
        return new java.math.BigDecimal(d).setScale(6, java.math.RoundingMode.HALF_UP)
                                          .stripTrailingZeros().toPlainString();
    }
}
