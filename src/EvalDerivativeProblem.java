
/**
 * Write a description of class EvalDerivativeProblem here.
 *
 * @author Jovan Nadar
 * @version (a version number or a date)
 */

import java.util.*;
public class EvalDerivativeProblem extends PracticeProblem {
    private double point; // the x value to evaluate at

    public EvalDerivativeProblem(MathFunction function, double difficulty, double point) {
        super(function, difficulty, ProblemType.EVAL_DERIVATIVE);
        this.point = point;
    }

    public String getPrompt() {
        return "Evaluate the derivative of " + function.toString() + " at x=" + point;
    }

    public MathFunction getCorrectAnswer() {

        double result = Calculator.derivativeAt(function, point);
        return new Polynomial(Arrays.asList(result));
    }

    public String getExplanation() {
        return "f'(x) = " + function.getDerivative().toString() + ", f'(" + point+ ") = " + Calculator.derivativeAt(function, point);
    }
}