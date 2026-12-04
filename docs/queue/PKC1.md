# PKC1 — parking needs cross the lease and live censuses

HCT1's print-only ParkingCheck observation finds an exact comparison gap in
section 13's unchanged C08 city, fourth play and the existing pure re-strike.
Actual car stock is 480.6628849086435 before and after, bit for bit. But private,
included and leased bays plus full-pool, priced-out, no-supply, no-home and
outside counts exceed that stock by .74038025831021.

This is not yet a physical-car conservation identity. Parking.month estimates
cars on a lease as lease households times the live cell's car rate, while
Household.totalCars uses live cell households. STUDENT has lease HH
5.16471799216091 versus live HH 4.9214805100587204 at .9478847271892642 cars/HH:
4.8955573050089285 cars on housing versus 4.664996210644291 physical cars.
The positive overclaims across non-outside cells sum to .7403802583102327;
noHome clamps the opposite difference at zero and cannot net these overclaims.

The source seam is clearTypedHousing's detached projected census, through
strikeHousingBudgets/housingCensusCells, against Parking.month's live balance
cells and saved housing leases. Why those counts remain apart is not resolved.
Find whether this is legitimate projected demand or a stale phase/count error,
and establish the correct identity before mending it. Do not label it rounding,
claim deleted cars from this sum, or add a tolerance that swallows the gap.

Cause the lease/live mismatch in a small ParkingCheck fixture using the actual
model, show the resulting correct law red before a repair, and preserve actual
car stocks, households, people, doors, rents, parking supply, unserved-reason
accounting, all money audits and save/continuation checks. If the quantities
intentionally describe different censuses, make their meaning explicit and test
the separate valid laws. No HCT1 model repair or assignment-conservation waiver
is implied by this finding.

Evidence: `hct1-read2/target/checks/ParkingCheck.log`, its frozen reversible
observer manifest `target/HCT1-parking-budget-manifest.json`, and the parsed
`target/HCT1-parking-budget-details.txt`; see [HCT1 notes](HCT1-notes.md).
Use Where for the named methods; line numbers in the observation are not current.

For the manual: none until the quantities' intended census is established.
