# WD1 — the world file's makers

Started 2026-12-10 on batch/WD1, main 0.9.310. The requirement is QUEUE.md's WD1 row and docs/queue/WD1.md, including LC3-L and WN3-D.

## Findings and decisions

The brief matches main: econ_trade.solve_good estimates every domestic flow from GDP shares. BACI quantities already reach the file, but WorldMarket uses a single world unit value for all sellers. LC3's cpi path still takes NY.GDP.DEFL.ZS.

★ Consumption prices: prefer positive common-year NE.CON.PRVT.CN / NE.CON.PRVT.KN observations; fill gaps with the former GDP/monetary growth, aligned to consumption anchors, mark 1. Keep the US BLS anchor and currency exceptions. LC2 had already licensed/downloaded both series on 2026-11-08. A helper implemented this slice; review retained its level alignment and finite/positive filtering.

Red before changes on main's source and existing files: Canada 2025 GDP price path 148.024428492 versus consumption ratio path 110.462212541 (2015=100), assertion failed. python -I tools/world/test_consumption.py: eight checks pass after the change (gaps, level invariance, missing observations, US/issuer and money exceptions). The sources have 3,931 common positive years for 168 game nations.

Licences were read before WD1's new downloads and recorded in docs/studies/licences.md. Separate raw directories: faostat-wd1, usgs-wd1 and eia-wd1 under C:/Users/Jerus/Documents/world-sources/. Every reader runs with python -I; no downloaded code is run.

## Checks

Initial ./batch-check.sh --fast on the original data: exit 0, compile/maps/Stale green (0 firm findings). Memory immediately before start 50.14%; launcher PID 31280. Two failed background launch attempts were corrected; only the captured process tree 26368 was ended. No save slots or real saves touched.

## For the manual

The world outside each city will use reported production where the sources cover the game's goods. Countries and goods without suitable production observations retain the marked estimate. Household prices follow consumption rather than export prices where available. Exact scope and release identity are recorded below when the bake is complete.
