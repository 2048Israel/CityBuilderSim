# MED2 notes: health, today's causes (work in progress)

## Where it stands (12-02 evening)

The model is in (8008ad532): CausesOfDeath's five, the shares, H, T in Game,
the booking, the state. The harness's sections 11-15 are written
(CausesOfDeathCheck: shares, history, conservation, naming, save, the life
tables played through LongPlaytest.passiveObserver); PanelPagesCheck's era
rule restated; SaveFileCheck and ReadPathCheck read the new getters; the
attribution and licences entries written. Next: read the life-table run, set
ELDER_EXCESS_1921/1951/1981 (now placeholders = ELDER_EXCESS_2000), rerun,
record each fit and its error here; then the uncapped-ring fixture (red: the
T may push a band to the cap in 1918), then --fast and the pick.

## The plan (decided, to build)

- Five causes at the end of `CausesOfDeath.Cause`: HEART, STROKE, CANCER,
  DIABETES, KIDNEY. `TODAY_SHARE[c][b]` = Canada 2024 rate / base(b) (health.md
  3.1 table; pneumonia, TB and children's diarrhoea today's level from
  health/polio-and-after-1980.md 4a-4c, H = 1).
- `baseFactor(b, month, rows)` = 1 + sum s(c,b) (H(c,b,t) A(c,t) - 1); exactly 1
  for babies, children, and from 2024 on. Game applies it to the blended
  `mortalityFactors` after `Unemployment.blendMortality` (blendMortality and
  attributeDeaths are homogeneous of degree 1 in (factors, uncared), so one
  multiply equals scaling all three `Healthcare.mortalityFactors` calls;
  attributeDeaths' shares unchanged).
- Booking: the base's deaths by band are `cohorts.getDying(b) -
  getIllnessDeaths(b) - getKilled(b) - getCauseDeaths(b)` (existing getters: no
  PopulationCohorts change, so HF1's methods are untouched). Named share
  s H A / T, the rest (1 - sum s) / T; assert named + rest = base by band.
- Elders' heart and stroke H fitted at 1921, 1951, 1981 against the life
  tables below, in a real run (LongPlaytest.probeCity + probePlay to 1982).
- Save: getState/restore lengths grow (12 causes), plus the rest ("other
  causes") booked; old saves: restore refuses the old length, reset (zeros):
  incomplete, not wrong, no format bump.
- PanelPagesCheck's "at 2100 no cause belongs" must be restated: heart
  disease kills in 2100 (check reality).

## The life tables (Nagnur 1986, Statistics Canada 89-506, Appendix D, both sexes, read from the PDF, "page")

PDF: https://publications.gc.ca/collections/collection_2016/statcan/CS89-506-1986.pdf
(Canada pages: PDF p.81, p.140, p.206). Licence: Statistics Canada Open
Licence reference-year rule as for 11-516-X (CRL2) - to confirm in the notes.
A local copy: C:\Users\Jerus\AppData\Local\Temp\med2-lt\nagnur\.

Ages 0, 1, 5, 10, ..., 85, 90 (90+ interval).

1921 (1920-22)
- lx: 100000 91774 89179 87970 87087 85854 84264 82586 80892 78884 76633 73859 70244 65211 58615 49314 37103 23743 12026 4051
- Tx: 5972624 5878313 5518588 5075715 4638066 4205567 3780181 3363036 2954274 2554719 2165767 1789254 1428527 1089266 778811 507820 290932 138920 50621 12024

1951 (1950-52)
- lx: 100000 96205 95479 95099 94776 94267 93607 92942 92141 91076 89489 87042 83408 78066 70432 60418 47426 31830 16720 5993
- Tx: 6850753 6753587 6370870 5894427 5419714 4947038 4477321 4010920 3548130 3089924 2638224 2196469 1769739 1365219 992999 664757 393985 195403 75042 20158

1981 (1980-82)
- lx: 100000 99049 98840 98699 98547 98116 97617 97151 96671 95997 94956 93257 90544 86412 80375 71772 60328 46044 30100 15287
- Tx: 7538670 7439366 7043773 6549927 6056754 5565025 5075686 4588770 4104172 3622385 3144789 2673907 2213896 1770813 1352914 971420 639985 373117 182649 69320
