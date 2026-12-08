# Current-main measurements

Median annual ratios; flows summed before division, stocks averaged. Source: the adjacent annual CSVs and summary.json. Percentages below are percentages of native GDP unless a column says otherwise. Separate component medians need not sum to 100%; the underlying monthly GDP identities are checked.

| city/window | C | counter paid | meals paid | desired wealth term | spending base, years GDP |
|---|---:|---:|---:|---:|---:|
| seed 0 | 34.622 | 7.797 | 4.018 | 8.232 | 2.047 |
| seed 1 | 34.670 | 7.273 | 3.640 | 7.543 | 1.906 |
| Rotterdam | 28.583 | 5.346 | 2.916 | 5.676 | 1.422 |
| seed 0, old | 37.524 | 8.729 | 4.361 | 8.888 | 2.228 |
| seed 0, LQ1 full-window convention | 35.910 | 8.145 | 4.143 | 8.530 | 2.112 |

| city/window | booked counter C | other booked C | other C required at 67.6%, fixed Y and unchanged booked counter |
|---|---:|---:|---:|---:|
| seed 0 | 7.778 | 25.689 | 59.822 |
| seed 1 | 7.230 | 26.952 | 60.370 |
| Rotterdam | 5.303 | 22.860 | 62.297 |
| seed 0, old | 8.750 | 28.862 | 58.850 |
| seed 0, LQ1 full-window convention | 8.100 | 27.558 | 59.500 |

Booked counter C uses the prior monthly payment, under the pinned original player's no-currency-reform proof. It excludes scrap sales; live payments are shown separately above. Present and required other C are separate medians: subtracting those displayed columns need not equal the median annual target gap.

| city/window | matched .4 booked counter | other C after fully reclassifying the paid diversion, fixed Y | other C required at 67.6%, that counter and fixed Y |
|---|---:|---:|---:|
| seed 0 | 3.374 | 30.948 | 64.226 |
| seed 1 | 3.175 | 31.551 | 64.425 |
| Rotterdam | 2.431 | 26.120 | 65.169 |
| seed 0, old | 3.604 | 34.036 | 63.996 |
| seed 0, LQ1 full-window convention | 3.442 | 32.391 | 64.158 |

This reclassification uses the previous month's paid wealth attribution for both sides, preserving native annual C and Y by construction. It is a phase-aligned component sensitivity, not a prediction of sales after changing desired shares or building services. The annual target gap is unchanged.

| city/window | paid wealth / counter bills, % | matched paid-diversion counter / native GDP | unconstrained frozen counter coefficient, fraction | meals / BEA food services, times |
|---|---:|---:|---:|---:|
| seed 0 | 95.242 | 3.376 | 1.239 | 0.958 |
| seed 1 | 95.015 | 3.181 | 1.329 | 0.868 |
| Rotterdam | 93.147 | 2.439 | 1.855 | 0.695 |
| seed 0, old | 97.972 | 3.615 | 1.093 | 1.040 |
| seed 0, LQ1 full-window convention | 97.085 | 3.445 | 1.175 | 0.988 |

| city/window | DPI | fixed-Y gap to 67.6% | net new fully domestic C needed | C after fees-only bridge | C after gross social-service bridge (not BEA PCE) |
|---|---:|---:|---:|---:|---:|
| seed 0 | 31.510 | 32.978 | 101.783 | 36.288 | 43.151 |
| seed 1 | 31.183 | 32.930 | 101.636 | 36.322 | 43.705 |
| Rotterdam | 28.799 | 39.017 | 120.424 | 29.613 | 36.372 |
| seed 0, old | 33.584 | 30.076 | 92.827 | 39.410 | 47.150 |
| seed 0, LQ1 full-window convention | 32.590 | 31.690 | 97.809 | 37.624 | 44.869 |

| city/window | investment / GDP | government / GDP | net exports / GDP | NX after fixed-Y C/NX shift (unfunded accounting option) |
|---|---:|---:|---:|---:|
| seed 0 | 6.136 | 12.103 | 41.665 | 12.746 |
| seed 1 | 11.656 | 12.396 | 37.998 | 7.757 |
| Rotterdam | 12.199 | 11.285 | 45.198 | 9.133 |
| seed 0, old | 2.018 | 13.906 | 46.109 | 16.419 |
| seed 0, LQ1 full-window convention | 2.766 | 12.966 | 43.619 | 15.020 |

| city/window | matched paid debit released | .6 of desired wealth term | additional meals, generous upper bound | cash retained with meals | all-local C/new GDP | all-travel C/new GDP | mixed C/new GDP |
|---|---:|---:|---:|---:|---:|---:|---:|
| seed 0 | 4.454 | 4.939 | 3.282 | 0.645 | 33.750 | 35.471 | 34.123 |
| seed 1 | 4.044 | 4.526 | 3.480 | 0.442 | 34.102 | 35.316 | 34.422 |
| Rotterdam | 2.958 | 3.406 | 2.508 | 0.330 | 28.103 | 29.097 | 28.269 |
| seed 0, old | 5.104 | 5.333 | 4.031 | 0.169 | 36.550 | 38.301 | 36.972 |
| seed 0, LQ1 full-window convention | 4.749 | 5.118 | 3.667 | 0.427 | 34.925 | 36.731 | 35.362 |

The local/travel/mixed arms retain zero released household cash at the matched transaction. The cut-only arm retains the whole released-debit column. These side books recognize live payments and marginal procurement simultaneously at current quotes, using native C/GDP as a reference baseline. Native counter statements lag those payments by one month: the scenario ratios are illustrative sensitivities, not booking-aligned annual replacements or played economies.

| city/window | total meals at generous bound / native GDP | bound meals / BEA food services, times |
|---|---:|---:|
| seed 0 | 7.781 | 1.855 |
| seed 1 | 7.223 | 1.722 |
| Rotterdam | 5.276 | 1.258 |
| seed 0, old | 8.510 | 2.029 |
| seed 0, LQ1 full-window convention | 8.159 | 1.946 |

| city/window | neutral local receipts | neutral travel | neutral travel / BEA gross outward travel, times | 75/25 world cash change (negative means retained in city) |
|---|---:|---:|---:|---:|
| seed 0 | 2.061 | 2.461 | 2.959 | -1.327 |
| seed 1 | 1.845 | 2.207 | 2.653 | -1.200 |
| Rotterdam | 1.384 | 1.578 | 1.897 | -0.825 |
| seed 0, old | 2.265 | 2.846 | 3.422 | -1.570 |
| seed 0, LQ1 full-window convention | 2.120 | 2.665 | 3.205 | -1.471 |

Neutral preserves the former foreign payment and household debit under zero-new-import local services, so C and GDP are unchanged in its fixed books. It does not establish a household wealth bound.

| city, endpoint | cut-only cash accumulated since m2 / native endpoint-year GDP |
|---|---:|
| seed0, m2400 | 1.824 |
| seed1, m2400 | 1.903 |
| rotterdam, m2400 | 1.585 |
| seed0, m3996 | 1.111 |

This is accumulated released cash with the native path otherwise fixed. It is not a simulated wealth path, an annual median, or an addition normalized by the candidate economy's GDP.

| seed 0, year ending | C/GDP | counter/GDP | meals/GDP | desired wealth/GDP | spending base/annual GDP |
|---|---:|---:|---:|---:|---:|
| 240 | 36.643 | 6.301 | 1.258 | 6.101 | 1.611 |
| 600 | 28.743 | 4.752 | 2.314 | 4.197 | 1.016 |
| 1200 | 38.012 | 9.905 | 4.952 | 9.705 | 2.471 |
| 2400 | 41.676 | 9.057 | 4.665 | 9.552 | 2.453 |
| 3996 | 32.908 | 7.406 | 3.702 | 7.712 | 1.917 |
