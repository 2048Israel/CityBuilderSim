tools/world: the pipeline that bakes world-2.bin (WD1), the nations' world; world-1 is LC3's retained release. FORMAT.txt is the container's contract.
Offline, pure Python 3.14 standard library, nothing installed. Run every script as `python -I <script> [args]` (-I keeps
the downloads' folder off sys.path); each puts its own folder on sys.path to import common.py and xlsx.py.
Paths: --sources (default C:/Users/Jerus/Documents/world-sources, the downloads, read-only) and --work (default
<sources>/work: geo/ the geography's files, econ/ the economy's, out/ the baked file). Set PYTHONIOENCODING=utf-8.

SOURCES (under --sources): naturalearth/ (v5.1.2: countries, boundary lines, populated places, ports), cerdi/ (sea
distances, xlsx), wdi/ (countries list), and the economy's: baci/ wpp/ pwt/ maddison/ bis/ bls/ (LC3: the WDI's
NY.GDP.DEFL.ZS and NY.GDP.MKTP.CN, PWT's xr and the BLS's CPI-U of 2000-2025 replace the IMF's FP.CPI.TOTL and
PA.NUS.FCRF; ilostat/ holds the consumer prices LC3 read and left out, every figure the IMF's). ATTRIBUTION.txt has
the credits.

THE ORDER (a stage's inputs are the files named; the geography and the economy are independent until the bake)
  WD1 sources: faostat-wd1/QCL.zip and FO.zip, usgs-wd1/World_Data_Release_MCS_2025.zip,
  eia-wd1/INTL.zip and PET.zip. production.tsv names every source basket and unit conversion;
  production.py rejects unknown/suppressed cells and stale energy years. FAO country
  baskets sum reported selected components (M means data cannot exist, not a zero row);
  no numeric component or a genuine unknown retains fallback. World baskets require all
  components. Where a world total is known, its residual bounds missing-country fallback.
  Trade/source scope gaps keep a positive producer's estimated domestic floor. Nonproducer
  exports remain re-export candidates; retain the trade and audit these cases separately.
  Seller prices need complete export weights and the existing MAKER_FLOOR share of
  retained world exports; a tiny exceptional shipment cannot price a whole industry.
  PET supplies eight current USA product net-output proxies, including marketable coke;
  negative or incomplete observations remain missing. LPG stays fallback: the current
  strict whole-product basket cannot be separated from olefins/partial gas-plant data.
  production-audit.tsv compares all file totals with independently read source world rows.
  WD1 uses the consumption deflator (NE.CON.PRVT.CN/KN) with estimated GDP gaps, except
  the US BLS anchor and existing currency exceptions. Old releases remain unchanged.
  1. geo.py [stage ...]     stages owners nations freight raster lines meta (default all, in that order; a stage needs
                            the one before: nations needs owners, freight nations). Whole run 18 s on 20 CPUs; the raster
                            alone 8 s (19 workers) or 36 s (--procs 1). Writes work/geo/: owners.tsv nations-geo.tsv
                            freight.bin owner.index owner.blobs lines.bin meta-geo.tsv. `raster --bands 141,142` is a
                            trial of two one-degree bands (lat0 + 90) that writes nothing.
  2. econ_paths.py (E1)     writes work/econ/: nations-money.tsv moneys.bin paths.bin meta-*.tsv
  3. econ_trade.py (E2)     reads owners.tsv and freight.bin; writes work/econ/: goods.tsv trade.bin baci-samples.tsv
                            (prices.bin, the prices layer, from whichever stage makes it)
                            On a fresh work folder, rerun econ_paths.py after E2: its price layer needs goods.tsv.
  4. bake.py                work/out/world-2.bin from the layers in FORMAT.txt's order, and tools/world/world-2.sha256.
                            --partial leaves out a missing economic layer (a trial; no sha file); --econ DIR, --out PATH,
                            --made DATE (default today; the SHA changes with it).
                            WD1: --out <work>/out-wd1/world-2.bin, then record its SHA in
                            tools/world/world-2.sha256. Never overwrite world-1's SHA or release.
  5. fixture.py             src/main/resources/world/world-1-fixture.bin and world-1-fixture.expect, cut from the baked
                            file (--full PATH, --out-dir DIR, --econ DIR for baci-samples.tsv); a few seconds.
  6. measures_fetch.py (LB1) downloads what measures.tsv names into <sources>: the WDI series (wdi/) and the OECD, BIS,
                            UNODC, UN WUP, EIA and BLS files (oecd/ bis/ unodc/ wup/ eia/ bls/); --force downloads again
                            a file that exists (never WN0's six WDI files). MEASURES-SOURCES.txt there, by hand, says
                            where each file is from, under what licence, and how measures.tsv's pointers read it.
  7. measures.py (LB1)      reads measures.tsv, regions.tsv, those downloads and world-2.bin (--world PATH, via
                            worldread.py); writes src/main/resources/world/world-2025.json (--out PATH, --made DATE,
                            default today; the same inputs make the same bytes) and
                            <sources>/work/measures/coverage.tsv. FORMAT-2025.txt is the file's contract; a few seconds.
  worldread.py [path]       the reference reader (parse and encode of every layer); the script prints a file's summary.

CHOICES the contract leaves open (all in the docstrings too)
  owners   a Natural Earth feature is a territory when its TYPE is Dependency, Lease, Country, Sovereignty or Disputed and
           its sovereign is one of the 196 (Gibraltar, the Falklands and BIOT are the UK's); Indeterminate features
           (Palestine, Western Sahara, Antarctica, ...) and states beyond the 196 are areas, numbered by code from 197.
  nodes    the most populous place of a nation's own features (not its territories') within PORT_KM of a port, else the
           most populous; Nauru has no place in Natural Earth, so its node is its label point.
  areas    node_name '-', node and label both Natural Earth's label point; landlocked 1 for BRT CNM KAS KOS VAT.
  freight  a CERDI pair uses the row with iso1 < iso2; edges' a and b are the nations' numbers (1-based); the table's
           cost is recomputed as sea + LAND_PER_SEA x land from the closure's final km.
  owner    two owners in one cell: the lower number; a tile with one owner (any number of sea cells) is uniform.
  fixture  a mixed tile outside the window takes its plurality owner (0 when that is outside the twelve); make and use
           are summed in the pairs' order; the six window tiles are blobs even where the full file's are uniform.
  production a positive reported producer whose export basket exceeds the source basket keeps DOMESTIC_FLOOR as an
           estimated own flow (scope gap). An observed zero producer may re-export without an invented own flow.
           The audit distinguishes these cases and counts zero domestic flows by positive, zero and missing source.
           The world residual still bounds missing-country domestic estimates; every excess over the source's world
           figure is reported, including the extra domestic floor, rather than erasing a producer's domestic use.
