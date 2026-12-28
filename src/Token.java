
/**
 * Write a description of class Token here.
 *
 * @author Jovan Nadar
 * @version (a version number or a date)
 */
public class Token {
    public TokenType type;
    public double value;

    public Token(TokenType type) {
        this.type = type;
    }

    public Token(TokenType type, double value) {
        this.type = type;
        this.value = value;
    }
}