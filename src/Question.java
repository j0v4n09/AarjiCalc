public class Question {

    private final String problem;
    private final String answer;
    private final String difficulty;
    private final String topic;

    // optional backend support
    private final PracticeProblem backend;

    public Question(String problem, String answer, String difficulty, String topic) {
        this.problem = problem;
        this.answer = answer;
        this.difficulty = difficulty;
        this.topic = topic;
        this.backend = null;
    }

    public Question(PracticeProblem backend) {
        this.backend = backend;
        this.problem = backend.getPrompt();
        this.answer = ""; // not used for backend
        this.difficulty = difficultyFromScore(backend.getDifficulty());
        this.topic = topicFromType(backend.getType());
    }
    
    private String difficultyFromScore(double d) {
        if(d <= 3) return "Easy";
        else if(d <= 6) return "Medium";
        else return "Hard";
    }
    
    private String topicFromType(ProblemType type) {
        switch(type) {
            case DERIVATIVE:        return "Derivatives";
            case INTEGRAL:          return "Integrals";
            case EVAL_DERIVATIVE:   return "Derivatives";
            case EVAL_INTEGRAL:     return "Integrals";
            case TAYLOR_POLYNOMIAL: return "Taylor";
            default:                return "General";
        }
    }

    public String getProblem() { return problem; }
    public String getAnswer() { return answer; }
    public String getDifficulty() { return difficulty; }
    public String getTopic() { return topic; }

    public boolean hasBackend() { return backend != null; }
    public PracticeProblem getPracticeProblem() { return backend; }
}