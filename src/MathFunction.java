
/**
 * Abstract base class representing a mathematical function.
 *
 * @author Jovan Nadar
 */
public abstract class MathFunction
{
    /** Evaluates this function at the given x value. */
    public abstract double evaluate(double x);
    /** Returns the symbolic derivative of this function as a new MathFunction. */
    public abstract MathFunction getDerivative();
    /** Returns the symbolic integral of this function as a new MathFunction. */
    public abstract MathFunction getIntegral();
    /** Returns a human-readable string representation of this function. */
    public abstract String toString();
    /**
     * Computes the numerical derivative of this function at x using the limit definition:
     * f'(x) ~ (f(x+h) - f(x)) / h where h = 1E-7.
     */
    public double numericalDerivative(double x) {
        double h = 1e-7;
        return (evaluate(x + h) - evaluate(x)) / h;
    }
}