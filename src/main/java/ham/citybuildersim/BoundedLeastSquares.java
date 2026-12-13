package ham.citybuildersim;

import java.util.Arrays;
import org.ejml.data.DMatrixRMaj;
import org.ejml.dense.row.factory.DecompositionFactory_DDRM;
import org.ejml.interfaces.decomposition.SingularValueDecomposition_F64;

/*
 * Narrow Java translation of SciPy 1.18.1 scipy/optimize/_lsq/trf.py:
 * trf_bounds, trf_no_bounds, select_step (dense exact, linear loss, jac scaling).
 * common.py: compute_grad, compute_jac_scale, CL_scaling_vector,
 * solve_lsq_trust_region/phi_and_derivative, update_tr_radius, check_termination,
 * in_bounds, step_size_to_bound, find_active_constraints, make_strictly_feasible,
 * intersect_trust_region, build/evaluate/minimize_quadratic_1d.
 * Source: https://github.com/scipy/scipy/tree/v1.18.1/scipy/optimize/_lsq
 * SVD alone uses EJML 0.46.1 core and ddense (Apache-2.0); no solver/rank defaults.
 * Bundled licences: tools/credits/scipy/LICENSE and tools/credits/ejml/LICENSE.
 *
 * Copyright (c) 2001-2002 Enthought, Inc. 2003, SciPy Developers.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above
 *    copyright notice, this list of conditions and the following
 *    disclaimer in the documentation and/or other materials provided
 *    with the distribution.
 * 3. Neither the name of the copyright holder nor the names of its
 *    contributors may be used to endorse or promote products derived
 *    from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
/**
 * Dense trust-region reflective least squares for the coupled native sale system.
 * WHY: its current prices, buyer capacities and full-request quantities must converge
 * together, including when dependent allocation rows make the numerical system singular.
 */
final class BoundedLeastSquares {
    private static final double EPS = Math.ulp(1d);
    private static final double TOL = 10 * EPS;
    interface Problem {
        Evaluation evaluate(double[] x);
        default boolean ready(double[] x, Evaluation accepted) { return false; }
        default double tolerance() { return TOL; }
    }
    record Evaluation(double[] residual, double[][] jacobian, Object context) { }
    record Result(double[] x, Evaluation evaluation, int evaluations, int iterations,
                  int status, double optimality, double cost) { }
    private record Scaling(double[] scale, double[] inverse) { }
    private record ColemanLi(double[] v, double[] derivative) { }
    private record BoundStep(double stride, int[] hits) { }
    private record Step(double[] original, double[] hat, double predicted) { }
    private record TrustStep(double[] step, double alpha) { }
    private record Phi(double value, double derivative) { }
    private record Radius(double delta, double ratio) { }
    private record Quadratic(double a, double b, double c) { }
    private record Minimum(double stride, double value) { }
    private record Factor(double[] singular, double[][] v, double[] uf) { }

    static Result solve(Problem function, double[] initial, double[] lower,
                        double[] upper, int maxEvaluations) {
        if (maxEvaluations < 1) throw new IllegalArgumentException("no TRF budget");
        double tolerance = function.tolerance();
        boolean bounded = false;
        for (int c = 0; c < initial.length; c++) {
            if (!(lower[c] < upper[c])) throw new IllegalArgumentException("fixed columns must be eliminated");
            bounded |= lower[c] != Double.NEGATIVE_INFINITY || upper[c] != Double.POSITIVE_INFINITY;
        }
        if (!inBounds(initial, lower, upper)) throw new IllegalArgumentException("infeasible TRF seed");
        double[] x = bounded ? makeStrictlyFeasible(initial, lower, upper, 1e-10) : initial.clone();
        Evaluation accepted = function.evaluate(x);
        double[] f = accepted.residual;
        double[][] j = accepted.jacobian;
        if (!finite(f) || !finite(j)) throw new IllegalArgumentException("nonfinite initial TRF system");
        int m = f.length, n = x.length, nfev = 1, iterations = 0, status = 0;
        double cost = .5 * dot(f, f), alpha = 0;
        double[] g = computeGrad(j, f);
        Scaling scaling = computeJacScale(j, null);
        double[] scaledX = new double[n];
        ColemanLi initialCl = bounded ? colemanLi(x, g, lower, upper) : null;
        for (int c = 0; c < n; c++) {
            double v = bounded ? initialCl.v[c] : 1;
            if (bounded && initialCl.derivative[c] != 0) v *= scaling.inverse[c];
            scaledX[c] = x[c] * scaling.inverse[c] / Math.sqrt(v);
        }
        double delta = norm(scaledX);
        if (delta == 0) delta = 1;
        double gNorm;
        while (true) {
            ColemanLi cl = bounded ? colemanLi(x, g, lower, upper) : null;
            gNorm = 0;
            for (int c = 0; c < n; c++) gNorm = Math.max(gNorm, Math.abs(g[c] * (bounded ? cl.v[c] : 1)));
            // Readiness sees only the accepted outer iterate, including after rejected trials.
            if (function.ready(x, accepted)) { status = 5; break; }
            if (gNorm < tolerance) status = 1;
            if (status != 0 || nfev == maxEvaluations) break;
            double[] d = new double[n], diagonal = bounded ? new double[n] : null, gh = new double[n];
            for (int c = 0; c < n; c++) {
                double v = bounded ? cl.v[c] : 1;
                if (bounded && cl.derivative[c] != 0) v *= scaling.inverse[c];
                d[c] = Math.sqrt(v) * scaling.scale[c];
                gh[c] = d[c] * g[c];
                if (bounded) diagonal[c] = g[c] * cl.derivative[c] * scaling.scale[c];
            }
            double[][] jh = new double[m][n];
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) jh[r][c] = j[r][c] * d[c];
            Factor factor = factor(jh, diagonal, f);
            double theta = Math.max(.995, 1 - gNorm), actual = -1, nextCost = cost;
            double[] nextX = x;
            Evaluation trial = accepted;
            while (actual <= 0 && nfev < maxEvaluations) {
                // m is the original F row count, including after column reduction.
                TrustStep trust = solveTrustRegion(n, m, factor, delta, alpha);
                alpha = trust.alpha;
                double[] ph = trust.step, p = multiply(d, ph);
                Step step = bounded ? selectStep(x, jh, diagonal, gh, p, ph, d, delta, lower, upper, theta)
                                    : new Step(p, ph, -evaluateQuadratic(jh, gh, ph, null));
                nextX = add(x, step.original);
                if (bounded) nextX = makeStrictlyFeasible(nextX, lower, upper, 0);
                trial = function.evaluate(nextX); nfev++;
                double hatNorm = norm(step.hat);
                if (!finite(trial.residual)) { delta = .25 * hatNorm; continue; }
                nextCost = .5 * dot(trial.residual, trial.residual);
                actual = cost - nextCost;
                Radius radius = updateRadius(delta, actual, step.predicted, hatNorm, hatNorm > .95 * delta);
                status = checkTermination(actual, cost, norm(step.original), norm(x), radius.ratio, tolerance);
                if (status != 0) break;
                alpha *= delta / radius.delta;
                delta = radius.delta;
            }
            if (actual > 0) {
                x = nextX; accepted = trial; f = trial.residual; j = trial.jacobian; cost = nextCost;
                g = computeGrad(j, f); scaling = computeJacScale(j, scaling.inverse);
            }
            iterations++;
        }
        return new Result(x, accepted, nfev, iterations, status, gNorm, cost);
    }

    private static Factor factor(double[][] jh, double[] diagonal, double[] f) {
        int m = jh.length, n = jh[0].length;
        double[][] augmented = new double[m + (diagonal == null ? 0 : n)][n];
        for (int r = 0; r < m; r++) System.arraycopy(jh[r], 0, augmented[r], 0, n);
        if (diagonal != null) for (int c = 0; c < n; c++) augmented[m + c][c] = Math.sqrt(diagonal[c]);
        DMatrixRMaj matrix = new DMatrixRMaj(augmented);
        SingularValueDecomposition_F64<DMatrixRMaj> svd = DecompositionFactory_DDRM.svd(augmented.length, n, true, true, true);
        if (!svd.decompose(matrix)) throw new IllegalStateException("EJML decomposition failed");
        DMatrixRMaj um = svd.getU(null, false), vm = svd.getV(null, false);
        double[] s = Arrays.copyOf(svd.getSingularValues(), svd.numberOfSingularValues());
        double[][] u = new double[um.numRows][um.numCols], v = new double[vm.numRows][vm.numCols];
        for (int r = 0; r < u.length; r++) System.arraycopy(um.data, r * um.numCols, u[r], 0, um.numCols);
        for (int r = 0; r < v.length; r++) System.arraycopy(vm.data, r * vm.numCols, v[r], 0, vm.numCols);
        // EJML does not promise order: sort singular values and both vector columns together.
        for (int i = 0; i < s.length; i++) {
            int best = i;
            for (int j = i + 1; j < s.length; j++) if (s[j] > s[best]) best = j;
            if (best != i) {
                double t = s[i]; s[i] = s[best]; s[best] = t;
                for (double[] row : u) { t = row[i]; row[i] = row[best]; row[best] = t; }
                for (double[] row : v) { t = row[i]; row[i] = row[best]; row[best] = t; }
            }
        }
        for (int i = 0; i < s.length; i++) if (!(Double.isFinite(s[i]) && s[i] >= 0 && (i == 0 || s[i - 1] >= s[i])))
            throw new IllegalStateException("nonfinite/unordered singular values");
        double[] uf = new double[s.length];
        for (int c = 0; c < uf.length; c++) for (int r = 0; r < m; r++) uf[c] += u[r][c] * f[r];
        return new Factor(s, v, uf);
    }

    private static TrustStep solveTrustRegion(int n, int m, Factor factor, double delta, double initialAlpha) {
        double[] s = factor.singular, uf = factor.uf, suf = multiply(s, uf);
        boolean fullRank = m >= n && s[s.length - 1] > EPS * m * s[0];
        if (fullRank) {
            double[] coefficients = new double[s.length];
            for (int c = 0; c < s.length; c++) coefficients[c] = -uf[c] / s[c];
            double[] p = matvec(factor.v, coefficients);
            if (norm(p) <= delta) return new TrustStep(p, 0);
        }
        double upper = norm(suf) / delta, lower = 0;
        if (fullRank) { Phi phi = phi(0, suf, s, delta); lower = -phi.value / phi.derivative; }
        double alpha = !fullRank && initialAlpha == 0 ? Math.max(.001 * upper, Math.sqrt(lower * upper)) : initialAlpha;
        for (int iteration = 0; iteration < 10; iteration++) {
            if (alpha < lower || alpha > upper) alpha = Math.max(.001 * upper, Math.sqrt(lower * upper));
            Phi phi = phi(alpha, suf, s, delta);
            if (phi.value < 0) upper = alpha;
            double ratio = phi.value / phi.derivative;
            lower = Math.max(lower, alpha - ratio);
            alpha -= (phi.value + delta) * ratio / delta;
            if (Math.abs(phi.value) < .01 * delta) break;
        }
        double[] coefficients = new double[s.length];
        for (int c = 0; c < s.length; c++) coefficients[c] = -suf[c] / (s[c] * s[c] + alpha);
        double[] p = matvec(factor.v, coefficients);
        scaleInPlace(p, delta / norm(p));
        return new TrustStep(p, alpha);
    }

    private static Phi phi(double alpha, double[] suf, double[] s, double delta) {
        double[] values = new double[s.length]; double derivative = 0;
        for (int c = 0; c < s.length; c++) {
            double denominator = s[c] * s[c] + alpha;
            values[c] = suf[c] / denominator;
            derivative += suf[c] * suf[c] / (denominator * denominator * denominator);
        }
        double length = norm(values);
        return new Phi(length - delta, -derivative / length);
    }

    private static Step selectStep(double[] x, double[][] jh, double[] diagonal, double[] gh,
                                   double[] p, double[] ph, double[] d, double delta,
                                   double[] lower, double[] upper, double theta) {
        if (inBounds(add(x, p), lower, upper)) return new Step(p, ph, -evaluateQuadratic(jh, gh, ph, diagonal));
        BoundStep bound = stepSizeToBound(x, p, lower, upper);
        double[] rh = ph.clone();
        for (int c = 0; c < rh.length; c++) if (bound.hits[c] != 0) rh[c] *= -1;
        double[] r = multiply(d, rh);
        scaleInPlace(p, bound.stride); scaleInPlace(ph, bound.stride);
        double[] onBound = add(x, p);
        double toTr = intersectTrustRegion(ph, rh, delta)[1];
        double toBound = stepSizeToBound(onBound, r, lower, upper).stride;
        double stride = Math.min(toBound, toTr), strideLower, strideUpper;
        if (stride > 0) {
            strideLower = (1 - theta) * bound.stride / stride;
            strideUpper = stride == toBound ? theta * toBound : toTr;
        } else { strideLower = 0; strideUpper = -1; }
        double rValue = Double.POSITIVE_INFINITY;
        if (strideLower <= strideUpper) {
            Quadratic q = buildQuadratic(jh, gh, rh, diagonal, ph);
            Minimum minimum = minimizeQuadratic(q, strideLower, strideUpper);
            scaleInPlace(rh, minimum.stride);
            rh = add(rh, ph); r = multiply(rh, d); rValue = minimum.value;
        }
        scaleInPlace(p, theta); scaleInPlace(ph, theta);
        double pValue = evaluateQuadratic(jh, gh, ph, diagonal);
        double[] agh = gNegate(gh), ag = multiply(d, agh);
        toTr = delta / norm(agh); toBound = stepSizeToBound(x, ag, lower, upper).stride;
        double agStride = toBound < toTr ? theta * toBound : toTr;
        Minimum minimum = minimizeQuadratic(buildQuadratic(jh, gh, agh, diagonal, null), 0, agStride);
        scaleInPlace(agh, minimum.stride); scaleInPlace(ag, minimum.stride);
        if (pValue < rValue && pValue < minimum.value) return new Step(p, ph, -pValue);
        if (rValue < pValue && rValue < minimum.value) return new Step(r, rh, -rValue);
        return new Step(ag, agh, -minimum.value);
    }

    private static double[] computeGrad(double[][] j, double[] f) {
        double[] g = new double[j[0].length];
        for (int r = 0; r < j.length; r++) for (int c = 0; c < g.length; c++) g[c] += j[r][c] * f[r];
        return g;
    }
    private static Scaling computeJacScale(double[][] j, double[] old) {
        double[] inverse = new double[j[0].length], scale = new double[inverse.length];
        for (double[] row : j) for (int c = 0; c < inverse.length; c++) inverse[c] += row[c] * row[c];
        for (int c = 0; c < inverse.length; c++) {
            inverse[c] = Math.sqrt(inverse[c]);
            if (old == null) { if (inverse[c] == 0) inverse[c] = 1; }
            else inverse[c] = Math.max(inverse[c], old[c]);
            scale[c] = 1 / inverse[c];
        }
        return new Scaling(scale, inverse);
    }
    private static ColemanLi colemanLi(double[] x, double[] g, double[] lower, double[] upper) {
        double[] v = new double[x.length], derivative = new double[x.length]; Arrays.fill(v, 1);
        for (int c = 0; c < x.length; c++) {
            if (g[c] < 0 && Double.isFinite(upper[c])) { v[c] = upper[c] - x[c]; derivative[c] = -1; }
            if (g[c] > 0 && Double.isFinite(lower[c])) { v[c] = x[c] - lower[c]; derivative[c] = 1; }
        }
        return new ColemanLi(v, derivative);
    }
    private static Radius updateRadius(double delta, double actual, double predicted, double length, boolean hit) {
        double ratio = predicted > 0 ? actual / predicted : predicted == 0 && actual == 0 ? 1 : 0;
        if (ratio < .25) delta = .25 * length;
        else if (ratio > .75 && hit) delta *= 2;
        return new Radius(delta, ratio);
    }
    private static int checkTermination(double reduction, double cost, double stepNorm, double xNorm, double ratio, double tolerance) {
        boolean f = reduction < tolerance * cost && ratio > .25, x = stepNorm < tolerance * (tolerance + xNorm);
        return f && x ? 4 : f ? 2 : x ? 3 : 0;
    }
    private static boolean inBounds(double[] x, double[] lower, double[] upper) {
        for (int c = 0; c < x.length; c++) if (!(x[c] >= lower[c] && x[c] <= upper[c])) return false;
        return true;
    }
    private static BoundStep stepSizeToBound(double[] x, double[] s, double[] lower, double[] upper) {
        double[] steps = new double[x.length]; Arrays.fill(steps, Double.POSITIVE_INFINITY);
        double minimum = Double.POSITIVE_INFINITY;
        for (int c = 0; c < x.length; c++) {
            if (s[c] != 0) steps[c] = Math.max((lower[c] - x[c]) / s[c], (upper[c] - x[c]) / s[c]);
            minimum = Math.min(minimum, steps[c]);
        }
        int[] hits = new int[x.length];
        for (int c = 0; c < x.length; c++) if (steps[c] == minimum) hits[c] = (int)Math.signum(s[c]);
        return new BoundStep(minimum, hits);
    }
    private static int[] findActiveConstraints(double[] x, double[] lower, double[] upper, double tolerance) {
        int[] active = new int[x.length];
        for (int c = 0; c < x.length; c++) {
            if (tolerance == 0) { if (x[c] <= lower[c]) active[c] = -1; if (x[c] >= upper[c]) active[c] = 1; }
            else {
                double lowDistance = x[c] - lower[c], highDistance = upper[c] - x[c];
                if (Double.isFinite(lower[c]) && lowDistance <= Math.min(highDistance, tolerance * Math.max(1, Math.abs(lower[c])))) active[c] = -1;
                if (Double.isFinite(upper[c]) && highDistance <= Math.min(lowDistance, tolerance * Math.max(1, Math.abs(upper[c])))) active[c] = 1;
            }
        }
        return active;
    }
    private static double[] makeStrictlyFeasible(double[] x, double[] lower, double[] upper, double step) {
        double[] result = x.clone(); int[] active = findActiveConstraints(x, lower, upper, step);
        for (int c = 0; c < x.length; c++) {
            if (active[c] == -1) result[c] = step == 0 ? Math.nextAfter(lower[c], upper[c]) : lower[c] + step * Math.max(1, Math.abs(lower[c]));
            if (active[c] == 1) result[c] = step == 0 ? Math.nextAfter(upper[c], lower[c]) : upper[c] - step * Math.max(1, Math.abs(upper[c]));
            if (result[c] < lower[c] || result[c] > upper[c]) result[c] = .5 * (lower[c] + upper[c]);
        }
        return result;
    }
    private static double[] intersectTrustRegion(double[] x, double[] s, double delta) {
        double a = dot(s, s), b = dot(x, s), c = dot(x, x) - delta * delta;
        if (a == 0) throw new IllegalArgumentException("zero trust-region direction");
        if (c > 0) throw new IllegalArgumentException("point outside trust region");
        double root = Math.sqrt(b * b - a * c), q = -(b + Math.copySign(root, b));
        double first = q / a, second = c / q;
        return first < second ? new double[]{first, second} : new double[]{second, first};
    }
    private static Quadratic buildQuadratic(double[][] j, double[] g, double[] s, double[] diagonal, double[] origin) {
        double[] v = matvec(j, s); double a = dot(v, v), b = dot(g, s), c = 0;
        if (diagonal != null) a += dot(multiply(s, diagonal), s);
        a *= .5;
        if (origin != null) {
            double[] u = matvec(j, origin); b += dot(u, v); c = .5 * dot(u, u) + dot(g, origin);
            if (diagonal != null) { b += dot(multiply(origin, diagonal), s); c += .5 * dot(multiply(origin, diagonal), origin); }
        }
        return new Quadratic(a, b, c);
    }
    private static Minimum minimizeQuadratic(Quadratic q, double lower, double upper) {
        double[] t = {lower, upper, Double.NaN}; int count = 2;
        if (q.a != 0) { double extremum = -.5 * q.b / q.a; if (lower < extremum && extremum < upper) t[count++] = extremum; }
        double bestT = t[0], best = t[0] * (q.a * t[0] + q.b) + q.c;
        for (int k = 1; k < count; k++) { double value = t[k] * (q.a * t[k] + q.b) + q.c; if (value < best) { best = value; bestT = t[k]; } }
        return new Minimum(bestT, best);
    }
    private static double evaluateQuadratic(double[][] j, double[] g, double[] s, double[] diagonal) {
        double[] js = matvec(j, s); double q = dot(js, js);
        if (diagonal != null) q += dot(multiply(s, diagonal), s);
        return .5 * q + dot(s, g);
    }
    private static double dot(double[] a, double[] b) { double sum = 0; for (int k = 0; k < a.length; k++) sum += a[k] * b[k]; return sum; }
    private static double norm(double[] a) { return Math.sqrt(dot(a, a)); }
    private static double[] matvec(double[][] a, double[] x) { double[] y = new double[a.length]; for (int r = 0; r < a.length; r++) y[r] = dot(a[r], x); return y; }
    private static double[] add(double[] a, double[] b) { double[] result = a.clone(); for (int c = 0; c < a.length; c++) result[c] += b[c]; return result; }
    private static double[] multiply(double[] a, double[] b) { double[] result = a.clone(); for (int c = 0; c < a.length; c++) result[c] *= b[c]; return result; }
    private static double[] gNegate(double[] a) { double[] result = a.clone(); scaleInPlace(result, -1); return result; }
    private static void scaleInPlace(double[] a, double factor) { for (int c = 0; c < a.length; c++) a[c] *= factor; }
    private static boolean finite(double[] a) { for (double value : a) if (!Double.isFinite(value)) return false; return true; }
    private static boolean finite(double[][] a) { for (double[] row : a) if (!finite(row)) return false; return true; }
}
