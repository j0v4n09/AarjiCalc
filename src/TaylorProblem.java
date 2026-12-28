
/**
 * Write a description of class TaylorProblem here.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
public class TaylorProblem extends PracticeProblem 
{
    private int degree;
    private double center;

    public TaylorProblem(MathFunction function, double difficulty, 
                          int degree, double center) {
        super(function, difficulty, ProblemType.TAYLOR_POLYNOMIAL);
        this.degree = degree;
        this.center = center;
        if(function instanceof LogFunction && center == 0.0) {
            this.center = 1.0;
        } else {
            this.center = center;
        }
    }

    public String getPrompt() {
        String type = (center == 0) ? "Maclaurin" : "Taylor (centered at " + center + ")";
        return "Find the degree " + (degree - 1) + " " + type + 
               " polynomial for: " + function.toString() +
               "\n(Hint: use * for multiplication, ^ for powers)";
    }

    public MathFunction getCorrectAnswer() {
        return new TaylorPolynomial(function, degree+1, center);
    }

    @Override
    public boolean checkAnswer(MathFunction userAnswer) {
        // use points very close to center=0 where higher terms are negligible
        double[] testPoints = {0.01, 0.1, -0.1};
        MathFunction correct = getCorrectAnswer();
        double tolerance = 0.05; // looser for Taylor
        
        for(double x : testPoints) {
            try {
                double userVal = userAnswer.evaluate(center + x);
                double correctVal = correct.evaluate(center + x);
                if(Math.abs(userVal - correctVal) > tolerance) {
                    return false;
                }
            } catch(Exception e) {
                return false;
            }
        }
        return true;
    }
    public String getExplanation() {
        TaylorPolynomial t = new TaylorPolynomial(function, degree, center);
        StringBuilder sb = new StringBuilder();
        sb.append("Building term by term:\n");
        TaylorPolynomial partial = new TaylorPolynomial(function, 0, center);
        for(int i = 0; i < degree; i++) {
            partial.addTerm();
            sb.append("Term " + i + ": " + partial.getCurrentApprox().toString() + "\n");
        }
        return sb.toString();
    }
}