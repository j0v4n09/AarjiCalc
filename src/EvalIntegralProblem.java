
/**
 * Write a description of class EvalIntegralProblem here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */

/**
 * Write a description of class IntegaProblem here.
 *
 * @author Jovan Nadar
 * @version (a version number or a date)
 */

import java.util.*;
public class EvalIntegralProblem extends PracticeProblem {
    private double a; // lower bound
    private double b; // upper bound

    public EvalIntegralProblem(MathFunction function, double difficulty, double a, double b) 
    {
        super(function, difficulty, ProblemType.EVAL_INTEGRAL);
        this.a = a;
        this.b = b;
    }

    public String getPrompt() {
        return "Evaluate ∫[" + a + " to " + b + "] " + function.toString() + " dx";
    }   

    public MathFunction getCorrectAnswer() 
    {
        double result = Calculator.definiteIntegral(function, a, b);
        return new Polynomial(Arrays.asList(result));
    }   

    public String getExplanation() {
    return "∫" + function.toString() + " dx = " + 
           function.getIntegral().toString() +
           "\nEvaluated from " + a + " to " + b + 
           " = " + Calculator.definiteIntegral(function, a, b);
    }
}