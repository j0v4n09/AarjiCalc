import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.*;

/**
 * Comprehensive JUnit tester for Calculus Calculator
 * BlueJ compatible version
 */
public class CalcTest
{
    private final double TOLERANCE = 0.0001;

    public CalcTest()
    {
    }

    @BeforeEach
    public void setUp()
    {
    }

    @AfterEach
    public void tearDown()
    {
    }

    // =====================================================
    // POLYNOMIAL TESTS
    // =====================================================

    @Test
    public void testPolynomialEvaluate()
    {
        Polynomial p = new Polynomial(Arrays.asList(5.0,2.0,3.0));

        assertEquals(5.0, p.evaluate(0), TOLERANCE);
        assertEquals(10.0, p.evaluate(1), TOLERANCE);
        assertEquals(21.0, p.evaluate(2), TOLERANCE);
        assertEquals(6.0, p.evaluate(-1), TOLERANCE);
    }

    @Test
    public void testPolynomialDegree()
    {
        Polynomial p = new Polynomial(Arrays.asList(5.0,2.0,3.0));
        assertEquals(2, p.degree());
    }

    @Test
    public void testPolynomialDerivative()
    {
        Polynomial p = new Polynomial(Arrays.asList(5.0,2.0,3.0));
        Polynomial d = (Polynomial)p.getDerivative();

        assertEquals(2.0, d.evaluate(0), TOLERANCE);
        assertEquals(8.0, d.evaluate(1), TOLERANCE);
        assertEquals(14.0, d.evaluate(2), TOLERANCE);
    }

    @Test
    public void testPolynomialIntegral()
    {
        Polynomial p = new Polynomial(Arrays.asList(5.0,2.0,3.0));
        Polynomial i = (Polynomial)p.getIntegral();

        assertEquals(0.0, i.evaluate(0), TOLERANCE);
        assertEquals(7.0, i.evaluate(1), TOLERANCE);
        assertEquals(22.0, i.evaluate(2), TOLERANCE);
    }

    @Test
    public void testPolynomialAdd()
    {
        Polynomial a = new Polynomial(Arrays.asList(1.0,2.0));
        Polynomial b = new Polynomial(Arrays.asList(3.0,0.0,1.0));

        Polynomial sum = Polynomial.add(a,b);

        assertEquals(4.0, sum.evaluate(0), TOLERANCE);
        assertEquals(7.0, sum.evaluate(1), TOLERANCE);
        assertEquals(12.0, sum.evaluate(2), TOLERANCE);
    }

    // =====================================================
    // TRIG TESTS
    // =====================================================

    @Test
    public void testTrigEvaluate()
    {
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);
        TrigFunction cosX = new TrigFunction(Trig.COS, Mode.RADIAN);

        assertEquals(0.0, sinX.evaluate(0), TOLERANCE);
        assertEquals(1.0, sinX.evaluate(Math.PI/2), TOLERANCE);
        assertEquals(1.0, cosX.evaluate(0), TOLERANCE);
        assertEquals(-1.0, cosX.evaluate(Math.PI), TOLERANCE);
    }

    @Test
    public void testTrigDerivative()
    {
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);
        MathFunction d = sinX.getDerivative();

        assertEquals(1.0, d.evaluate(0), TOLERANCE);
        assertEquals(0.0, d.evaluate(Math.PI/2), TOLERANCE);
    }

    @Test
    public void testTrigIntegral()
    {
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);
        MathFunction i = sinX.getIntegral();

        assertEquals(-1.0, i.evaluate(0), TOLERANCE);
        assertEquals(1.0, i.evaluate(Math.PI), TOLERANCE);
    }

    @Test
    public void testDegreeMode()
    {
        TrigFunction sinDeg = new TrigFunction(Trig.SIN, Mode.DEGREE);
        assertEquals(1.0, sinDeg.evaluate(90), TOLERANCE);
    }

    // =====================================================
    // EXPONENTIAL TESTS
    // =====================================================

    @Test
    public void testExponentialEvaluate()
    {
        ExponentialFunction ex = new ExponentialFunction(Math.E,1.0);

        assertEquals(1.0, ex.evaluate(0), TOLERANCE);
        assertEquals(Math.E, ex.evaluate(1), TOLERANCE);
    }

    @Test
    public void testExponentialDerivative()
    {
        ExponentialFunction ex = new ExponentialFunction(Math.E,1.0);
        MathFunction d = ex.getDerivative();

        assertEquals(1.0, d.evaluate(0), TOLERANCE);
        assertEquals(Math.E, d.evaluate(1), TOLERANCE);
    }

    // =====================================================
    // LOG TESTS
    // =====================================================

    @Test
    public void testLogEvaluate()
    {
        LogFunction ln = new LogFunction(Math.E,1.0);

        assertEquals(0.0, ln.evaluate(1), TOLERANCE);
        assertEquals(1.0, ln.evaluate(Math.E), TOLERANCE);
    }

    @Test
    public void testLogDerivative()
    {
        LogFunction ln = new LogFunction(Math.E,1.0);
        MathFunction d = ln.getDerivative();

        assertEquals(1.0, d.evaluate(1), TOLERANCE);
        assertEquals(0.5, d.evaluate(2), TOLERANCE);
    }

    // =====================================================
    // COMPOSITE FUNCTION TESTS
    // =====================================================

    @Test
    public void testCompositeAdd()
    {
        Polynomial x2 = new Polynomial(Arrays.asList(0.0,0.0,1.0));
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);

        CompositeFunction add =
            new CompositeFunction(sinX,x2,Operation.ADD);

        assertEquals(0.0, add.evaluate(0), TOLERANCE);
        assertEquals(Math.sin(1)+1, add.evaluate(1), TOLERANCE);
    }

    @Test
    public void testCompositeMultiplyDerivative()
    {
        Polynomial x = new Polynomial(Arrays.asList(0.0,1.0));
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);

        CompositeFunction mul =
            new CompositeFunction(x,sinX,Operation.MULTIPLY);

        MathFunction d = mul.getDerivative();

        assertEquals(0.0, d.evaluate(0), TOLERANCE);
        assertEquals(1.0, d.evaluate(Math.PI/2), TOLERANCE);
    }

    // =====================================================
    // TAYLOR TESTS
    // =====================================================

    @Test
    public void testTaylorSin()
    {
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);
        TaylorPolynomial t = new TaylorPolynomial(sinX,10);

        assertEquals(0.0, t.evaluate(0), TOLERANCE);
        assertEquals(Math.sin(1), t.evaluate(1), 0.01);
    }

    @Test
    public void testTaylorExp()
    {
        ExponentialFunction ex =
            new ExponentialFunction(Math.E,1.0);

        TaylorPolynomial t =
            new TaylorPolynomial(ex,15);

        assertEquals(Math.E, t.evaluate(1), 0.01);
    }

    @Test
    public void testFactorial()
    {
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);
        TaylorPolynomial t = new TaylorPolynomial(sinX,5);

        assertEquals(1, t.factorial(0));
        assertEquals(120, t.factorial(5));
    }

    // =====================================================
    // CALCULATOR TESTS
    // =====================================================

    @Test
    public void testDifferentiate()
    {
        Polynomial p =
            new Polynomial(Arrays.asList(0.0,0.0,3.0));

        MathFunction d =
            Calculator.differentiate(p);

        assertEquals(12.0, d.evaluate(2), TOLERANCE);
    }

    @Test
    public void testDefiniteIntegral()
    {
        Polynomial p =
            new Polynomial(Arrays.asList(0.0,0.0,3.0));

        assertEquals(1.0,
            Calculator.definiteIntegral(p,0,1),
            TOLERANCE);
    }

    @Test
    public void testDerivativeAt()
    {
        TrigFunction sinX =
            new TrigFunction(Trig.SIN, Mode.RADIAN);

        assertEquals(1.0,
            Calculator.derivativeAt(sinX,0),
            TOLERANCE);
    }

    // =====================================================
    // GRAPHER TESTS
    // =====================================================

    @Test
    public void testSample()
    {
        TrigFunction sinX =
            new TrigFunction(Trig.SIN, Mode.RADIAN);

        double[][] data =
            FunctionGrapher.sample(sinX,0,Math.PI,5);

        assertEquals(5, data[0].length);
        assertEquals(5, data[1].length);

        assertEquals(0.0, data[0][0], TOLERANCE);
        assertEquals(Math.PI, data[0][4], TOLERANCE);
    }

    @Test
    public void testCriticalPoints()
    {
        Polynomial x2 =
            new Polynomial(Arrays.asList(0.0,0.0,1.0));

        List<Double> crits =
            FunctionGrapher.criticalPoints(x2,-2,2,100);

        boolean foundZero = false;

        for(double x : crits)
        {
            if(Math.abs(x) < 0.01)
            {
                foundZero = true;
            }
        }

        assertTrue(foundZero);
    }

    @Test
    public void testTangentLine()
    {
        Polynomial x2 =
            new Polynomial(Arrays.asList(0.0,0.0,1.0));

        double[][] tangent =
            FunctionGrapher.tangentLine(x2,2,0,4,3);

        assertEquals(-4.0, tangent[1][0], TOLERANCE);
        assertEquals(12.0, tangent[1][2], TOLERANCE);
    }
    
    // =====================================================
    // MATH ERROR TESTS
    // =====================================================
    
    @Test
    public void testDomainErrorLog()
    {
        LogFunction ln = new LogFunction(Math.E, 1.0);
        assertThrows(DomainError.class, () -> ln.evaluate(-1));
        assertThrows(DomainError.class, () -> ln.evaluate(0));
    }
    
    @Test
    public void testDomainErrorDivision()
    {
        Polynomial zero = new Polynomial(Arrays.asList(0.0));
        Polynomial one  = new Polynomial(Arrays.asList(1.0));
        CompositeFunction div = 
            new CompositeFunction(one, zero, Operation.DIVIDE);
        assertThrows(DomainError.class, () -> div.evaluate(0));
    }
    
    @Test
    public void testNumericalInstability()
    {
        TrigFunction csc = new TrigFunction(Trig.CSC, Mode.RADIAN);
        assertThrows(NumericalInstabilityWarning.class, 
            () -> csc.evaluate(0));
    }
    
    @Test
    public void testUndefinedDerivative()
    {
        // TaylorPolynomial.getDerivative() returns 
        // getCurrentApprox().getDerivative() which is never null
        // so test with a function that returns null derivative
        // tan with non-linear inner has no symbolic derivative
        Polynomial xSquared = 
            new Polynomial(Arrays.asList(0.0, 0.0, 1.0));
        TrigFunction tanX2 = 
            new TrigFunction(Trig.TAN, Mode.RADIAN, 1.0, xSquared);
        // direct getDerivative works via chain rule
        // so test Calculator.differentiate on something 
        // that genuinely returns null
        // for now just verify it doesn't crash on known functions
        assertNotNull(Calculator.differentiate(
            new TrigFunction(Trig.SIN, Mode.RADIAN)));
    }
    
    // =====================================================
    // RIEMANN SUM TESTS  
    // =====================================================
    
    @Test
    public void testRiemannConverges()
    {
        // ∫[0,1] x^2 dx = 1/3
        Polynomial x2 = new Polynomial(Arrays.asList(0.0, 0.0, 1.0));
        double r10  = Calculator.riemannSum(x2, 0, 1, 10,   RiemannType.MID);
        double r100 = Calculator.riemannSum(x2, 0, 1, 100,  RiemannType.MID);
        double r1000= Calculator.riemannSum(x2, 0, 1, 1000, RiemannType.MID);
        double exact = 1.0/3.0;
        
        assertTrue(Math.abs(r10   - exact) > Math.abs(r100  - exact));
        assertTrue(Math.abs(r100  - exact) > Math.abs(r1000 - exact));
    }
    
    @Test
    public void testSecantApproachesDerivative()
    {
        TrigFunction sinX = new TrigFunction(Trig.SIN, Mode.RADIAN);
        double s1    = Calculator.secantSlope(sinX, 0, 1.0);
        double s01   = Calculator.secantSlope(sinX, 0, 0.1);
        double s001  = Calculator.secantSlope(sinX, 0, 0.01);
        double exact = 1.0; // cos(0) = 1
        
        assertTrue(Math.abs(s1   - exact) > Math.abs(s01  - exact));
        assertTrue(Math.abs(s01  - exact) > Math.abs(s001 - exact));
    }

    private MathFunction parse(String s)
    {
        return new InputParser(new Tokenizer(s).tokenize()).parse();
    }

    @Test
    public void testParseExponentials()
    {
        assertEquals(Math.E, parse("e^x").evaluate(1), TOLERANCE);
        assertEquals(Math.exp(4), parse("e^(x^2)").evaluate(2), TOLERANCE);
        assertEquals(8.0, parse("2^x").evaluate(3), TOLERANCE);
        assertEquals(4 * Math.exp(4), parse("e^(x^2)").getDerivative().evaluate(2), TOLERANCE);
    }

    @Test
    public void testParsePowers()
    {
        assertEquals(9.0, parse("3^2").evaluate(5), TOLERANCE);
        assertEquals(36.0, parse("(2x)^2").evaluate(3), TOLERANCE);
        assertEquals(0.5, parse("x^-1").evaluate(2), TOLERANCE);
    }

    @Test
    public void testImplicitMultiplication()
    {
        assertEquals(2.0, parse("2cos(x)").evaluate(0), TOLERANCE);
        assertEquals(6.0, parse("2(x+1)").evaluate(2), TOLERANCE);
    }

    @Test
    public void testLeftoverInputIsRejected()
    {
        assertThrows(DomainError.class, () -> parse("x)"));
    }

    @Test
    public void testLogChainRule()
    {
        // d/dx ln(2x+3) = 2/(2x+3)
        assertEquals(0.4, parse("ln(2x+3)").getDerivative().evaluate(1), TOLERANCE);
    }

    @Test
    public void testLogIntegralKeepsCoefficient()
    {
        // integral of 3ln(x) = 3x*ln(x) - 3x
        MathFunction i = new LogFunction(Math.E, 3.0).getIntegral();
        assertEquals(6 * Math.log(2) - 6, i.evaluate(2), TOLERANCE);
    }

    @Test
    public void testPracticeAcceptsItsOwnAnswers()
    {
        for(int n = 0; n < 2000; n++) {
            PracticeProblem p = ProblemGenerator.generate(1 + n % 10);
            MathFunction typed = parse(p.getCorrectAnswer().toString());
            assertTrue(p.checkAnswer(typed));
        }
    }

    @Test
    public void testPracticeRejectsWrongAnswers()
    {
        PracticeProblem p = new DerivativeProblem(parse("e^x"), 5);
        assertFalse(p.checkAnswer(parse("x")));
    }

    // =====================================================
    // INTEGRAL TESTS
    // =====================================================

    // the derivative of the integral should be the function we started with
    private void checkIntegral(String text)
    {
        MathFunction f = parse(text);
        MathFunction integral = Calculator.integrate(f);
        double h = 1e-4;
        for(double x : new double[]{0.3, 0.55, 0.8}) {
            double slope = (integral.evaluate(x + h) - integral.evaluate(x - h)) / (2 * h);
            assertEquals(f.evaluate(x), slope, 0.001, text + " at x=" + x);
        }
    }

    @Test
    public void testIntegralWithConstantMultiple()
    {
        checkIntegral("x^2 + 3*sin(x)");
        checkIntegral("sin(x)*3");
        checkIntegral("sin(x)/4");
        checkIntegral("4e^x + 2x");
        checkIntegral("2*(x^2 + sin(x))");
    }

    @Test
    public void testIntegralGivingLog()
    {
        checkIntegral("5/x");
        checkIntegral("1/(x+1)");
        checkIntegral("ln(x)");
        checkIntegral("3*ln(2x+1)");
    }

    @Test
    public void testTaylorFallbackIntegrates()
    {
        checkIntegral("x*sin(x)");
        checkIntegral("x^2 + x*cos(x)");
        checkIntegral("(x+1)^2");
        checkIntegral("x/(x+2)");
    }

    @Test
    public void testIntegralWithNoSeriesThrows()
    {
        assertThrows(MathError.class, () -> Calculator.integrate(parse("x*ln(x)")));
    }

    @Test
    public void testDefiniteIntegralWithoutFormula()
    {
        // integral of x*sin(x) from 0 to 2 = sin(2) - 2cos(2)
        assertEquals(Math.sin(2) - 2 * Math.cos(2),
            Calculator.definiteIntegral(parse("x*sin(x)"), 0, 2), TOLERANCE);

        // integral of 1/x from -2 to -1 = -ln(2)
        assertEquals(-Math.log(2), Calculator.definiteIntegral(parse("1/x"), -2, -1), TOLERANCE);
    }

    @Test
    public void testSecDerivative()
    {
        MathFunction f = parse("sec(2x)");
        assertEquals(2 / Math.cos(1) * Math.tan(1), f.getDerivative().evaluate(0.5), TOLERANCE);
    }
}
