/**
 * Computes graphing data for visualization of calculus concepts.
 * All methods return raw numeric arrays.
 * The UI uses these arrays to render plots.
 *
 * Supports: function sampling (getting the points of a function), secant line sequences, Riemann rectangles,
 * Taylor convergence curves, critical point detection, and tangent lines.
 *
 * @author Jovan Nadar
 * @version 1.0
 */
import java.util.*;
public class FunctionGrapher {

    /**
     * Samples f(x) at evenly spaced points across [xMin, xMax].
     * Returns a 2D array where data[0] = x values, data[1] = y values.
     * This is the core method used by all other graphing methods.
     * @param f the function to sample
     * @param xMin left bound of the range
     * @param xMax right bound of the range
     * @param points number of sample points
     * @return double[2][points] where [0]=x values, [1]=y values
     */

    public static double[][] sample(MathFunction f, double xMin, double xMax, int points) {
        double[][] data = new double[2][points];
        double step = (xMax - xMin) / (points - 1);
        for(int i = 0; i < points; i++) {
            double x = xMin + i * step;
            data[0][i] = x;
            try {
                data[1][i] = f.evaluate(x);
            } catch(MathError e) {
                data[1][i] = Double.NaN; // skip undefined points
            }
        }
        return data;
    }

    /**
     * Computes a sequence of secant lines for decreasing h values,
     * showing convergence to the tangent line at x.
     * Each line is represented as two points: (x-1, y0) and (x+1, y1).
     * @param f the function
     * @param x the base point
     * @param hValues array of h values in decreasing order
     * @return double[numLines][2][2] — [line index][point][x or y]
     */
    public static double[][][] secantLines(MathFunction f, double x, double[] hValues) 
    {
        double[][][] lines = new double[hValues.length][2][2];
        // for each h value, return two points defining the line
        // line through (x, f(x)) and (x+h, f(x+h))
        
        for(int j = 0; j < hValues.length; j++) {
            double h = hValues[j];
            double slope = Calculator.secantSlope(f, x, h);
            
            // line passes through (x, f(x)) with given slope
            // represent as two points: x-1 and x+1
            
            double y0 = f.evaluate(x) + slope * (-1);
            double y1 = f.evaluate(x) + slope * (1);
            lines[j][0] = new double[]{x - 1, y0}; // left point
            lines[j][1] = new double[]{x + 1, y1}; // right point
        }
        return lines;
    }

     /**
     * Computes the position and size of each Riemann rectangle for rendering.
     * Each rectangle is described as [x, y, width, height].
     * Handles negative function values by starting y below 0.
     * @param f the function
     * @param a left bound of integration
     * @param b right bound of integration
     * @param n number of rectangles
     * @param type LEFT, RIGHT, or MID
     * @return double[n][4] where each row is [x, y, width, height]
     */
    public static double[][] riemannRectangles(MathFunction f, double a, double b, int n, RiemannType type) 
    {
        // for each rectangle return [x, y, width, height]
        // returns [n][4]
        double[][] rects = new double[n][4];
        double width = (b - a) / n;
        for(int i = 0; i < n; i++) {
            double sampleX;
            if(type == RiemannType.LEFT)   sampleX = a+i*width;
            else if(type == RiemannType.RIGHT)  sampleX = a+(1+i)*width;
            else sampleX = a + (i+0.5)*width;
            
            double height;
            
            try{
                height = f.evaluate(sampleX);
            } catch(MathError e){
                height = 0.0;
            }
            double rectX = a + i * width; // always left edge for drawing
            rects[i] = new double[]{
                rectX, 
                Math.min(0, height), 
                width, 
                Math.abs(height)
            };
        }
        return rects;
    }

    /**
     * Generates sampled curves for each partial sum of a Taylor series,
     * showing how the approximation converges to f as terms are added.
     * The first curve uses 1 term, the last uses maxTerms terms.
     * @param f the function being approximated
     * @param center the Taylor series center point
     * @param maxTerms number of partial sums to generate
     * @param xMin left bound of the plot range
     * @param xMax right bound of the plot range
     * @param points number of sample points per curve
     * @return double[maxTerms][2][points]
     */
    public static double[][][] taylorConvergence(MathFunction f, double center,
                                                  int maxTerms, double xMin, 
                                                  double xMax, int points) {
        // returns one sampled curve per term count
        // [maxTerms][2][points]
        double[][][] curves = new double[maxTerms][2][points];
        TaylorPolynomial t = new TaylorPolynomial(f, 0, center);
        for(int term = 0; term < maxTerms; term++) {
            t.addTerm();
            double[][] sampled = sample(t.getCurrentApprox(), xMin, xMax, points);
            curves[term] = sampled;
        }
        return curves;
    }

    /**
     * Finds approximate x-values where f'(x) = 0 using sign-change detection
     * followed by bisection to narrow down the root location.
     * @param f the function
     * @param xMin left bound of the search range
     * @param xMax right bound of the search range
     * @param searchPoints number of points to sample the derivative at
     * @return list of x-values where critical points were detected
     */
    public static List<Double> criticalPoints(MathFunction f, double xMin,
                                               double xMax, int searchPoints) {
        List<Double> points = new ArrayList<>();
        double step = (xMax - xMin) / searchPoints;
        double prevDeriv = f.numericalDerivative(xMin);
        
        for(int i = 1; i <= searchPoints; i++) {
            double x = xMin + i * step;
            double currDeriv = f.numericalDerivative(x);
            
            if(prevDeriv * currDeriv < 0) {
                // sign change — bisect to find root
                double root = bisect(f, x - step, x);
                points.add(root);
            }
            prevDeriv = currDeriv;
        }
        return points;
    }

    private static double bisect(MathFunction f, double a, double b) {
        // narrow down where f'(x) = 0 between a and b
        for(int i = 0; i < 50; i++) {
            double mid = (a + b) / 2.0;
            double derivMid = f.numericalDerivative(mid);
            double derivA = f.numericalDerivative(a);
            
            if(derivA * derivMid < 0) b = mid;
            else a = mid;
        }
        return (a + b) / 2.0;
    }
    
    /**
     * Computes the tangent line to f at x as a sampled curve.
     * The tangent line has slope f'(x) and passes through (x, f(x)).
     * @param f the function
     * @param x the point of tangency
     * @param xMin left bound of the plot range
     * @param xMax right bound of the plot range
     * @param points number of sample points
     * @return double[2][points] sampled tangent line data
     */
    public static double[][] tangentLine(MathFunction f, double x,
                                          double xMin, double xMax, int points) {
        double slope = Calculator.derivativeAt(f, x);
        double yIntercept = f.evaluate(x) - slope * x;
        // tangent line: y = slope*t + yIntercept
        MathFunction line = new Polynomial(Arrays.asList(yIntercept, slope));
        return sample(line, xMin, xMax, points);
    }
}