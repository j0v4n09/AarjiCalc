
/**
 * Write a description of class PracticeProblem here.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
public abstract class PracticeProblem implements Comparable<PracticeProblem> {
    protected MathFunction function;
    protected double difficulty;
    protected ProblemType type;
    public static final double tolerance = 0.0001;

    public PracticeProblem(MathFunction function, double difficulty, ProblemType type) {
        // assign fields
        
        this.function = function;
        this.difficulty = difficulty;
        this.type = type;
        
    }

    public abstract String getPrompt();
    public abstract MathFunction getCorrectAnswer();
    public abstract String getExplanation();

    // numeric answer checking — evaluate at 3 test points
    public boolean checkAnswer(MathFunction userAnswer) {
        double[] testPoints = {-1.0, 0.5, 2.0};
        MathFunction correct = getCorrectAnswer();
        int checked = 0;
        for(double x : testPoints) {
            double expected;
            try {
                expected = correct.evaluate(x);
            } catch(MathError e) {
                continue; // e.g. ln(x) at x=-1: the real answer has no value here
            }
            if(!(Math.abs(userAnswer.evaluate(x) - expected) <= tolerance)) return false;
            checked++;
        }
        return checked > 0;
    }

    public int compareTo(PracticeProblem other) {
        // min-heap needs lowest difficulty first
        // what does Double.compare give you here?
        return Double.compare(difficulty, other.getDifficulty());
    }

    public double getDifficulty() { return difficulty; }
    public void setDifficulty(double d) { difficulty = d; }
    public ProblemType getType() { return type; }
    public MathFunction getFunction() { return function; }
}