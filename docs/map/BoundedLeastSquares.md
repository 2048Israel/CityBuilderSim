# BoundedLeastSquares.java - 369 lines · 30 methods · 2 constants · model

`ham/citybuildersim/BoundedLeastSquares.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Dense trust-region reflective least squares for the coupled native sale system.
> WHY: its current prices, buyer capacities and full-request quantities must converge
> together, including when dependent allocation rows make the numerical system singular.

**Used by (1):** [WorldMarket](WorldMarket.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `BoundedLeastSquares.EPS` | `Math.ulp(1d)` |  |
| 55 | `BoundedLeastSquares.TOL` | `10 * EPS` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 53 | 317 | **type** `final class BoundedLeastSquares` | Dense trust-region reflective least squares for the coupled native sale system. |
| 56 | 5 | **type** `interface Problem` |  |
| 57 | 1 | `Evaluation evaluate(double[] x)` _(in BoundedLeastSquares.Problem)_ |  |
| 58 | 1 | `default boolean ready(double[] x, Evaluation accepted)` _(in BoundedLeastSquares.Problem)_ |  |
| 59 | 1 | `default double tolerance()` _(in BoundedLeastSquares.Problem)_ |  |
| 61 | 1 | **type** `record Evaluation(double[] residual, double[][] jacobian, Object context)` |  |
| 62 | 2 | **type** `record Result(double[] x, Evaluation evaluation, int evaluations, int iterations, int status, double optima...` |  |
| 64 | 1 | **type** `private record Scaling(double[] scale, double[] inverse)` |  |
| 65 | 1 | **type** `private record ColemanLi(double[] v, double[] derivative)` |  |
| 66 | 1 | **type** `private record BoundStep(double stride, int[] hits)` |  |
| 67 | 1 | **type** `private record Step(double[] original, double[] hat, double predicted)` |  |
| 68 | 1 | **type** `private record TrustStep(double[] step, double alpha)` |  |
| 69 | 1 | **type** `private record Phi(double value, double derivative)` |  |
| 70 | 1 | **type** `private record Radius(double delta, double ratio)` |  |
| 71 | 1 | **type** `private record Quadratic(double a, double b, double c)` |  |
| 72 | 1 | **type** `private record Minimum(double stride, double value)` |  |
| 73 | 1 | **type** `private record Factor(double[] singular, double[][] v, double[] uf)` |  |
| 75 | 79 | `static Result solve(Problem function, double[] initial, double[] lower, double[] upper, int maxEvaluations)` |  |
| 155 | 29 | `private static Factor factor(double[][] jh, double[] diagonal, double[] f)` |  |
| 185 | 27 | `private static TrustStep solveTrustRegion(int n, int m, Factor factor, double delta, double initialAlpha)` |  |
| 213 | 10 | `private static Phi phi(double alpha, double[] suf, double[] s, double delta)` |  |
| 224 | 35 | `private static Step selectStep(double[] x, double[][] jh, double[] diagonal, double[] gh, double[] p, double[] ph, double[] d, ...` |  |
| 260 | 5 | `private static double[] computeGrad(double[][] j, double[] f)` |  |
| 265 | 11 | `private static Scaling computeJacScale(double[][] j, double[] old)` |  |
| 276 | 8 | `private static ColemanLi colemanLi(double[] x, double[] g, double[] lower, double[] upper)` |  |
| 284 | 6 | `private static Radius updateRadius(double delta, double actual, double predicted, double length, boolean hit)` |  |
| 290 | 4 | `private static int checkTermination(double reduction, double cost, double stepNorm, double xNorm, double ratio, double tolerance)` |  |
| 294 | 4 | `private static boolean inBounds(double[] x, double[] lower, double[] upper)` |  |
| 298 | 11 | `private static BoundStep stepSizeToBound(double[] x, double[] s, double[] lower, double[] upper)` |  |
| 309 | 12 | `private static int[] findActiveConstraints(double[] x, double[] lower, double[] upper, double tolerance)` |  |
| 321 | 9 | `private static double[] makeStrictlyFeasible(double[] x, double[] lower, double[] upper, double step)` |  |
| 330 | 8 | `private static double[] intersectTrustRegion(double[] x, double[] s, double delta)` |  |
| 338 | 10 | `private static Quadratic buildQuadratic(double[][] j, double[] g, double[] s, double[] diagonal, double[] origin)` |  |
| 348 | 7 | `private static Minimum minimizeQuadratic(Quadratic q, double lower, double upper)` |  |
| 355 | 5 | `private static double evaluateQuadratic(double[][] j, double[] g, double[] s, double[] diagonal)` |  |
| 360 | 1 | `private static double dot(double[] a, double[] b)` |  |
| 361 | 1 | `private static double norm(double[] a)` |  |
| 362 | 1 | `private static double[] matvec(double[][] a, double[] x)` |  |
| 363 | 1 | `private static double[] add(double[] a, double[] b)` |  |
| 364 | 1 | `private static double[] multiply(double[] a, double[] b)` |  |
| 365 | 1 | `private static double[] gNegate(double[] a)` |  |
| 366 | 1 | `private static void scaleInPlace(double[] a, double factor)` |  |
| 367 | 1 | `private static boolean finite(double[] a)` |  |
| 368 | 1 | `private static boolean finite(double[][] a)` |  |

