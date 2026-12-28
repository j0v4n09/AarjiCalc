
/**
 * Write a description of class DerivativeProblem here.
 *
 * @author Jovan Nadar
 * @version (a version number or a date)
 */
public class IntegralProblem extends PracticeProblem {
    
    public IntegralProblem(MathFunction function, double difficulty) {
        super(function, difficulty, ProblemType.DERIVATIVE);
    }

    public String getPrompt() {
        return "Find the integral of: " + function.toString();
        
    }

    public MathFunction getCorrectAnswer() {

        return function.getIntegral();
    }

    public String getExplanation() {
        return "The integral of " + function.toString() + " is " + getCorrectAnswer().toString();
      
    }
}