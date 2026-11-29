# BAY1: the bay in the renters' choice

Queued by RES4 on 2026-11-29. The detail is in docs/queue/RES4-notes.md, under "Calibration against reality" and
"Calls taken during the build".

## The fault

RES4 bills a car's bay only after the household has chosen its home. Take-up then depends on one binary test: is
the household's budget, less its rent, at least the pool's ask? At real prices the answer is nearly always yes.
ParkingCheck 17 measured an arc elasticity of 0 for the bays let, from 0.5 to 2 times the ask. The first funded
need dropped out only at 23.6 times the ask (3.19 times with cars held at 0.6 a household).

Real unbundled parking does respond to its price:

- Pricing parking at its full cost cuts demand by 10-30% (VTPI, citing Lehner & Peer 2019).
- In San Francisco's housing lotteries, 38% of households owned a car in buildings without parking, against
  over 81% with a space a unit (Millard-Ball et al., Urban Studies 2022).

In the real world the response comes through the choice of home and the choice to own a car. The model has it
only through two paths: Motoring's transit comparison, where `Parking.newCarParking()` enters a car's full cost,
and the housing budget's fixed bills a month later.

## What to build

- **The renters' choice:** carry the household's cars in `HousingChoice.Demand` and a door's expected parking
  in `Offer`. The figure is `Parking.quote(home, dwelling, carsPerHousehold, householdsPerDoor)`, already
  public, at the pool's ask. A household with a car then weighs a home with an included bay against one
  without, by what each costs it in all.
- **The car buyer, where transit does not cover:** let a car's full cost, the ask included, move ownership
  against income. Today the ask moves ownership only through the transit ceiling.
- **The measurement:** take ParkingCheck 17's fee sensitivity again. Its elasticity should sit within the
  real range.

## What it must keep

- RES3's clearing identities and HousingChoiceCheck.
- ParkingCheck's S = I + L + V, and a money audit exact to the cent.
- No deleted car on a shortage, and no new rule forbidding a car where there is no bay (RES4.md).
