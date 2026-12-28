# AarjiCalc

A symbolic calculus engine in Java, with visualizers for derivatives, Riemann sums and Taylor series, and a practice mode that picks more questions from the topics you miss.

Type a function such as `sin(x^2)`. A tokenizer and a recursive descent parser turn it into a tree of `MathFunction` objects, and each object knows its own derivative.

## The chain rule problem

Each function type started with a simple `getDerivative()`. Composite functions such as `sin(x^2)` broke that. The fix was to let a function hold an `inner` function, then multiply its derivative by `inner.getDerivative()`:

```
sin(x^2)  ->  (cos(x^2) * 2x)
```

## Run

```bash
javac -d out src/*.java
java -cp out CalcRunner
```

`test/CalcTest.java` uses JUnit 5. Background music is not included.

## Limits

- Exponents with x in both the base and the power, such as `x^x`, are not supported.
- Generated integral problems are checked without the `+ C`.
- The built-in practice questions compare text, so an equivalent answer in another form is marked wrong.

## Credits

Built by Jovan Nadar, with help from Madhav Anoop and Namish Joshi. Jovan wrote the parser and the calculus engine. In December 2026, Claude helped with bug fixes to practice mode, the parser's exponent handling and logarithms.
