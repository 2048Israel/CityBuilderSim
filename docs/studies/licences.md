# Data licences: what a sold game may ship

*2026-10-31, batch LC1. Jerus, answering LB1-U the same day: "note, this game will be for commercial use, so only use sources for the rankings that allow that". The game is sold, so the rule holds for every figure it ships. This note is the reference every later data brief reads first: before a source is used, its row here says whether it may ship; a source with no row is read and added here first.*

*Every page below was read on 2026-10-31, on the provider's own site, by four research agents and checked by Opus (three pages, the IMF's, the OECD's and the BLS's, refuse plain downloads and were read through a fetch tool or a browser); LC3's rows were read on 2026-11-02. The terms are given in our words, not quoted; the URL is the page read. A study may still cite any source as evidence; only its figures may not reach the game.*

## The rule

- **Yes** means the provider's own terms allow use in a product that is sold. **No** means they forbid it, or ask for permission first. **Unclear** means no licence is stated, or the provider's pages disagree: it is treated as no until the provider says otherwise.
- **A figure's licence is the licence of the copy taken.** Where that copy's publisher says some of its parts are a third party's and carry the third party's terms, the third party's own terms are read too. The World Bank says so in its dataset terms, and names each WDI series' source, so a WDI series made by the IMF is the IMF's figure. Penn World Table, Maddison and the like licence their whole database as their own work, so a figure in them is theirs.
- **A compiler's own estimates are the compiler's:** the World Bank's national accounts and its ICP parities, the Penn World Table, the Maddison Project, Our World in Data's processing.
- **Facts are nobody's:** a date, who ruled a land, a gold par fixed in law. A page's wording is its author's: the game may state what Wikipedia says happened, never copy how it says it.
- **Credit as asked.** Each licence's attribution goes in the attribution file of the data it is in (`tools/world/ATTRIBUTION.txt`, `tools/earth/ATTRIBUTION-2.txt`), which ships beside the exe (`Build EXE.bat`).

## 1. What the game ships today

### The wage ladder and the minimum wage: `PayTier` and `LabourMarket` (in the code; WG1, 2026-11-10)

The ladder's rungs are Job Bank's Nova Scotia occupation medians at 173 hours a month (PayTier's header), shipped since 2026-09-09; WG1 starts a new city's minimum wage at 0.85 of the unskilled rung (`LabourMarket.DEFAULT_FLOOR_SHARE`), the province's legal minimum over the labourer's median (`docs/studies/spec-wages.md`, S2 and S3). Their credits are in `tools/world/ATTRIBUTION.txt`, which the Credits page shows.

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| Employment and Social Development Canada, Job Bank, "Wages" (Nova Scotia occupation medians; dataset adad580f-76b0-4502-bd05-20c125de9116) | Open Government Licence - Canada | https://open.canada.ca/en/open-government-licence-canada | yes: any lawful purpose, commercial too | "Contains information licensed under the Open Government Licence - Canada." |
| Nova Scotia's minimum wage, $17.00 an hour from 1 October 2026 (the province's Labour Standards page) | a rate fixed in regulation: a fact | https://novascotia.ca/lae/employmentrights/minimumwage.asp | yes | none |

### The out-of-work verdict's cities: `PeopleScreen` and `UserInterface` (in the code; WG2, 2026-11-10)

The header's OUT OF WORK tip names six big cities' yearly unemployment rates beside the verdict (Tokyo 2.4% for 2025; New York 5.0%, London 5.5%, Halifax 5.5%, Toronto 8.0% and Madrid 9.0% for 2024) and the crisis of 2013 (the Comunidad de Madrid 19.8%, Spain 26.1%), typed in the code and in no data file (`docs/studies/spec-wages.md`, S4 and section 8); their credits are in `tools/world/ATTRIBUTION.txt`, which the Credits page shows.

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| Tokyo Metropolitan Government, Labour Force Survey (2025 annual, release of 2026-03-26) | Public Data License 1.0, compatible with CC BY 4.0 | the study recorded no page address | yes | the source credited: the Tokyo Metropolitan Government |
| US Bureau of Labor Statistics, Local Area Unemployment Statistics (New York City, 2024) | public domain (a US government work) | https://www.bls.gov/opub/copyright-information.htm | yes | none required; the source is credited anyway |
| UK Office for National Statistics, series YCNI (London, 2024) | Open Government Licence v3.0 | the study recorded no page address | yes | "Contains public sector information licensed under the Open Government Licence v3.0." |
| Statistics Canada, table 14-10-0461-01 (Halifax and Toronto, 2024) | Statistics Canada Open Licence | https://www.statcan.gc.ca/en/terms-conditions/open-licence | yes | "Adapted from Statistics Canada, Table 14-10-0461-01, 2024", and that this does not constitute an endorsement by Statistics Canada (the licence's own words for a product made with its figures; CRL1, 2026-11-30: it said "Source:") |
| Eurostat, `lfst_r_lfu3rt` (the Comunidad de Madrid, 2024 and 2013) and `une_rt_a` (Spain, 2013) | CC BY 4.0, the Commission's reuse policy | https://ec.europa.eu/eurostat/en/help/copyright-notice | yes | Eurostat as the source |

### The Rankings: `src/main/resources/world/world-2025.json` (in the jar)

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| World Bank, WDI: the Bank's own series (national accounts, ICP parities, population) | CC BY 4.0; each series' metadata says so | https://datacatalog.worldbank.org/public-licenses , https://www.worldbank.org/ext/en/legal/terms-conditions/datasets | yes | The World Bank: dataset name: data source; say what was changed |
| WDI series made by the IMF (IFS, GFS, BOP, FSI: 14 of LB1's 49, the exchange rate PA.NUS.FCRF among them) | the IMF's own terms for its data | https://www.imf.org/en/About/copyright-and-terms | **no**: commercial reuse needs the IMF's permission (copyright@imf.org) | - |
| The Bank's GDP at PPP (three series), which lists the IMF's WEO among its inputs | the Bank's own estimate (ICP parities carried forward) | as above | yes, as the Bank's; the WEO itself is never a source (spec-nations 3.3) | as above |
| WDI series made by UNODC (homicides); UNODC's own portal (prisoners, police) | UN site terms | https://www.unodc.org/unodc/legal.html | **no**: personal, non-commercial use only | - |
| WDI series made by the World Federation of Exchanges (market capitalisation) | all rights reserved | https://www.world-exchanges.org/our-work/statistics | **no** | - |
| WDI series made by the WHO (health spending, GHED) | WHO terms for its data compilations | https://www.who.int/about/policies/publishing/data-policy/terms-and-conditions | **no**: public health purposes only, no sale | - |
| WDI series made by the UN IGME (deaths under five) | none stated; the site's owner, UNICEF, reserves every right | https://www.unicef.org/legal | **unclear: no** | - |
| WDI series made by UNESCO's UIS (tertiary enrolment) | its pages disagree: CC BY-SA 4.0 on the UIS site, CC BY-NC-SA 4.0 in the World Bank's own catalogue | https://databrowser.uis.unesco.org/terms-and-conditions | **unclear: no** | - |
| WDI series made by the ILO (unemployment, participation) | CC BY 4.0 for ILO datasets published since 3 May 2023 | https://www.ilo.org/rights-and-permissions | yes | the ILO as the source |
| WDI series made by the FAO (land area, so density; water; hunger) | CC BY 4.0 with the FAO's own terms added | https://www.fao.org/contact-us/terms/db-terms-of-use/en/ | yes, on one condition: an FAO figure is never used to promote the game (the store page, a trailer) | FAO. year. dataset. accessed date. URL. Licence: CC-BY-4.0 |
| WDI series made by the IEA (renewable share) | CC BY 4.0 by the data browser's own notice, which the IEA's terms say governs | https://www.iea.org/terms | yes | IEA, licence CC BY 4.0, and that the game's figure is derived from IEA material, the game alone answers for it, and the IEA does not endorse it |
| IEA, The Implications of Oil and Gas Field Decline Rates (2025; an offshore well's decline, `Oil`; CRL1, 2026-11-30) | CC BY 4.0, as the report's page says | https://www.iea.org/reports/the-implications-of-oil-and-gas-field-decline-rates | yes | the report's citation with its licence, that the work is derived from IEA material by its author, who alone answers for it, and that neither the IEA nor its Member countries endorse it (https://www.iea.org/terms/creative-commons-cc-licenses) |
| WDI series from the UN's WPP (births, deaths, life, age, migration) | CC BY 3.0 IGO | https://population.un.org/wpp/downloads | yes | UN DESA, Population Division (2024), World Population Prospects 2024 |
| UN, World Population Prospects 2024, Demographic Indicators, Medium variant (deaths under five, Q5, since LC2; the UN IGME's figure stays out) | CC BY 3.0 IGO; the Division's own estimates and projections | https://population.un.org/wpp/downloads | yes | as above |
| WDI's NE.CON.PRVT.CN and NE.CON.PRVT.KN (inflation since LC2: the household consumption deflator's change) | CC BY 4.0, the Bank's own: each series' License_Type CC BY-4.0, its source national statistics offices and central banks, the OECD's National Accounts and the Bank's staff estimates (read 2026-11-08) | https://api.worldbank.org/v2/sources/2/series/NE.CON.PRVT.CN/metadata , .../NE.CON.PRVT.KN/metadata | yes | as the Bank's other series |
| Eurostat, upstream of 9 WDI series | the Commission's reuse policy | https://ec.europa.eu/eurostat/en/help/copyright-notice | yes for the EU's, EFTA's and candidates' data, which is what the WDI takes from it | the source, and that it was changed |
| National statistical offices, upstream of the Bank's own series | about 200 bodies, not read | - | taken as the World Bank's compilation (the residual risk of this audit) | - |
| OECD data (wages, yields, pensions, households, homes, homelessness, functional urban areas; since LC2 the Economic Outlook 119 and health expenditure, members only) | the OECD's own terms for data; neither LC2 dataflow's source note names a third party (the Outlook is the OECD's own figures; health spending is the OECD's Health Statistics, the members' System of Health Accounts as reported to it, not the WHO's database) | https://www.oecd.org/en/about/terms-conditions.html | yes: any purpose, commercial too; check a dataset's own source note | OECD (year), dataset, URL, accessed date |
| BIS, central bank policy rates (WS_CBPOL) and, since LC2, total credit (WS_TC) | the BIS's terms for its statistics, read again 2026-11-08: use unrestricted if the BIS is cited, a translation is marked unofficial, the use does not mislead, and a sold product adds no charge for the data; the national figures are compiled with central banks, and no part is named a third party's | https://data.bis.org/help/legal | yes, if the BIS is cited and the data adds no charge for the player | the BIS as the source |
| UN, World Urbanization Prospects 2025 (cities) | CC BY 3.0 IGO, "even commercially" (its FAQ, Data Use; the page draws by script, so read it in a browser) | https://population.un.org/wup/faqs | yes | UN DESA, Population Division (2025), World Urbanization Prospects 2025, Online Data, URL; a link to the licence; say what was changed |
| US EIA, International Energy Statistics (electricity, oil) | public domain | https://www.eia.gov/about/copyrights_reuse.php | yes | Source: U.S. Energy Information Administration, with the publication date |
| US BLS, CPI-U (the 2015-dollar pivot) | public domain | https://www.bls.gov/opub/copyright-information.htm | yes | the BLS as the source (asked, not required) |

### The world file: `world-1.bin` (beside the exe from LC3's build on) and its fixture `world-1-fixture.bin` (in the jar)

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| Natural Earth 5.1.2 | public domain | https://www.naturalearthdata.com/about/terms-of-use/ | yes | none needed; "Made with Natural Earth" suggested |
| CERDI-seadistance 1.1 | CC BY 4.0 | https://zenodo.org/records/240493 | yes | Bertoli, Goujon and Santoni (2016), CERDI Working Paper 2016/7 |
| CEPII BACI HS22 V202601 | Etalab Open Licence 2.0 | https://www.cepii.fr/DATA_DOWNLOAD/baci/doc/baci_webpage.html | yes (BACI is built from UN Comtrade, whose terms are narrower; CEPII licenses its reconciled flows as its own, and world-1 keeps only aggregates) | the producer and the date of last update; Gaulier and Zignago (2010) |
| WDI's NY.GDP.MKTP.KD, .CD, .PP.KD | CC BY 4.0, the Bank's own | as above | yes | as above |
| WDI's FP.CPI.TOTL and PA.NUS.FCRF (WN0's prices; the annual rate where the BIS has no month) | the IMF's (IFS) | as above | **no**: out of the file since LC3 | - |
| WDI's NY.GDP.DEFL.ZS (the paths' price level since LC3, the US's excepted) and NY.GDP.MKTP.CN (over .CD, a money's annual rate where neither the BIS nor PWT has one) | CC BY 4.0, the Bank's own: each series' License_Type CC BY-4.0, its source national statistics offices and central banks, the OECD's National Accounts and the Bank's staff estimates | https://api.worldbank.org/v2/sources/2/series/NY.GDP.DEFL.ZS/metadata , .../NY.GDP.MKTP.CN/metadata | yes | as the Bank's other series |
| ILOSTAT, consumer price indices (CPI_XCPI_COI_RT_A), LC3's first choice for the prices | the ILO's datasets published since 2023-05-03 are CC BY 4.0 (https://www.ilo.org/rights-and-permissions); ILOSTAT's own terms page sits behind a bot check and was not read | https://ilostat.ilo.org/about/terms-of-use/ ; the data and its notes through https://rplumber.ilo.org/ | **no**: every headline figure since 2000 (4,090, 198 areas) carries the note "Repository: International Monetary Fund", so by the rule above it is the IMF's | evidence only |
| US BLS, CPI-U (since LC3 the paths' US price level and the prices layer's US CPI, 2000-2025) | public domain | https://www.bls.gov/opub/copyright-information.htm | yes | the BLS as the source (asked, not required) |
| UN, World Population Prospects 2024 | CC BY 3.0 IGO | https://population.un.org/wpp/downloads | yes | as above |
| BIS, US dollar exchange rates (WS_XRU) | the BIS's terms | https://data.bis.org/help/legal | yes | the BIS as the source |
| Penn World Table 11.0 (and 10.01); since LC3 its xr too, a money's annual rate where the BIS has no month, to 2023 | CC BY 4.0, the whole table (11.0 published 2025-10-07; the page names no part as a third party's, read again 2026-11-02) | https://www.rug.nl/ggdc/productivity/pwt/ | yes | Feenstra, Inklaar and Timmer (2015), AER 105(10) |
| Maddison Project Database 2023 | CC BY 4.0 | https://www.rug.nl/ggdc/historicaldevelopment/maddison/releases/maddison-project-database-2023 | yes | Bolt and van Zanden (2024), doi 10.1111/joes.12618; for fewer than 12 nations, also the original sources its Sources sheet names |
| World Bank, the Pink Sheet (commodity prices) | CC BY 4.0 (catalogue entry 0038238); the Bank's own averages of quotes it buys | https://datacatalog.worldbank.org/public-licenses | yes | The World Bank: Commodity Price Data (The Pink Sheet) |

### The Earth file: `earth-2.bin` (beside the exe, with its credits) and `earth-2-fixture.bin` (in the jar)

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| GEBCO 2026 Grid and TID grid | public domain (gebco.net); the copy read from CEDA says Open Government Licence v3.0 | https://www.gebco.net/data-products/gridded-bathymetry/terms-of-use | yes; not for navigation; no endorsement implied | the grid's DOI citation; the OGL statement for the CEDA copy |
| NASADEM_HGT v001 | no restriction (NASA EOSDIS: CC0 1.0) | https://lpdaac.usgs.gov/products/nasadem_hgtv001/ | yes | NASA JPL (2020), DOI |
| SRTMGL1 v003 | no restriction (CC0 1.0) | https://lpdaac.usgs.gov/products/srtmgl1v003/ | yes | NASA JPL (2013), DOI |
| ESA WorldCover 10 m 2021 v200 | CC BY 4.0 | https://esa-worldcover.org/en/data-access | yes | © ESA WorldCover project 2021 / Contains modified Copernicus Sentinel data (2021) processed by ESA WorldCover consortium |
| HydroLAKES v1.0 | CC BY 4.0; the authors ask that the original not be redistributed whole | https://www.hydrosheds.org/products/hydrolakes | yes (the file holds derived shares and points) | Messager et al. (2016), Nature Communications 13603 |
| GRWL V01.01 | CC BY 4.0 | https://zenodo.org/records/1297434 | yes | Allen and Pavelsky (2018), Science 361 |
| USGS, Geologic Provinces of the World (WEP_PRVG) | public domain; use constraints none | https://www.sciencebase.gov/catalog/item/60ad2fd7d34e4043c850edb3 | yes | the USGS data release citation |

### The land table: `src/main/resources/world/land-2024.json` (in the jar; WN5, 2026-11-01)

Each nation's land a hectare in US$ of 2024, read on 2026-11-01: 25 published (`tools/world/land.tsv`), the other 171 fitted by `tools.LandTable` on the world file's output a head and the Rankings' people per km2 (WDI's, from the FAO's land area: the FAO's condition above holds).

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| Eurostat, agricultural land prices (`apri_lprc`), arable land 2024 | the Commission's reuse policy (CC BY 4.0) | https://ec.europa.eu/eurostat/en/help/copyright-notice | yes | Eurostat as the source, and that the figures were changed (converted to US$ and fitted) |
| USDA NASS, Land Values 2026 Summary (cropland, 2024) | public domain (a US government work) | https://www.nass.usda.gov/ | yes | none required |
| Statistics Canada, table 32-10-0047-01 (farm land and buildings, 2024) | Statistics Canada Open Licence | https://www.statcan.gc.ca/en/terms-conditions/open-licence | yes | "Adapted from Statistics Canada, table 32-10-0047-01"; no endorsement by Statistics Canada |
| Federal Reserve, G.5A (the euro's and the Canadian dollar's 2024 averages) | public domain (a US government work) | https://www.federalreserve.gov/disclaimer.htm | yes | none required |

### Gold's price: `src/main/resources/gold-usd-annual.csv` (in the jar; GD1, 2026-11-10)

Gold's price a year 1971-2025, the sources' figures as printed (55 lines); `GoldPrice` reads it, with the statutes' prices before it and its own rule after. Read on 2026-11-10.

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| USGS, Data Series 140, Gold statistics (`ds140-gold-2022.xlsx`): unit value a metric ton, 1971-2022 | public domain (the page's Sources/Usage) | https://www.usgs.gov/media/files/gold-historical-statistics-data-series-140 | yes | none required; credited in `tools/world/ATTRIBUTION.txt` |
| USGS, Mineral Commodity Summaries 2026 data release (`MCS2026_Commodities_Data.csv`): gold's price a troy ounce, 2023-2025 | CC0 1.0 (the release's rights statement) | https://doi.org/10.5066/P1WKQ63T | yes | none required; credited as above |
| the Gold Standard Act 1900, the Gold Reserve Act and Proclamation 2072 of 1934 | US federal law, public domain | (the statutes) | yes | none |
| the World Bank's monthly gold price (the Pink Sheet) | CC BY 4.0 on its face, but the series is the LBMA's fix to May 2025 and a vendor's spot after | the world file's table above (catalogue entry 0038238) | **not shipped** | only `GoldPrice.SIGMA`, the 4.749% a month measured from it, ships, as a dial |

### Gold mining calibration (GD4, 2026-11-13)

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| USGS Mineral Commodity Summaries 2026, gold production and reserves | public domain, associated data CC0 1.0 | https://pubs.usgs.gov/periodicals/mcs2026/mcs2026.pdf and https://www.usgs.gov/data/mineral-commodity-summaries-2026-data-release | yes | none required, credited in tools/world/ATTRIBUTION.txt |
| USGS Mineral Commodity Summaries 2025, copper production and reserves | public domain, a US government work | https://pubs.usgs.gov/periodicals/mcs2025/mcs2025.pdf | yes | none required, credited as above |
| Cox and Singer, USGS Bulletin 1693, Mineral Deposit Models (1986), USGS-authored gold setting descriptions | public domain, a US government work | https://pubs.usgs.gov/bul/1693/report.pdf | yes | none required, credited as above |
| BEA NIPA Handbook, chapter 8, treatment of gold in the SNA and US accounts | public domain, a US government work | https://www.bea.gov/system/files/2019-12/Chapter-8.pdf | yes | BEA credited in GD4 notes, methods only, no figures copied |

### Wind, solar and hydro by month and place: `PowerDispatch` (in the code; PW3, 2026-11-23)

Each fleet's month as an index on the twelve's mean, and a solar farm's yield by 10-degree latitude band (fixed rack and single-axis tracker) over the US fleet's places; `docs/studies/electricity/pvgis.py` and `out/pvgis.txt`. Read on 2026-11-23.

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| US EIA, Electric Power Monthly, table 6.07.B (2025: wind, solar PV and conventional hydro by month) | public domain | https://www.eia.gov/about/copyrights_reuse.php | yes | Source: U.S. Energy Information Administration, with the publication date |
| PVGIS 5.3 (European Commission, JRC), PVcalc on ERA5: a 1 kWp system's months, fixed and tracked, at the bands' places | CC BY 4.0, by the Commission's legal notice the PVGIS pages link ("reuse is allowed, provided appropriate credit is given and changes are indicated") | https://commission.europa.eu/legal-notice_en | yes | "PVGIS (c) European Communities, 2001-2025", and the change (the bands averaged and normalised): in `tools/world/ATTRIBUTION.txt` |

### Today's causes of death: `CausesOfDeath` (in the code; MED2, 2026-12-02)

Heart disease, stroke, cancer, diabetes, kidney failure and today's pneumonia, TB and children's diarrhoea as named shares of each band's deaths at Canada's 2024 rates, each with a history factor; the elders' share of heart disease's and stroke's fall fitted to three life tables. The figures and their keys are `docs/studies/health.md` §3 and its sheets (HD, CA, DK, PO); the fit is `docs/queue/MED2-notes.md`. Read on 2026-12-02.

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| Statistics Canada, tables 13-10-0394-01, 13-10-0392-01, 13-10-0933-01 and 13-10-0800-01 (2000-2024 rates by cause and age) | Statistics Canada Open Licence | https://www.statcan.gc.ca/en/terms-conditions/open-licence | yes | "Adapted from Statistics Canada", the product and date, the no-endorsement notice: in tools/world/ATTRIBUTION.txt |
| Statistics Canada, "Changes in causes of death, 1950 to 2012" (11-630-X) | Statistics Canada Open Licence | as above | yes | as above |
| D. Nagnur, Longevity and Historical Life Tables 1921-1981 (Abridged), Statistics Canada 89-506, 1986, Appendix D (the fit's target, not shipped as a series but as the harness's figures) | Statistics Canada Open Licence: a Statistics Canada publication on publications.gc.ca, the reference-year rule CRL2 applied to the same site's Statistics Canada PDFs (section 7) | https://publications.gc.ca/collections/collection_2016/statcan/CS89-506-1986.pdf | yes | as above |
| NCHS, Mortality Trends 1900-2018 (data.cdc.gov 6rkc-nb2q) and HIST290 (1900-39) | US public domain, a US government work | https://www.usa.gov/government-works | yes | none required, credited in tools/world/ATTRIBUTION.txt |

### Kidney failure's pool: `KidneyPool` (in the code; MED5, 2026-12-07)

Each band's incidence of kidney failure and its deaths on dialysis at the US's 2023 rates by age, the adults' incidence back to 1980 by the US's series, and dialysis's reach from 1960 fitted to the US's 1980 and 1990 incidence. Before dialysis, the share of today's dialysed dying that the certificate codes to the causes held at today's level, at Canada's incidence over the US's (`CausesOfDeath.restUndialysed()`). The figures and their keys are `docs/studies/health/diabetes-kidney.md` (DK-40 to DK-47); the calls are `docs/queue/MED5-notes.md`. Read on 2026-12-07.

| source | licence | read at | commercial | attribution it asks |
|---|---|---|---|---|
| USRDS Annual Data Reports 2025, 2018 and 2013 (reference tables M.1, A.2, B.2, D.6, H.4; Table 1.1; 2025 chapter 11, Figure 11.2) | US public domain, a US government work (DK-36) | https://www.niddk.nih.gov/about-niddk/strategic-plans-reports/usrds/about-usrds | yes | USRDS's data statement, in tools/world/ATTRIBUTION.txt |
| NCHS, Multiple Cause of Death 1999-2020 on CDC WONDER, deaths of 2015-19 with kidney failure on the certificate by underlying cause (DK-46) | US public domain, a US government work; WONDER's data-use terms: statistical use, no person identified, no counts of 1-9 shown | https://wonder.cdc.gov/datause.html | yes | WONDER's citation, in tools/world/ATTRIBUTION.txt |
| Perneger, Klag and Whelton, Am J Public Health 1993 (the harness's check of reality, not shipped) | facts only | https://pmc.ncbi.nlm.nih.gov/articles/PMC1694925/ | facts only | none: no figure of it ships |
| NCHS HIST290 worktables, nephritis and nephrosis 1950-1978 (the harness's check of reality, not shipped) | US public domain, a US government work | https://www.usa.gov/government-works | yes | none required |
| Office of Health Economics (UK), End Stage Renal Failure, 1980 (the harness's check of reality, not shipped) | facts only | https://www.ohe.org/wp-content/uploads/2014/07/108-End_Stage_Renal_1980.pdf | facts only | none: no figure of it ships |

### Not data, but shipped

| what | licence | commercial | what it asks |
|---|---|---|---|
| IBM Plex Sans and Mono (`src/main/resources/fonts/`) | SIL Open Font License 1.1 | yes; may be bundled and sold, not sold alone | the copyright notice and the licence travel with the fonts: `OFL.txt` is beside them in the jar |

## 2. EP0's series, for EP1

EP1 will bake history from 1900 (`docs/studies/spec-1900-start.md`). The verdicts, by what each series gives; what EP1 uses instead is the study's LC1 note under ★11.

| source | licence | read at | commercial | note for EP1 |
|---|---|---|---|---|
| Our World in Data, population | CC BY for its own processing; inputs keep their licences | https://ourworldindata.org/faqs | yes | credit OWID and HYDE, Gapminder, UN WPP |
| HYDE 3.3 | CC BY 4.0 | https://api.datacite.org/dois/10.24416/uu01-aezzit | yes | before 1800 only |
| Gapminder population | CC BY 4.0; may be sold | https://www.gapminder.org/free-material/ | yes | the credit must say "free", CC-BY and gapminder.org |
| Maddison Project 2023; Penn World Table 11.0 | CC BY 4.0 | as above | yes | PWT 11.0, not 10.01 (FRED now serves 11.0) |
| BIS long consumer prices (WS_LONG_CPI); BIS policy rates | the BIS's terms | https://data.bis.org/help/legal | yes | the BIS cited; no extra charge |
| Clio Infra, inflation | CC0 1.0 (its Dataverse record) | https://dataverse.nl/dataset.xhtml?persistentId=doi:10.34894/MMUGQL | yes | cite de Zwart, Reinhart and Rogoff as a courtesy |
| Jordà-Schularick-Taylor Macrohistory Database | CC BY-NC-SA 4.0 | https://www.macrohistory.net/database/ | **no** | evidence only |
| IMF data (CPI, exchange rates, IFS discount rates, also through FRED) | the IMF's terms | https://www.imf.org/en/About/copyright-and-terms | **no** | evidence only |
| WDI's FP.CPI.TOTL, PA.NUS.FCRF from 1960 | the IMF's | as above | **no** | the Bank's own series (population, GDP) are yes |
| Statistics Canada, table 18-10-0005-01 | Statistics Canada Open Licence; may be sold | https://www.statcan.gc.ca/en/terms-conditions/open-licence | yes | its own source line |
| Historical Statistics of Canada (11-516-X) | Statistics Canada Open Licence for the specific government tables audited in section 7; not a blanket licence for every contributor's work | https://www.statcan.gc.ca/en/terms-conditions/open-licence-faq | yes for those tables (CRL2, read 2026-12-02); other material still needs its own source check | Adapted from Statistics Canada, product, table and reference date; no endorsement. The old LC1 gap-rule decision is historical, not the ruling for the audited tables. |
| BLS CPI-U, PPI; BEA deflator; EIA; USGS DS140; Federal Reserve Board (H.10, Banking and Monetary Statistics) | US public domain | https://www.bls.gov/opub/copyright-information.htm , https://www.bea.gov/help/faq/145 , https://www.federalreserve.gov/disclaimer.htm | yes | cite each as the source |
| BEA, GDP by Industry: components of value added by industry as a percentage of value added, 1997-2025 (read 2026-11-08, through DBnomics' copy) | US public domain | https://www.bea.gov/help/faq/145 , https://www.bea.gov/resources/guide-interactive-gdp-industry-accounts-tables | yes | LS1's evidence, not shipped: "Source: U.S. Bureau of Economic Analysis"; no BEA logo |
| BEA, GDP by Industry: composition of gross output by industry (gross output, value added, compensation, intermediate inputs), 1997-2025 (read 2026-11-08, through DBnomics' copy) | US public domain | https://www.bea.gov/help/faq/145 , https://www.bea.gov/resources/guide-interactive-gdp-industry-accounts-tables | yes | LS1's evidence, not shipped: "Source: U.S. Bureau of Economic Analysis"; no BEA logo |
| BEA, input-output use tables before redefinitions at producers' prices, summary 1997-2023 and detail 2017 (AllTablesIO.zip, read 2026-11-17) | US public domain | https://www.bea.gov/help/faq/145 , https://apps.bea.gov/industry/iTables%20Static%20Files/AllTablesIO.zip | yes | MA1's evidence (docs/studies/manufacturing-margin.md); MA2's consumables are taken from it: "Source: U.S. Bureau of Economic Analysis"; no BEA logo |
| U.S. Census Bureau, 2022 Economic Census, manufacturing: basic statistics and materials consumed by kind (EC2231BASIC, EC2231MATFUEL, read 2026-11-17) | US public domain (a US government work, 17 U.S.C. 105); the Census's terms forbid implying its endorsement | https://www2.census.gov/programs-surveys/economic-census/data/2022/sector31/ , https://www.census.gov/data/developers/about/terms-of-service.html | yes | MA1's evidence, not shipped: "Source: U.S. Census Bureau, 2022 Economic Census"; no endorsement implied |
| BEA, NIPA tables 2.4.5U (personal consumption expenditures by type of product), 2.1 (personal income and its disposition) and 1.1.5 (GDP), 2023-2025 (read 2026-11-17, through DBnomics' copy) | US public domain | https://www.bea.gov/help/faq/145 | yes | LQ1's evidence (docs/studies/luxury-budget.md), not shipped: "Source: U.S. Bureau of Economic Analysis"; no BEA logo |
| U.S. Census Bureau, Annual Retail Trade Survey 2022 (sales, gross margin and its percentage by kind of business) and County Business Patterns 2023 (read 2026-11-17) | US public domain (a US government work, 17 U.S.C. 105); the Census's terms forbid implying its endorsement | https://www.census.gov/data/tables/2022/econ/arts/2022restated/annual-report.html , https://www2.census.gov/programs-surveys/cbp/datasets/2023/ , https://www.census.gov/data/developers/about/terms-of-service.html | yes | LQ1's evidence; LQ2's margin ceiling cites the survey's gross margins: "Source: U.S. Census Bureau, Annual Retail Trade Survey"; no endorsement implied |
| BLS, Current Employment Statistics and the Consumer Expenditure Survey, 2025 (read 2026-11-17); Federal Reserve Board, Financial Accounts Z.1, household net worth (read 2026-11-17) | US public domain | https://www.bls.gov/opub/copyright-information.htm , https://www.federalreserve.gov/disclaimer.htm | yes | LQ1's evidence, not shipped; cite each as the source |
| Papers on spending out of wealth (Carroll, Otsuka and Slacalek 2011; Chodorow-Reich, Nenov and Simsek 2021; Mian, Rao and Sufi 2013; Case, Quigley and Shiller 2013) | their publishers' copyright; a figure quoted is a fact | listed in docs/studies/luxury-budget/real/wealth-mpc.md | evidence only | LQ1's range for the wealth term's rate; nothing copied |
| Federal Reserve Bank of Minneapolis, CPI 1800- | its site: research and information use only | https://www.minneapolisfed.org/site-information/disclaimer | **no** | the US 1900-1912 from a federal publication instead |
| MeasuringWorth | all rights reserved; non-profit education only | https://www.measuringworth.com/ | **no** | evidence only |
| NBER Macrohistory Database (also through FRED) | the NBER's site terms: personal, non-commercial | https://www.nber.org/terms-and-conditions | **no** | evidence only |
| FRED, as a conduit | its terms do not cover selling another owner's data | https://fred.stlouisfed.org/legal/ | **unclear: no** | take each series from its owner, under the owner's terms |
| FRASER (scans of historical publications) | its terms: no commercial use without consent | https://fraser.stlouisfed.org/terms-of-use | **no** | a federal publication is public domain; read it from a copy whose terms allow it |
| Bank of England, A millennium of macroeconomic data | none stated; the Bank grants non-commercial re-use of such material | https://www.bankofengland.co.uk/legal | **unclear: no** | Bank Rate from the Bank's statistical database, which is under the Open Government Licence (its exchange rates excepted) |
| Bank of Japan, Time-Series Data Search | commercial copying needs the Bank's permission first | https://www.stat-search.boj.or.jp/info/notice_en.html | **no** | the BIS from 1946; before it, the gap rule (or the Bank's permission) |
| Bank of Canada (Valet) | the Bank's terms: free use with credit | https://www.bankofcanada.ca/terms/ | yes | a sold product must say the data came from the Bank's website, free there |
| People's Bank of China, benchmark deposit and lending rates (its table as the Fujian Statistical Yearbook 2011 prints it, table 10-8, read 2026-12-13) | none stated; a state organ's decisions are facts, and the PRC Copyright Law (article 5) protects neither its decisions nor purely factual information | https://tjj.fujian.gov.cn/tongjinianjian/dz2011/cn/html/1008.htm | yes | EP1b-A: the yuan's seven changes 1990-1995 before the BIS's series, cited in policy-rates.tsv |
| Guangdong Provincial Government Gazette, 1982 no. 1 and 1985 no. 5: the State Council's notices approving the People's Bank's rate reports (Guofa [1981] 176, Guofa [1985] 39), read 2026-12-14 | none stated; a state organ's official documents, outside copyright (PRC Copyright Law, article 5) | http://www.gd.gov.cn/zwgk/gongbao/1982/1/content/post_3353873.html, http://www.gd.gov.cn/zwgk/gongbao/1985/5/content/post_3354482.html | yes | EP1b-A: the yuan's 7.20% from the first quarter of 1982 and 7.92% from 1 April 1985 (policy-rates.tsv) |
| Hubei Provincial Government Gazette, 1988 no. 10 pp. 34-35 and 1989 no. 6 p. 32: the People's Bank's notices of its rate changes, read 2026-12-14 | none stated; a state organ's official documents, outside copyright (PRC Copyright Law, article 5) | https://www.hubei.gov.cn/gbhis/1988/1988-10.pdf, https://www.hubei.gov.cn/gbhis/1989/1989-6.pdf | yes | EP1b-A: the yuan's 9% from 1 September 1988 and 11.34% from 1 February 1989 (policy-rates.tsv) |
| Fujian Provincial Gazetteer, Finance Annals (福建省志·金融志, the Fujian Local Chronicles Compilation Committee), part 4, chapter 4, section 1 (statutory rates): tables 4-18 to 4-21 and the text between them, read 2026-12-14 | none stated; the rates are the State Council's and the People's Bank's statutory decisions (the section's own definition), outside copyright with purely factual information (PRC Copyright Law, article 5); the figures and dates only are transcribed, none of the annals' text | https://data.fjdsfzw.org.cn/upload/Annals/2011/%E9%87%91%E8%9E%8D%E5%BF%97/epub/ops/342.htm (and 343.htm, the benchmark rates) | yes | EP1b-A: the yuan's lending rate to state industry, the changes January 1950 to October 1971 (policy-rates.tsv) |
| Shandong Provincial Gazetteer, Finance annals (山东省志·金融志, the Shandong Local Chronicles Compilation Committee), "the statutory rates of 1949-1979", as the Shandong local records archive's online edition carries it, read 2026-12-14 | none stated on the page; the rates are the People's Bank's and the provincial bank's statutory decisions, outside copyright with purely factual information (PRC Copyright Law, article 5); the figures and dates only are transcribed, none of the annals' text | https://shandong-chorography.org/database/a/section/54/article/308/ | yes | EP1b-A: the yuan's lending rate to state industry in October 1949, May 1950 and January 1954, regional proxies (policy-rates.tsv) |
| People's Daily (人民日报), 4 October 1955, page 2: the People's Bank's notice lowering its deposit and lending rates, as cn.govopendata.com's copy carries it, read 2026-12-14 | none stated on the page; the notice is a state organ's decision, outside copyright with purely factual information (PRC Copyright Law, article 5); one figure and its date transcribed, none of the text | https://cn.govopendata.com/renminribao/1955/10/04/2/ | yes | EP1b-A: the yuan's lending rate to state industry from January 1956, 4.8 per mille a month (policy-rates.tsv) |
| Swiss National Bank | non-commercial use only | https://www.snb.ch/en/srv/disclaimer_copyright | **no** | the BIS for the years it has; the gap rule before |
| Deutsche Bundesbank; ECB | the ESCB's common reuse policy: free, with the source quoted | https://www.bundesbank.de/en/homepage/user-information/terms-of-use-642972?index=6 , https://www.ecb.europa.eu/stats/ecb_statistics/governance_and_quality_framework/html/usage_policy.en.html | yes | quote the source; mark what was changed; the ECB's sold-product notice as the Bank of Canada's |
| Reserve Bank of Australia | CC BY 4.0, and its financial data may be used commercially | https://www.rba.gov.au/copyright/ | yes | Source: RBA; not its third-party tables |
| World Bank, Pink Sheet and MUV index | CC BY 4.0 | as above | yes | as above |
| Grilli-Yang index (the 1900-2016 update on Mendeley Data) | CC BY-NC 3.0 | https://data.mendeley.com/datasets/j24mjpcrrz | **no** | evidence only |
| Jacks (2019) commodity prices, openICPSR 198401 | could not be read (the page blocks automated readers); the study says it mixes in a paid database | https://www.openicpsr.org/openicpsr/project/198401/view | **unclear: no** | evidence only |
| Ilzetzki-Reinhart-Rogoff regimes | none stated | https://www.ilzetzki.com/irr-data | **unclear: no** | a regime's dates are facts; its codes are theirs |
| Correlates of War, State System Membership | its terms forbid commercial use and redistribution | https://correlatesofwar.org/data-sets/ | **no** | the 1900 statuses from the Factbook, Wikidata and the facts in Wikipedia |
| CIA World Factbook (the GitHub mirror) | US public domain; the mirror CC0 1.0 | https://github.com/factbook/factbook.json | yes | the CIA left it on 2026-02-04 |
| Wikipedia | CC BY-SA 4.0 | https://foundation.wikimedia.org/wiki/Policy:Terms_of_Use | yes, but ShareAlike binds the text | facts only, never its wording |
| Wikidata | CC0 1.0 | https://www.wikidata.org/wiki/Wikidata:Licensing | yes | none needed |

## 3. What LC1 changed

- **The Rankings:** the 17 measures whose figures are the IMF's, UNODC's, the WFE's, the WHO's, the UN IGME's or UNESCO's rank the player's cities only (`measures.tsv` says why in each `none:`): inflation, the real rate, reserves, broad money, private credit, debt, the budget balance, tax revenue, interest over revenue, the current account, bad loans, bank capital, homicides, market capitalisation, health spending, deaths under five, tertiary enrolment. The price level and the money against parity are now the World Bank's own GDP at market rates over its GDP at PPP (the same figure for nearly every nation; the six the Bank converts at another rate now agree with their GDP); the OECD's wages are divided by the Bank's GDP in local money over its GDP in US$. 7,049 figures where there were 9,643.
- **The credits:** the world's attribution file now ships beside the exe with the Earth's, and both files' credits were brought to what each licence asks today (section 4).
- **Queued then:** the Rankings' measures back from sources that allow it (LC2, below), world-1.bin baked again without the IMF's figures (LC3), and a Credits page in the game (CR1).
- **LC3 (2026-11-02):** world-1.bin and its fixture baked again with none of the IMF's figures: the paths' price level is the BLS's CPI-U for the US and the Bank's GDP deflator for every other nation (ILOSTAT's consumer prices are the IMF's, row above), a money's annual rate where the BIS has no month is PWT's xr to 2023 and then the Bank's GDP in local money over its GDP in US$, and the prices layer divides by the BLS's CPI-U. The file goes beside the exe (`Build EXE.bat`). LC2 was to take the same choice for inflation, the GDP deflator (NY.GDP.DEFL.KD.ZG); it took the household consumption deflator instead (below).
- **LC2 (2026-11-08):** nine of LC1's measures back in the Rankings from the rows above: inflation as the household consumption deflator's change (NE.CON.PRVT.CN over .KN, LC3-L, nearer consumer prices than the GDP deflator), deaths under five from WPP 2024, private credit from the BIS's total credit, and for the OECD's 38 members only the current account, general government debt, balance, tax revenue and interest over revenue (the Economic Outlook 119) and health spending (the OECD's health accounts). ILOSTAT's consumer prices stay out (the IMF's, row above). The real rate, reserves, broad money, bad loans, bank capital, homicides, market capitalisation and tertiary enrolment stay the player's: no source found that allows sale, and the BIS's policy rate is not the lending rate the real rate is defined on.

## 4. Where the credits are, and where they belong

- `tools/earth/ATTRIBUTION-2.txt` goes beside the exe as `data/earth-2-ATTRIBUTION.txt` (ET1), and since LC1 `tools/world/ATTRIBUTION.txt` as `data/world-ATTRIBUTION.txt`: the Rankings' file and the two fixtures are in the jar, so their credits travel with it.
- In the game, the Rankings' (i) names each source with its licence. The title screen's Credits page (CR1, extended by CR1-L, CR1-J and CRL1) shows both attribution files in full, the fonts' and icons' notices, the libraries' and runtime's terms, and the source-archive information. CRL2 adds the historical and modern calibration entries to the existing world attribution file; the page and the copy beside the exe keep the same text.


## 5. R6e's GM crop proxy (read 2026-11-21)

| source | licence | read at | commercial | attribution / changed mapping |
|---|---|---|---|---|
| Klümper, W. and Qaim, M. (2014), A Meta-Analysis of the Impacts of Genetically Modified Crops, PLOS ONE 9(11): e111629 | CC BY 4.0; the article's copyright notice links this deed | https://journals.plos.org/plosone/article?id=10.1371/journal.pone.0111629 ; https://creativecommons.org/licenses/by/4.0/ | yes, with attribution | Credit and DOI in tools/world/ATTRIBUTION.txt, shipped beside the exe. The game uses the abstract's rounded 22% as an approximate all-CROPS mapping on Grain/Mixed Farm; body21% and the heterogeneous crops, traits and countries remain disclosed. Modern anchors stay500/69; pre-GM output is anchor/1.22, independently additive beside PE20/E10. No paper, table or image is copied. |
| USDA ERS, Recent Trends in GE Adoption (updated 2025-12-12) | factual commercial-introduction date, no dataset or image copied | https://www.ers.usda.gov/data-products/adoption-of-genetically-engineered-crops-in-the-united-states/recent-trends-in-ge-adoption | date fact | 1996; June is the game's placeholder, monthKnown=false. |

## 6. R6e-rest's pressure exchanger (read 2026-11-24)

Single figures, each a fact (the rule above; the study's section 2): the game states what was measured, in its own words, and copies no table, image or wording.

| source | licence | read at | commercial | attribution / changed mapping |
|---|---|---|---|---|
| Energy Recovery Inc., ships 20,000th PX Pressure Exchanger (23 Apr 2019) | the maker's release; a date fact | https://energyrecovery.com/media-center/energy-recovery-reaches-landmark-ships-20000th-px-pressure-exchanger/ | date fact | E22's 1997, Canary Islands; June is the game's placeholder, monthKnown=false. |
| Stover, R.L. (2010), Desalination and Water Treatment 13:33-41, doi:10.5004/dwt.2010.1064, pp38-39 | the publisher's copyright; a figure quoted is a fact | https://www.deswater.com/DWT_articles/TDWT_I_13_01-03_tfja/TDWT_A_10513367/TDWT_A_10513367_O.pdf | figure fact | Las Palmas III's SWRO process 3.49 to 2.68 kWh/m3 after the PX retrofit; the game applies the ratio to the RO step alone. |
| US DOE, Seawater Desalination Bandwidth Study (Oct 2017), pp16, 24 | a US government work | https://www.energy.gov/sites/default/files/2017/12/f46/Seawater_desalination_bandwidth_study_2017.pdf | yes | The RO step with energy recovery, 2.7 kWh/m3 (Carlsbad), as the part of the plant's 3.449 kWh/m3 the step applies to. |
| Lemes et al. (2013), Desalination and Water Treatment 51:749-758, doi:10.1080/19443994.2012.699342, abstract | CC BY-NC-ND 4.0 | https://doi.org/10.1080/19443994.2012.699342 | evidence only | The cross-check only (Las Palmas III whole plant 5.18 to 4.15 kWh/m3); no number of it is in the game. |

## 7. CRL2: the data credits left open (read 2026-12-02)

These rulings concern the copies and uses named below, not permission to redistribute whole books,
reports, illustrations or other providers' data. Each quoted fragment is from the publisher's own
terms, at the linked URL, read 2026-12-02.

### Historical Statistics, the Year Books and the 1901 census

The [Statistics Canada Open Licence FAQ](https://www.statcan.gc.ca/en/terms-conditions/open-licence-faq),
question 3, expressly covers information "regardless of medium, format or reference year". Question 6
excludes third-party rights and says third-party material is clearly identified. The
[licence](https://www.statcan.gc.ca/en/terms-conditions/open-licence) permits selling value-added
products and requires an adapted-source notice and no implied endorsement. This settles the old
11-516-X conflict by table, rather than treating the age or joint authorship of the volume as a ban.

| tables used | publisher's source notes checked | ruling and scope |
|---|---|---|
| A248-253, household size; A351-368, immigration occupations | [Section A](https://www150.statcan.gc.ca/n1/pub/11-516-x/sectiona/4147436-eng.htm): censuses; Department of Manpower and Immigration; the preceding edition's series | yes: the published government statistics, not the chapter's prose |
| B35-50, deaths by cause; B51-58, infant deaths; B285-297, hospital stay | [Section B](https://www150.statcan.gc.ca/n1/pub/11-516-x/sectionb/4147437-eng.htm): Statistics Canada Vital Statistics and Hospital Statistics | yes: these statistical series, not other contributors' health material |
| M428-445, domestic disappearance of food | [Section M](https://www150.statcan.gc.ca/n1/pub/11-516-x/sectionm/4057754-eng.htm): Statistics Canada, Agriculture Division | yes: the department's food-balance estimates, adapted to a game basket |
| Q97-101, electricity customers | [Section Q](https://www150.statcan.gc.ca/n1/pub/11-516-x/sectionq/4057756-eng.htm): the Electric Power Statistics series and its predecessors | yes: these government statistics; the separately identified Canadian Petroleum Association series Q55-74 are not covered by this ruling |
| T147-194, motor registrations | [Section T](https://www150.statcan.gc.ca/n1/pub/11-516-x/sectiont/4147444-eng.htm): Statistics Canada motor-vehicle publications; 1903 Ontario registrations | yes for the Statistics Canada compilation used here; not a licence for unrelated transport material |
| Canada Year Books 1907, 1913 and 1975, and Census of Canada 1901 wage statistics | the Year Books and census are government publications on Statistics Canada's site; the game uses their statistical tables, not separately credited illustrations or prose | yes under the same reference-year rule; the actual tables and transformations are named in the attribution file |

This is a bounded reading of the publisher's scope statement and table notes. It does not convert
every source cited anywhere in 11-516-X to an open licence, nor change LC1's decision about what its
historical pipeline actually shipped.

### Currency data

| source and terms | publisher's words | ruling for this sold game |
|---|---|---|
| IMF COFER; [IMF Copyright and Usage](https://www.imf.org/en/About/copyright-and-terms), Special Terms for Statistical Data | "For any potential commercial reuse of IMF Data, email copyright@imf.org to request permission." | no without permission. The same section allows extraction and describes resale of standalone data, but its express commercial-permission condition remains. Neither free access nor a credit is permission; no yes is inferred. |
| ECB euro foreign exchange reference rates; [copyright](https://www.ecb.europa.eu/services/using-our-site/disclaimer/html/index.en.html), copyright conditions 1-3; [ESCB reuse policy](https://www.ecb.europa.eu/stats/ecb_statistics/governance_and_quality_framework/html/usage_policy.en.html) | "the ECB must be cited as the source"; "If the information is modified by the user" | yes for this use with the source and transformations stated. The ESCB policy requires the statistics themselves to remain unmodified; copyright condition 3 explicitly covers disclosed user calculations. This game distributes its own calibrated coefficients and simulated paths, not an altered ECB data table. Buyers must be told before payment and whenever they access the information that the original is free on the ECB site. No right to third-party data is inferred. |
| Bank of Canada card lending rate; [Terms of Use](https://www.bankofcanada.ca/terms/), sections 1.1-1.3 | "You must attribute the Bank of Canada as the source of the content, and indicate if changes were made." | yes with attribution, changes and no endorsement. A prospective purchaser must be told before distribution or sale that the content came from the Bank's website and is available there free of charge. Third-party content is excluded. |

### Modern figures and the other household evidence

| source and use | publisher's terms read on 2026-12-02 | ruling and precise use |
|---|---|---|
| Statistics Canada: Crime (2025 police and offences), CareType (2025 child care; school-age release 2026-03-12), WageBand (2021 Census 98-10-0309-01), BridgeWorks (CPI 18-10-0005-01, 1997-2025) | [Open Licence](https://www.statcan.gc.ca/en/terms-conditions/open-licence), as above | yes; each has a separate adapted-source notice, reference period and source URL in the attribution file. The game's violent-share, imprisonment and skill-band estimates are distinguished from the published observations. |
| FAO, Global Forest Resources Assessment 2020 database: forest area and growing stock, used in World and Resource | [Statistical Database Terms](https://www.fao.org/contact-us/terms/db-terms-of-use/en/): "Creative Commons Attribution-4.0 International licence"; default for corporate statistical databases unless a dataset says otherwise | yes for the database copy: FAO. 2020. dataset, access date, URL, CC-BY-4.0; no use to promote the game and no implied endorsement. [FRA 2020](https://www.fao.org/forest-resources-assessment/past-assessments/fra-2020/en/) and [database](https://fra-data.fao.org/assessments/fra/2020/). This ruling does not license the separately published main report under CC BY-NC-SA 3.0 IGO; no report, table, text or image is reproduced. The game's 31% and 13,700 m3/km2 are unchanged. |
| IRENA (2022), Renewable Power Generation Costs in 2021, hydropower cost and capacity factor in BuildingManager | [Publication's copyright page](https://www.irena.org/-/media/Files/IRENA/Agency/Publication/2022/Jul/IRENA_Power_Generation_Costs_2021.pdf), p. 2: "appropriate acknowledgement is given of IRENA as the source and copyright holder" | yes for the publication's own material under its reuse notice; credit IRENA (2022), title, International Renewable Energy Agency, Abu Dhabi, copyright IRENA 2022. No third-party material copied. The $3,000/kW game estimate is distinguished from IRENA's $2,135/kW and 45% observations. |
| OECD, Minimum relative to average wages of full-time workers, DSD_EARNINGS@MIN2AVE, LabourMarket | [OECD terms](https://www.oecd.org/en/about/terms-conditions.html), section 3: "for any purpose, even for commercial use" | yes for OECD data without additional restrictions; source/year/dataset/URL/access date and pass the acknowledgement requirement onward. The 0.45 tie is the game's choice within the cited range, not a published OECD statistic. Spec-wages S1 identifies the range as calculated from the 33-country 2025 kaitz measure in world-2025.json. |
| OSFI, Office of the Chief Actuary, Actuarial Study No. 22 (2021), Canadian 2019 mortality, AgeBand | [OSFI terms](https://www.osfi-bsif.gc.ca/en/terms-conditions), Commercial reproduction: "without prior written permission" | no commercial grant for report reproduction. The study is factual evidence for two game-derived grouped mortality anchors, not a shipped mortality table. Under this note's standing facts rule, those isolated calculations may remain; this is not a yes for OSFI material. The source and absence of a reproduction licence are stated in the credit. |
| CIHI, Hospital stays in Canada, 2022-2023, Sickness's 7.3-day anchor | [CIHI terms](https://www.cihi.ca/en/about-cihi/terms-of-use): "commercial use of CIHI Materials" requires "express prior written authorization"; software incorporation is expressly restricted too | no commercial/software reproduction grant for CIHI Materials. Only one numerical fact is evidence for the game's own technology ratio; no CIHI compilation, report, table, chart, image or wording is incorporated. It remains under the standing facts rule, not an inferred open licence. Credit states this scope. |
| Dominion Bureau of Statistics, Bakeries 1964; Canada Year Book 1918 and 1975; 1941/1951 censuses, consumption.json | Statistics Canada Open Licence and reference-year FAQ above | yes for their government statistical tables, with adapted-source notice. These supporting sources were also found by CRL2's source audit, beyond CRL1's shorter list. |
| Canadian Department of Labour, Cost of Living 1915, vol. II | Government work first published 1915; [Copyright Act section 12](https://laws-lois.justice.gc.ca/eng/acts/C-42/section-12.html): "a period of fifty years following the end of that calendar year" | the Crown copyright term ended in 1965; factual historical household-budget evidence, no report wording copied. No broader licence for the digitizing website is inferred. |
| US Census, Historical Statistics of the United States to 1970, S108-119; USDA Bureau of Agricultural Economics, 1947 household-fuel evidence | US government works; [Census citation policy](https://www.census.gov/about/policies/citation.html) | public domain; credited by publisher and publication. The game uses the evidence for estimates, without reproducing a report or source table. |
| NCES (U.S. Department of Education, National Center for Education Statistics), Digest of Education Statistics 2022, tables 201.20 (grades 9-12 against the population 14-17, 1889-90 to fall 2021) and 201.10 (public enrolment as a percent of 5- to 17-year-olds, 1869-70 to 2019-20), read 2026-12-02: `SchoolAttendance` and Education's FOUNDING_HIGH, FOUNDING_HIGH_1900 and FOUNDING_ELEMENTARY_1900 (EDU2, EDU3) | a US government work, public domain under 17 U.S.C. 105 | yes; credited by publisher, publication and table, as the class's javadoc does |

The facts ruling for OSFI and CIHI follows the existing rule in this note and the single-figure
precedent in section 6. It does not turn their restrictive terms into commercial licences. An expansion
from these isolated numerical anchors to their tables, prose, data files or illustrations needs an
open replacement or the publisher's permission first. IMF's copied eight-share reserve vector is a
shipped table rather than such isolated evidence, so that preset and vector are removed, not credited
as permitted. No replacement vector is invented.

FAO copy verification, 2026-12-02: the [FRA platform](https://fra-data.fao.org/assessments/fra/2020/WO/home/)
displays CC BY 4.0 in its production footer and links to the database terms, whose Annex 1 names FRA.
The [global data query](https://fra-data.fao.org/api/cycle-data/table/table-data?assessmentName=fra&cycleName=2020&countryIso=WO&regionCode=WO&countryISOs%5B%5D=WO&tableNames%5B%5D=extentOfForest&tableNames%5B%5D=growingStockTotal&columns%5B%5D=2020)
gives forest area 4,058,930.81 and land area 13,038,546.75 (thousand hectares), and growing stock
556,525.9 (million m3), each marked `faoEstimate: true`. The [dashboard metadata](https://fra-data.fao.org/api/cycle-data/dashboard?assessmentName=fra&cycleName=2020&countryIso=WO)
confirms those units. These round to 4.06 billion hectares, 31% and 557 billion m3, and 13,700 m3/km2.
No dataset-specific licence override appeared in the fetched global data, dashboard or metadata;
this does not warrant unrelated FRA material or promotions. It verifies a permitted copy for the
unchanged figures without claiming that the old code originally took that copy.
