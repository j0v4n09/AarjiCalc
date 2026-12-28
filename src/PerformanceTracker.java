import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** This class has an algorithm that tracks how the user is performing on the three topics: derivatives, integrals, and limits
 * It first calculates how the student is doing on a topic with a 'weight'
 * Weight is calculated as 1+ the number of questions wrong / total attempts
 * It then randomly draws a question from the question bank but questions with a higher weight are more likely to get chosen
 * The algorithm adds up the total weights for all three topics, and then randomly chooses a number.
 * It then checks each question and adds its weight to a 'cumulative' weight tracker
 * when the cumulative weight finally surpasses the random number, it returns that question to be displayed.
 */
public class PerformanceTracker {

    // topic name -> { totalAttempts, wrongCount }
    private final Map<String, int[]> stats = new HashMap<>();

    /**
     * this gets called when the student sends in an answer
     * It checks if they got it correct or not and increasese the total attempt count for that topic
     * if they got it wrong it increases the wrong count for that topic.
     */
    public void record(String topic, boolean correct) {
        stats.computeIfAbsent(topic, k -> new int[]{0, 0});
        stats.get(topic)[0]++;          // increment attempts
        if (!correct){
        stats.get(topic)[1]++;  // increment wrong count
        }
    }

    /**
     * Returns a weight greater than or equal to 1 for the given topic.
     * Higher weight means the student is struggling more on this topic.
     */
    public double struggleWeight(String topic) {
        int[] struggleList = stats.get(topic);
        if (struggleList == null || struggleList[0] == 0) {
        return 1.0;   // unseen topic: neutral
        }
        return 1.0 + (double) struggleList[1] / struggleList[0];
    }

    /**
     * Picks the next question from the pool using weighted-random selection.
     * Questions whose topic has a higher struggle weight are more likely
     * to be chosen, but every topic has a non-zero chance.
     * if the question pool is emtpy it returns null
     */
    public Question pickNext(List<Question> questionPool) {
        if (questionPool.isEmpty()) {
        return null;
        }

        // Sum up the total weight across all the questions in the question pool
        double totalWeight = 0;
        for (Question q : questionPool) {
            totalWeight += struggleWeight(q.getTopic());
        }

        // generates a random number less than the total weight
        //goes through each question and adds that question's topic's weight to the the cumulative
        //when it finally reaches a cumulative weight greater than the random number, it delivers that question its on
        double random = Math.random() * totalWeight;
        double cumulative = 0;
        for (Question q : questionPool) {
            cumulative += struggleWeight(q.getTopic());
            if (random < cumulative) return q;
        }

        return questionPool.get(questionPool.size() - 1);
    }

}