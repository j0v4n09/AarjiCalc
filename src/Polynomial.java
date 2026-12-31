/**
 * Represents a polynomial function using a list of coefficients where the index corresponds
 * to the power of x.
 *
 * @author Jovan Nadar
 */
import java.util.*;
import java.lang.*;
public class Polynomial extends MathFunction
{
    // coefficient list where index i holds the coefficient for x^i
    // e.g. [5.0, 2.0, 3.0] = 3x^2 + 2x + 5
    private List<Double> c;

    /** Constructs a Polynomial from a list of coefficients. */
    public Polynomial(List<Double> l)
    {
        c = new LinkedList<>(l);
    }

    /** Evaluates the polynomial at x by summing c[i] * x^i for all i. */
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

    /** Returns the symbolic derivative using the power rule: d/dx[x^n] = n*x^(n-1). */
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
     * Returns the degree of this polynomial, the highest power with a non-zero coefficient.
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
     * Returns the symbolic integral using the reverse power rule: integral of x^n dx =
     * x^(n+1)/(n+1).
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

    /** Returns the internal coefficient list. */
    public List<Double> getCoefficients()
    {
        return c;
    }

    /** Adds two polynomials together and returns the result as a new Polynomial. */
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

    /** Returns a human-readable string representation in descending power order. */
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
        }

        // if nothing was appended, the polynomial is zero
        if(sb.length() == 0) return "0";
        return sb.toString();
    }

    /**
     * Up to 6 decimals without trailing zeros; tiny values like 2.51e-08 stay scientific.
     */
    private static String formatDecimal(double d) {
        if(d < 0.001) return String.format("%.2e", d);
        return new java.math.BigDecimal(d).setScale(6, java.math.RoundingMode.HALF_UP)
                                          .stripTrailingZeros().toPlainString();
    }
}
