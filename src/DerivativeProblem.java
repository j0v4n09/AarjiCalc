
/**
 * Write a description of class IntegralProblem here imprementation of Problem interface for integrals
 *
 * @author Jovan Nadar
 * @version (a version number or a date)
 */
public class DerivativeProblem extends PracticeProblem {
    
    public DerivativeProblem(MathFunction function, double difficulty) {
        super(function, difficulty, ProblemType.DERIVATIVE);
    }

    public String getPrompt() {
        return "Find the derivative of: " + function.toString();
        
    }

    public MathFunction getCorrectAnswer() {

        
        return function.getDerivative();
    }

    public String getExplanation() {
        return "The derivative of " + function.toString() + " is " + getCorrectAnswer().toString();
      
    }
}