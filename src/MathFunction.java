
/**
 * Abstract base class representing a mathematical function.
 * All function types (Polynomial, TrigFunction, etc.) extend this class
 * and inherit numerical methods like numericalDerivative().
 * The abstract methods enforce a unified interface for evaluation,
 * symbolic differentiation, symbolic integration, and string representation.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
public abstract class MathFunction
{
    /**
     * Evaluates this function at the given x value.
     * @param x the input value
     * @return the output f(x)
     */
    public abstract double evaluate(double x);
    /**
     * Returns the symbolic derivative of this function as a new MathFunction.
     * Returns null if symbolic differentiation is not possible, fallback to taylor in calculator class
     * (e.g. tan with a non-linear inner function).
     * @return the derivative f'(x), or null if not computable symbolically
     */
    public abstract MathFunction getDerivative();
    /**
     * Returns the symbolic integral of this function as a new MathFunction.
     * Returns null if symbolic integration is not possible
     * (e.g. e^(x^2)), in which case Calculator will fall back to Taylor series.
     * @return the antiderivative F(x), or null if not computable symbolically
     */
    public abstract MathFunction getIntegral();
    /**
     * Returns a human-readable string representation of this function.
     * Example outputs: "3.0x^2 + 2.0x + 1.0", "sin(x)", "e^x"
     * @return string representation of the function
     */
    public abstract String toString();
    /**
     * Computes the numerical derivative of this function at x using the
     * limit definition: f'(x) ~ (f(x+h) - f(x)) / h where h = 1E-7.
     * Works on any MathFunction subclass automatically.
     * @param x the point at which to evaluate the derivative
     * @return approximate value of f'(x)
     */
    public double numericalDerivative(double x) {
        double h = 1e-7;
        return (evaluate(x + h) - evaluate(x)) / h;
    }
}