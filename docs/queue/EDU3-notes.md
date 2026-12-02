# EDU3 - notes (with TG1)

Briefs: EDU3 is `docs/queue/EDU2-notes.md`, Calls; TG1 is `docs/queue/RES3-notes.md` (grep TG1). Branch `batch/EDU3`, cut from 2323f9252 (0.9.256).

## Where it stands (WIP, 2026-12-02 16:20, the laptop going offline until 21:30)

Done:
- TG1: `TaxPolicy.grantBill`'s TUITION_SHARE has the `students > 0` guard SURPLUS_SHARE has, with its javadoc. Not yet checked.

Decided for EDU3 (not yet coded):
- Series (fetched): NCES Digest 2022 table 201.20 (grades 9-12 / pop 14-17, %): 1890 5.6, 1900 10.2, 1910 14.3,
  1920 31.2, 1930 50.7, 1940 72.6, 1950 76.1, fall 1959 83.4, fall 1969 92.2, fall 1990 95.8 (= fall 2021's 95.8, FOUNDING_HIGH);
  table 201.10 (public enrolment as % of 5-17): 1900 71.9, 1910 74.2, 1920 78.3, 1930 81.7, 1940 84.4, 1950 83.1, 1960 82.2,
  1970 87.0, 1980 86.7, 1990 90.2, 2000 88.7, 2010 91.6, 2020 94.9. NCES is a US federal work (public domain).
- Attendance(stage, month) for a city founded the 1900 way (gate as Game's apprentice line, foundedUnfitted()); 1 for every
  other city, so its arithmetic is bit for bit main's (x*1.0 == x). A new class like ArrivalMix (knots by January of the
  school year's spring, lerp by month; from the last knot's January on, 1). Normalisation still to settle: the year's ratio
  over today's (high over FOUNDING_HIGH .958; elementary/middle over 2019-20's 94.9, or raw against EDU2's every child).
- Education.advanceMonth: need = age x attendance; coverage = cover(places, need); enrolled = min(places, age x a x basic) for
  high; diplomas(teens, a_H x basic, afford); schoolLeavers() the same. Live binding set where Game builds Education
  (Game L575 and the load path), like setStudyFinance. FOUNDING_HIGH_1900 .102 (one in ten).
- BuildAdvice.schoolNeed (L961, SW3's hunk is at L1432, no meeting): read Education's need, not its own copy.
- Getters: taught + unseated + not attending = the age, asserted every month of a played 1900 city.

Next steps: TG1's check in EducationCheck section 13 (unit: grantBill TUITION_SHARE with 0 students is 0; red on main) and a
played first-intake fixture; then EDU3's class, Education's changes, the check (new harness + Village1900Check/FoundingSchoolsCheck
restated where they assert 1900 has no high school); then LongPlaytest once to read the own-line count (UnsettledIncome will
be 0 of 240 after TG1: find the other cause, the assertion at LongPlaytest L10474).
