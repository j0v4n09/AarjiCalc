/**
 * Represents a power expression of the form coefficient * base^exponent
 * where base is any MathFunction. Enables expressions like sec^2(x),
 * sin^3(x), or (x^2 + 1)^4.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
public class PowerFunction extends MathFunction {
    private MathFunction base;   // the function being raised to a power
    private double exponent;     // the power
    private double coefficient;  // scalar multiplier

    public PowerFunction(MathFunction base, double exponent) {
        this.base = base;
        this.exponent = exponent;
        this.coefficient = 1.0;
    }

    public PowerFunction(MathFunction base, double exponent, double coefficient) {
        this.base = base;
        this.exponent = exponent;
        this.coefficient = coefficient;
    }

    public double evaluate(double x) {
        return coefficient * Math.pow(base.evaluate(x), exponent);
    }

    /**
     * d/dx[f(x)^n] = n * f(x)^(n-1) * f'(x)   <- chain rule + power rule
     */
    public MathFunction getDerivative() {
        // n * f(x)^(n-1)
        MathFunction outerDeriv = new PowerFunction(base, exponent - 1,
                                                     coefficient * exponent);
        // multiply by inner derivative, chain rule
        if(base.getDerivative() != null) {
            return new CompositeFunction(outerDeriv, base.getDerivative(),
                                          Operation.MULTIPLY);
        }
        return outerDeriv; // no chain rule if derivative unavailable
    }

    /**
     * ∫f(x)^n dx — only solvable cleanly when base is x (plain variable)
     * For other bases falls back to null (Taylor handles it)
     */
    public MathFunction getIntegral() {
        // check if base is just plain x — Polynomial([0,1])
        if(base instanceof Polynomial) {
            Polynomial p = (Polynomial) base;
            if(p.degree() == 1 && p.getCoefficients().get(0) == 0.0
                               && p.getCoefficients().get(1) == 1.0) {
                // ∫x^-1 dx = ln(x), the one case the power rule misses
                if(exponent == -1.0) return new LogFunction(Math.E, coefficient);
                // ∫x^n dx = x^(n+1)/(n+1)
                return new PowerFunction(base, exponent + 1, coefficient / (exponent + 1));
            }
        }
        return null; // Taylor fallback
    }

    public String toString() {
        String coeffStr = "";
        if(coefficient == -1.0) coeffStr = "-";
        else if(coefficient != 1.0) {
            if(coefficient == Math.floor(coefficient))
                coeffStr = String.valueOf((int) coefficient);
            else
                coeffStr = String.valueOf(coefficient);
        }

        String expStr = (exponent == Math.floor(exponent)) ?
            String.valueOf((int) exponent) : String.valueOf(exponent);

        return coeffStr + "(" + base.toString() + ")^" + expStr;
    }
}