/**
 * Represents a trigonometric function like sin(x), cos(x), tan(x), etc.
 * Supports all six trig functions with an optional coefficient and an optional
 * inner function for compositions like sin(x^2) or 2cos(3x+1).
 *
 * Derivatives for sin and cos use a cycle map since they follow a clean pattern.
 * Tan, sec, csc, and cot have their own derivative formulas using CompositeFunction.
 * Chain rule fires automatically whenever an inner function is present.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;
import java.lang.*;

public class TrigFunction extends MathFunction
{
    private Trig t;          // which trig function this is (SIN, COS, TAN, etc.)
    private Mode m;          // DEGREE or RADIAN — affects how x is interpreted
    private MathFunction inner;      // inner function for compositions like sin(x^2)
    private double coefficient;      // scalar multiplier — e.g. 2 for 2sin(x)

    // these two maps encode the sin/cos derivative cycle:
    // SIN -> COS (with sign +1), COS -> SIN (with sign -1)
    // the sign map is separate so we know when to flip the coefficient
    private static final Map<Trig, Trig> derivativeType = new HashMap<>();
    private static final Map<Trig, Double> derivativeSign = new HashMap<>();

    static {
        // sin differentiates to cos, cos differentiates to -sin
        derivativeType.put(Trig.SIN, Trig.COS);   
        derivativeType.put(Trig.COS, Trig.SIN);           
        derivativeSign.put(Trig.SIN, 1.0);   // d/dx[sin] = +cos      
        derivativeSign.put(Trig.COS, -1.0);  // d/dx[cos] = -sin
    }

    /**
     * Basic constructor — coefficient defaults to 1, no inner function.
     * Use this for plain sin(x), cos(x), etc.
     */
    public TrigFunction(Trig trig, Mode m)
    {
        t = trig;
        this.m = m;
        coefficient = 1;
    }

    /**
     * Constructor with a custom coefficient.
     * For example, 2sin(x) would use coefficient=2.
     */
    public TrigFunction(Trig trig, Mode m, double c)
    {
        this(trig, m);
        coefficient = c;
    }

    /**
     * Full constructor for compositions like sin(x^2) or 3cos(2x+1).
     * The inner function is evaluated first, then the trig function is applied to the result.
     */
    public TrigFunction(Trig trig, Mode m, double c, MathFunction inner) {
        this(trig, m, c);
        this.inner = inner;
    }
    
    /**
     * Evaluates the trig function at x.
     * If there's an inner function, that gets evaluated first and its result
     * is passed to the trig function — this is how compositions work.
     * If there's no inner function, x is just converted from degrees to radians
     * (or left alone if already in radians) before being passed in.
     *
     * Also throws warnings before computing if we're near an asymptote —
     * for example csc(0) is undefined since sin(0) = 0.
     */
    public double evaluate(double x)
    {
        // if there's an inner function, evaluate it first (e.g. x^2 in sin(x^2))
        // otherwise just convert the angle based on degree/radian mode
        double num = (inner != null) ? inner.evaluate(x) : convertAngle(x);
        
        // check for asymptotes before computing, throw warnings early
        // so the graphing code can catch them and skip undefined points
        if(this.t == Trig.CSC && Math.abs(Math.sin(num)) < 1e-10)
            throw new NumericalInstabilityWarning("csc undefined near x=" + x);
        if(this.t == Trig.SEC && Math.abs(Math.cos(num)) < 1e-10)
            throw new NumericalInstabilityWarning("sec undefined near x=" + x);
        if(this.t == Trig.COT && Math.abs(Math.sin(num)) < 1e-10)
            throw new NumericalInstabilityWarning("cot undefined near x=" + x);
        if(this.t == Trig.TAN && Math.abs(Math.cos(num)) < 1e-10)
            throw new NumericalInstabilityWarning("tan undefined near x=" + x);

        // compute the trig value and scale by coefficient
        if(this.t == Trig.SIN) return coefficient * Math.sin(num);
        else if(this.t == Trig.COS) return coefficient * Math.cos(num);
        else if(this.t == Trig.TAN) return coefficient * Math.tan(num);
        else if(this.t == Trig.CSC) return coefficient / Math.sin(num);
        else if(this.t == Trig.SEC) return coefficient / Math.cos(num);
        else if(this.t == Trig.COT) return coefficient / Math.tan(num);
        else return 0.0;
    }
    
    /**
     * Converts x to radians if the mode is DEGREE, otherwise leaves it alone.
     * Math.sin() and friends always expect radians, so this has to happen
     * before we pass anything to them.
     */
    private double convertAngle(double x)
    {
        if(m == Mode.DEGREE) return Math.toRadians(x);
        else return x;
    }

    /**
     * Returns the symbolic derivative of this trig function.
     *
     * For sin and cos we use the cycle map since their derivatives follow
     * a clean repeating pattern. For tan, cot, csc, and sec the formulas
     * are more involved and use CompositeFunction and PowerFunction.
     *
     * Chain rule is applied automatically if there's an inner function
     * the result gets multiplied by inner.getDerivative() via CompositeFunction.
     */
    public MathFunction getDerivative() {

        // sin and cos derivatives, handled by the cycle map
        if(derivativeType.containsKey(t)) {
            Trig newType = derivativeType.get(t);
            double newCoeff = coefficient * derivativeSign.get(t); // flip sign if needed
            
            if(inner != null) {
                // chain rule: d/dx[f(g(x))] = f'(g(x)) * g'(x)
                MathFunction outerDeriv = new TrigFunction(newType, m, newCoeff, inner);
                return new CompositeFunction(outerDeriv, inner.getDerivative(), Operation.MULTIPLY);
            }
            
            return new TrigFunction(newType, m, newCoeff);
        }

        // d/dx[tan(x)] = sec^2(x)
        // using PowerFunction here instead of sec*sec so toString() looks cleaner
        else if(t == Trig.TAN) {
            MathFunction sec = new TrigFunction(Trig.SEC, m, coefficient, inner);
            MathFunction outerDeriv = new PowerFunction(sec, 2.0, coefficient);
            if(inner != null) {
                return new CompositeFunction(outerDeriv, inner.getDerivative(), 
                                             Operation.MULTIPLY);
            }
            return outerDeriv;
        }
        
        // d/dx[cot(x)] = -csc^2(x)
        else if(t == Trig.COT) {
            MathFunction csc = new TrigFunction(Trig.CSC, m, coefficient, inner);
            MathFunction outerDeriv = new PowerFunction(csc, 2.0, -coefficient); // negative!
            if(inner != null) {
                return new CompositeFunction(outerDeriv, inner.getDerivative(),
                                             Operation.MULTIPLY);
            }
            return outerDeriv;
        }

        // d/dx[csc(x)] = -csc(x)cot(x)
        else if(t == Trig.CSC) {
            MathFunction csc = new TrigFunction(Trig.CSC, m, coefficient, inner);
            MathFunction cot = new TrigFunction(Trig.COT, m, -1.0, inner); // -1 handles the negative
            MathFunction outerDeriv = new CompositeFunction(csc, cot, Operation.MULTIPLY);
            if(inner != null) {
                return new CompositeFunction(outerDeriv, inner.getDerivative(), Operation.MULTIPLY);
            }
            return outerDeriv;  
        }

        // d/dx[sec(x)] = sec(x)tan(x)
        else if(t == Trig.SEC) {
            MathFunction sec = new TrigFunction(Trig.SEC, m, coefficient, inner);
            MathFunction tan = new TrigFunction(Trig.TAN, m, 1.0, inner);
            MathFunction outerDeriv = new CompositeFunction(sec, tan, Operation.MULTIPLY);
            if(inner != null) {
                return new CompositeFunction(outerDeriv, inner.getDerivative(), Operation.MULTIPLY);
            }
            return outerDeriv;
        }

        // Taylor series picks up anything that returns null
        return null;
    }

    /**
     * Returns the symbolic integral of this trig function where possible.
     *
     * For sin and cos we reverse the cycle map, since if d/dx[f] = g,
     * then integral of g = f. We search for which key maps to our current type
     * and use that as the antiderivative.
     *
     * For linear inner functions like sin(2x), we apply u-substitution:
     * integral of sin(ax)dx = -cos(ax)/a — dividing the coefficient by the slope.
     *
     * For tan: integral of tan(x)dx = -ln|cos(x)|
     * For cot: integral of cot(x)dx = ln|sin(x)|
     * For sec and csc: too complex, returns null and lets Taylor handle it.
     */
    public MathFunction getIntegral() {

        // reverse the cycle map to find the antiderivative of sin/cos
        for(Map.Entry<Trig, Trig> entry : derivativeType.entrySet()) {
            if(entry.getValue() == t) {
                Trig newType = entry.getKey();
                double newSign = derivativeSign.get(entry.getKey());
                
                if(inner != null) {
                    // linear inner function — use u-substitution
                    // integral of f(ax+b)dx = F(ax+b)/a where a is the slope
                    if(inner instanceof Polynomial && ((Polynomial)inner).degree() == 1) {
                        double k = inner.getDerivative().evaluate(0); // slope of linear inner
                        return new TrigFunction(newType, m, (coefficient * newSign) / k, inner);
                    }

                    // composite inner that might still be linear
                    // for example, (x - 2) has derivative 1, so u-sub still works
                    if(inner instanceof CompositeFunction) {
                        double k = inner.getDerivative().evaluate(0); 
                        if(k != 0) {
                            return new TrigFunction(newType, m, (coefficient * newSign) / k, inner);
                        }
                    }

                    // non-linear inner, no clean closed form, Taylor handles it
                    return null;
                }
                
                // no inner function, straightforward antiderivative
                return new TrigFunction(newType, m, coefficient * newSign);
            }
        }

        // integral of tan(x)dx = -ln|cos(x)|
        // this comes from the substitution u = cos(x)
        if(t == Trig.TAN) {
            MathFunction cosX = new TrigFunction(Trig.COS, m);
            return new LogFunction(Math.E, -1.0 * coefficient, cosX);
        }

        // integral of cot(x)dx = ln|sin(x)|
        // same idea, substitution u = sin(x)
        else if(t == Trig.COT) {
            MathFunction sinX = new TrigFunction(Trig.SIN, m);
            return new LogFunction(Math.E, coefficient, sinX);
        }

        // sec and csc integrals involve ln|sec+tan| and ln|csc+cot|
        // too complex to implement symbolically right now — Taylor handles these
        else if(t == Trig.SEC || t == Trig.CSC) {
            return null;
        }

        return null;
    }

    /** Returns the scalar multiplier for this trig function. */
    public double getCoefficient() { return coefficient; }

    /** Returns which trig function this is (SIN, COS, TAN, etc.). */
    public Trig getTrig() { return t; }

    /**
     * Returns a readable string like "2sin(x^2)" or "-cos(x)".
     * Skips the coefficient if it's 1, shows "-" if it's -1,
     * and shows it as an integer if it's a whole number.
     * The argument shows the inner function if there is one, otherwise just "x".
     */
    public String toString()
    {
        StringBuilder sb = new StringBuilder("");
        String arg = (inner != null) ? inner.toString() : "x";
        
        // format coefficient, skip 1, show - for -1, int for whole numbers
        if(coefficient == 1.0) sb.append("");
        else if(coefficient == -1.0) sb.append("-");
        else if(coefficient == Math.floor(coefficient)) sb.append((int) coefficient);
        else sb.append(coefficient);
        
        // append the trig function name with its argument
        if(this.t == Trig.SIN)      sb.append("sin(" + arg + ")");
        else if(this.t == Trig.COS) sb.append("cos(" + arg + ")");
        else if(this.t == Trig.TAN) sb.append("tan(" + arg + ")");
        else if(this.t == Trig.CSC) sb.append("csc(" + arg + ")");
        else if(this.t == Trig.SEC) sb.append("sec(" + arg + ")");
        else                         sb.append("cot(" + arg + ")");
        
        return sb.toString();
    }
    
    /**
     * Two TrigFunctions are equal if they have the same type and coefficient.
     * This is needed for HashMap to work correctly when TrigFunction is used as a key.
     */
    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof TrigFunction)) return false;
        TrigFunction other = (TrigFunction) obj;
        return t == other.getTrig() && Double.compare(coefficient, other.getCoefficient()) == 0;
    }
    
    /**
     * Hash code based on trig type and coefficient.
     * Must be consistent with equals() — if two objects are equal,
     * they must have the same hash code.
     */
    @Override
    public int hashCode() 
    {
        return Objects.hash(t, coefficient);
    }
}