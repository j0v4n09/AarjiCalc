
/**
 * Write a description of class ProblemGenerator here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
import java.util.*;

public class ProblemGenerator {
    private static Random rand = new Random();

    public static PracticeProblem generate(double difficulty) {
        if(difficulty <= 3) return generateEasy(difficulty);
        else if(difficulty <= 6) return generateMedium(difficulty);
        else return generateHard(difficulty);
    }

    private static PracticeProblem generateEasy(double difficulty) {
        // random polynomial degree 1-3
        int degree = rand.nextInt(3) + 1;
        List<Double> coeffs = new ArrayList<>();
        for(int i = 0; i <= degree; i++) {
            coeffs.add((double)(rand.nextInt(9) + 1)); // 1-9
        }
        Polynomial p = new Polynomial(coeffs);

        // randomly pick derivative or integral
        if(rand.nextBoolean()) return new DerivativeProblem(p, difficulty);
        else return new IntegralProblem(p, difficulty);
    }

    private static PracticeProblem generateMedium(double difficulty) {
        // pick random trig, exp, or log
        int choice = rand.nextInt(3);
        MathFunction f;
        if(choice == 0) {
            Trig[] types = {Trig.SIN, Trig.COS, Trig.TAN};
            f = new TrigFunction(types[rand.nextInt(3)], Mode.RADIAN);
        } else if(choice == 1) {
            f = new ExponentialFunction(Math.E, rand.nextInt(4) + 1);
        } else {
            f = new LogFunction(Math.E, rand.nextInt(4) + 1);
        }

        int problemChoice = rand.nextInt(3);
        if(problemChoice == 0) return new DerivativeProblem(f, difficulty);
        else if(problemChoice == 1) return new IntegralProblem(f, difficulty);
        else {
            double center = (f instanceof LogFunction) ? 1.0 : 0.0;
            return new TaylorProblem(f, difficulty, rand.nextInt(4) + 3, center);
        }
    }

    private static PracticeProblem generateHard(double difficulty) {
        // compositions using CompositeFunction
        Polynomial inner = new Polynomial(Arrays.asList(
            (double)rand.nextInt(5), (double)(rand.nextInt(4)+1)));
        TrigFunction outer = new TrigFunction(Trig.SIN, Mode.RADIAN, 1.0, inner);

        int choice = rand.nextInt(2);
        if(choice == 0) return new DerivativeProblem(outer, difficulty);
        else return new EvalDerivativeProblem(outer, difficulty, rand.nextInt(5) - 2);
    }
}