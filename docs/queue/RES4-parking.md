# RES4: the parking measurements

Money is in the game's model money: thousands at the founding price level, so a figure times 1000 over PriceLevel.FACTOR (0.025883) is present-day dollars (the `$` columns). A leasing household is one lease bay (the model's saturation is one car a household, and the forms that let bays have none of their own).

## a) the recipes C01-C14 at this city's structure and land values

| form | doors | private bays per door | included bays per door | shared bays per structure | lettable per structure | optional capital per bay | anchor per bay-month | anchor $ | phi |
|---|---|---|---|---|---|---|---|---|---|
| C01 Compact house | 1 | 1.000 | 0.000 | 0 | 0 | 0.00000 | 0.00000 | 0.00 | 0.00000 |
| C02 House | 1 | 1.000 | 0.000 | 0 | 0 | 0.00000 | 0.00000 | 0.00 | 0.00000 |
| C03 Large house | 1 | 2.000 | 0.000 | 0 | 0 | 0.00000 | 0.00000 | 0.00 | 0.00000 |
| C04 Duplex | 2 | 1.000 | 0.000 | 0 | 0 | 0.00000 | 0.00000 | 0.00 | 0.00000 |
| C05 Terrace | 6 | 1.000 | 0.000 | 0 | 0 | 0.00000 | 0.00000 | 0.00 | 0.00000 |
| C06 Studio Apartments | 80 | 0.000 | 0.000 | 20 | 20 | 0.152655 | 0.000737835 | 28.51 | 0.00797 |
| C07 Mixed walk-up | 24 | 0.000 | 0.167 | 12 | 8 | 0.152676 | 0.000737936 | 28.51 | 0.00725 |
| C08 Low-Rise Apartments | 63 | 0.000 | 0.000 | 32 | 32 | 0.152655 | 0.000737834 | 28.51 | 0.01074 |
| C09 Mixed mid-rise | 64 | 0.000 | 0.125 | 32 | 24 | 0.152681 | 0.000737956 | 28.51 | 0.00813 |
| C10 Mixed tower | 160 | 0.000 | 0.100 | 80 | 64 | 1.84114 | 0.00889885 | 343.80 | 0.08352 |
| C11 Large apartment block | 360 | 0.000 | 0.067 | 180 | 156 | 0.152721 | 0.000738151 | 28.52 | 0.00968 |
| C12 Large high-rise | 400 | 0.000 | 0.120 | 240 | 192 | 2.02369 | 0.00978118 | 377.89 | 0.09484 |
| C13 Very tall tower | 800 | 0.000 | 0.100 | 480 | 400 | 2.39039 | 0.0115535 | 446.37 | 0.09806 |
| C14 Large-home luxury tower | 120 | 0.000 | 1.000 | 120 | 0 | 0.00000 | 0.00000 | 0.00 | 0.00000 |

## b) a 36-month today city, the auto-builder on

### its own cars

| month | pool | structures | S | I | L | V | L / (S - I) | demand | unserved | bills | ask | bill per leasing household | bill $ | share of take-home |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 12 | C08 | 4 | 128 | 0 | 1.06 | 126.94 | 0.0083 | 1.06 | 7.69 | 1.42512e-05 | 1.24621e-05 | 1.34614e-05 | 0.52 | 0.00008 |
| 12 | C07 | 6 | 72 | 24 | 0.63 | 47.37 | 0.0130 | 0.63 | 5.84 | 7.27919e-06 | 1.13334e-05 | 1.16461e-05 | 0.45 | 0.00009 |
| 24 | C08 | 4 | 128 | 0 | 13.64 | 114.36 | 0.1066 | 13.64 | 1.03 | 0.000340829 | 2.73105e-05 | 2.49857e-05 | 0.97 | 0.00021 |
| 24 | C07 | 6 | 72 | 24 | 7.37 | 40.63 | 0.1535 | 7.37 | 0.85 | 0.000228412 | 3.43071e-05 | 3.09977e-05 | 1.20 | 0.00031 |
| 36 | C08 | 4 | 128 | 0 | 33.42 | 94.58 | 0.2611 | 33.42 | 18.67 | 0.00278470 | 8.95108e-05 | 8.33207e-05 | 3.22 | 0.00087 |
| 36 | C07 | 6 | 72 | 24 | 12.83 | 35.17 | 0.2673 | 12.83 | 14.26 | 0.00127358 | 0.000105313 | 9.92777e-05 | 3.84 | 0.00103 |

- month 12: 603 households, 16.6 cars (0.0276 a household); unserved by reason: full pool 0.00, priced out 13.53, no supply 0.09; cars with no lease 0.01, cars of cells that never lease 0.00; the pool ask a new car would pay 9.32640e-06
- month 24: 1116 households, 44.8 cars (0.0401 a household); unserved by reason: full pool 0.00, priced out 1.87, no supply 0.31; cars with no lease 0.00, cars of cells that never lease 0.00; the pool ask a new car would pay 1.29473e-05
- month 36: 1730 households, 176.0 cars (0.1017 a household); unserved by reason: full pool 0.00, priced out 32.93, no supply 1.49; cars with no lease 0.01, cars of cells that never lease 0.00; the pool ask a new car would pay 3.04344e-05

### c) the fee sensitivity on the last month

828 needs struck in the month, 408 of them wanting bays from a pool that lets; 391 are funded at the ask, and the first of those to drop out of the lease is at an ask multiple of 23.630.

- C08: 33.42 bays of demand for 128 lettable (the pool has room)
- C07: 12.83 bays of demand for 48 lettable (the pool has room)

| ask multiple | bays let | bills at the ask | receipts x multiple | arc elasticity of bays let to the ask (from the row above) |
|---|---|---|---|---|
| 0.5 | 46.250 | 0.00434258 | 0.00217129 | 0.0000 |
| 1.0 | 46.250 | 0.00434258 | 0.00434258 | 0.0000 |
| 1.5 | 46.250 | 0.00434258 | 0.00651387 | 0.0000 |
| 2.0 | 46.250 | 0.00434258 | 0.00868516 | 0.0000 |

The arc elasticity over the whole range, x0.5 to x2.0: 0.0000 (391 funded needs at the ask).

### d) full occupancy as a sensitivity

| pool | optional capital | measured bills | at 100% occupancy | measured yield | yield at 100% |
|---|---|---|---|---|---|
| C08 | 19.5399 | 0.00278470 | 0.0114574 | 0.00171 | 0.00704 |
| C07 | 7.32847 | 0.00127358 | 0.00505501 | 0.00209 | 0.00828 |
| all | 26.8684 | 0.00405828 | 0.0165124 | 0.00181 | 0.00737 |

The landlord's gross yield the anchors are struck on: 0.05800 a year.

## b') the same city, its households held at 0.6 cars each

### cars held at 0.6

| month | pool | structures | S | I | L | V | L / (S - I) | demand | unserved | bills | ask | bill per leasing household | bill $ | share of take-home |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 12 | C08 | 4 | 128 | 0 | 128.00 | 0.00 | 1.0000 | 134.94 | 43.24 | 0.0705964 | 0.000563806 | 0.000551534 | 21.31 | 0.00355 |
| 12 | C07 | 6 | 72 | 24 | 48.00 | 0.00 | 1.0000 | 73.52 | 62.67 | 0.0360832 | 0.000772576 | 0.000751732 | 29.04 | 0.00569 |
| 24 | C08 | 4 | 128 | 0 | 128.00 | 0.00 | 1.0000 | 184.91 | 121.87 | 0.0908241 | 0.000731765 | 0.000709563 | 27.41 | 0.00814 |
| 24 | C07 | 6 | 72 | 24 | 48.00 | 0.00 | 1.0000 | 76.16 | 74.24 | 0.0445044 | 0.000942447 | 0.000927176 | 35.82 | 0.01054 |
| 36 | C08 | 4 | 128 | 0 | 128.00 | 0.00 | 1.0000 | 227.25 | 99.25 | 0.138610 | 0.00110519 | 0.00108289 | 41.84 | 0.01388 |
| 36 | C07 | 6 | 72 | 24 | 48.00 | 0.00 | 1.0000 | 115.40 | 67.40 | 0.0669483 | 0.00142941 | 0.00139476 | 53.89 | 0.01782 |

- month 12: 686 households, 391.7 cars (0.5707 a household); unserved by reason: full pool 32.46, priced out 73.45, no supply 16.71; cars with no lease 0.26, cars of cells that never lease 4.99; the pool ask a new car would pay 0.000395329
- month 24: 1126 households, 685.7 cars (0.6087 a household); unserved by reason: full pool 85.07, priced out 111.04, no supply 77.01; cars with no lease 1.78, cars of cells that never lease 6.74; the pool ask a new car would pay 0.000439080
- month 36: 1053 households, 675.3 cars (0.6414 a household); unserved by reason: full pool 166.66, priced out 0.00, no supply 79.62; cars with no lease 10.33, cars of cells that never lease 9.24; the pool ask a new car would pay 0.000656215

### c) the fee sensitivity on the last month

502 needs struck in the month, 208 of them wanting bays from a pool that lets; 208 are funded at the ask, and the first of those to drop out of the lease is at an ask multiple of 3.187.

- C08: 227.25 bays of demand for 128 lettable (the pool binds: the bays let cannot follow the ask)
- C07: 115.40 bays of demand for 48 lettable (the pool binds: the bays let cannot follow the ask)

| ask multiple | bays let | bills at the ask | receipts x multiple | arc elasticity of bays let to the ask (from the row above) |
|---|---|---|---|---|
| 0.5 | 176.000 | 0.210077 | 0.105038 | 0.0000 |
| 1.0 | 176.000 | 0.210077 | 0.210077 | 0.0000 |
| 1.5 | 176.000 | 0.210077 | 0.315115 | 0.0000 |
| 2.0 | 176.000 | 0.210077 | 0.420153 | 0.0000 |

The arc elasticity over the whole range, x0.5 to x2.0: 0.0000 (208 funded needs at the ask).

### d) full occupancy as a sensitivity

| pool | optional capital | measured bills | at 100% occupancy | measured yield | yield at 100% |
|---|---|---|---|---|---|
| C08 | 19.7305 | 0.138610 | 0.141465 | 0.08430 | 0.08604 |
| C07 | 7.39716 | 0.0669483 | 0.0686118 | 0.10861 | 0.11131 |
| all | 27.1276 | 0.205558 | 0.210077 | 0.09093 | 0.09293 |

The landlord's gross yield the anchors are struck on: 0.05800 a year.

