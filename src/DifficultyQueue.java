
/**
 * Write a description of class DifficultyQueue here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
import java.util.*;

public class DifficultyQueue {
    private PriorityQueue<PracticeProblem> heap;
    private Map<ProblemType, Double> userStats;
    private Map<ProblemType, Integer> streak; // track consecutive correct

    public DifficultyQueue() {
        heap = new PriorityQueue<>(); // min-heap
        userStats = new HashMap<>();
        streak = new HashMap<>();
        for(ProblemType t : ProblemType.values()) {
            userStats.put(t, 0.0);
            streak.put(t, 0);
        }
    }

    public void enqueue(PracticeProblem p) {
        heap.add(p);
    }

    public PracticeProblem next() {
        if(heap.isEmpty()) return null;
        return heap.poll(); // removes and returns lowest difficulty
    }

    public void updateDifficulty(PracticeProblem p, boolean correct) {
        ProblemType t = p.getType();
        if(correct) {
            int s = streak.get(t) + 1;
            streak.put(t, s);
            // only increase difficulty after 2 in a row correct
            if(s >= 2) {
                p.setDifficulty(p.getDifficulty() + 0.5);
                streak.put(t, 0); // reset streak
            }
        } else {
            p.setDifficulty(p.getDifficulty() - 1.0);
            streak.put(t, 0); // reset streak on wrong
        }
        
        // re-enqueue with updated difficulty
        heap.add(p);
        
        // update average performance per type
        double current = userStats.get(t);
        userStats.put(t, correct ? current + 0.1 : current - 0.1);
    }

    public boolean isEmpty() { return heap.isEmpty(); }
    public int size() { return heap.size(); }

    public double getPerformance(ProblemType type) {
        return userStats.get(type);
    }

    public ProblemType weakestArea() {
        ProblemType weakest = null;
        double lowest = Double.MAX_VALUE;
        for(Map.Entry<ProblemType, Double> entry : userStats.entrySet()) {
            if(entry.getValue() < lowest) {
                lowest = entry.getValue();
                weakest = entry.getKey();
            }
        }
        return weakest;
    }
}