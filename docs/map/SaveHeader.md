# SaveHeader.java - 183 lines · 29 methods · 0 constants · model

`ham/citybuildersim/SaveHeader.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Just enough of a save to label it on the slot list.
> 
> WHY THIS IS NOT A SEPARATE FILE
> 
> The obvious way to show "Month 213 - 1,240 people" on a menu is to write a
> small .meta file beside each save. That is two files per slot which have to
> agree, and the day they stop agreeing the menu lies about what is in a slot -
> which is the one thing a save menu must never do.
> 
> A native save streams only these fields, which match DataSave; its history
> is never needed for a label. An older supported format goes through its
> metadata converter chain before its header fields are interpreted. The
> original format determines eligibility; migrated fields supply its figures.
> 
> The menu reads the file itself rather than trusting separate metadata that
> could outlive a failed save.

**Uses:** [SaveConversions](SaveConversions.md) (3), [World](World.md) (1), [Founding](Founding.md) (1)

**Used by (17):** [FirstHourCheck](FirstHourCheck.md), [Game](Game.md), [GameFiles](GameFiles.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [OpeningPolicies](OpeningPolicies.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveDump](SaveDump.md), [SaveFileCheck](SaveFileCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SavedCities](SavedCities.md), [SavedPlaces](SavedPlaces.md), [ScaleCheck](ScaleCheck.md), [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 61 | `private int month` | Field names must match DataSave exactly - see above. |
| 62 | `private long population` |  |
| 63 | `private double cash` |  |
| 65 | `private String slotName` |  |
| 66 | `private String gameVersion` |  |
| 67 | `private int saveFormat` |  |
| 68 | `private long savedAt` |  |
| 71 | `private String savePairToken, cityId, worldKind, earthData` | GLB1-A. |
| 72 | `private Double earthLat, earthLon` |  |
| 86 | `private String cityName` | The city's name (0.7.10), DataSave's founding record's; absent on an older save. |
| 92 | `private Long worldSeed` | The world's seed (DataSave's key of that name; LB4): with the name, the founding a slot shares with the city in play. |
| 99 | `private Double foundingCash` | What the city was founded with (DataSave's key of that name, set once at the founding and never changed; LB5): with the name and the seed, the founding a slot shares with the city in play, so that a re-found on the sa... |
| 107 | `private String currencyPlural` | What the Rankings board reads of a saved city beside its history (LB3, SavedCities): the money's name, the world's prices, the money's unit, and the land and the people by age band as they stood at the last save. |
| 108 | `private double[] worldEconomy` |  |
| 109 | `private double[] denomination` |  |
| 110 | `private double[] cohorts` |  |
| 111 | `private String[] bandNames` |  |
| 113 | `private double landOwned` | The city's dry ground in square feet (DataSave.landOwned); 0 on a save from before land existed. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 163 | **type** `public class SaveHeader` | Just enough of a save to label it on the slot list. |
| 24 | 3 | `static com.google.gson.JsonObject metadata(java.io.Reader input) throws java.io.IOException` | Keep only this small schema while skipping the city's large arrays and objects in the reader. |
| 29 | 23 | `static com.google.gson.JsonObject metadata(java.io.Reader input, java.util.Set<String> extraInputFields) throws java.io.IOExcep...` | Legacy metadata inputs are explicit, so a menu never needs the full city or its history. |
| 54 | 5 | `static SaveHeader converted(com.google.gson.JsonObject json, int sourceFormat)` | Called only after raw conversion (or with safe unsupported-format metadata); eligibility keeps the original format. |
| 74 | 1 | `public String getSavePairToken()` |  |
| 75 | 1 | `public String getCityId()` |  |
| 76 | 1 | `public Double getEarthLat()` |  |
| 77 | 1 | `public Double getEarthLon()` |  |
| 79 | 5 | `public boolean hasEarthSite()` |  |
| 115 | 1 | `public int getMonth()` |  |
| 116 | 1 | `public long getPopulation()` |  |
| 117 | 1 | `public double getCash()` |  |
| 118 | 1 | `public String getSlotName()` |  |
| 119 | 1 | `public String getGameVersion()` |  |
| 120 | 1 | `public int getSaveFormat()` |  |
| 121 | 1 | `public long getSavedAt()` |  |
| 123 | 1 | `public Long getWorldSeed()` | The world's seed as saved, or null on a save that does not carry it (LB4: such a slot is never the city in play). |
| 125 | 1 | `public Double getFoundingCash()` | The cash the city was founded with as saved, or null on a save that does not carry it (LB5: such a slot is never the city in play). |
| 128 | 1 | `public String getCurrencyPlural()` | The city's money in the plural ("Arden dollars"), or null on a save that does not carry it. |
| 130 | 1 | `public double[] getWorldEconomy()` | WorldEconomy.toSaveArray(), or null: WorldEconomy.restore reads it. |
| 132 | 1 | `public double[] getDenomination()` | Denomination.toSaveArray() (the unit and the reforms), or null: Denomination.restore reads it. |
| 134 | 1 | `public double[] getCohorts()` | The pyramid, PopulationCohorts.toSaveArray(), or null: PopulationCohorts.restore reads it with getBandNames(). |
| 136 | 1 | `public String[] getBandNames()` | The age bands the cohorts were written with, or null on a save from before they travelled. |
| 138 | 1 | `public double getLandOwned()` | The city's dry ground in square feet as last saved; 0 when the save does not know. |
| 140 | 3 | `public boolean hasName()` |  |
| 149 | 3 | `public String getCityName()` | The city in the slot, by name - for the slot list. |
| 158 | 6 | `public boolean sameCityAs(SaveHeader other)` | Whether {@code other} holds the same founded city (SVS1, finding 7's only-copy reading): by the city's identity when both saves have one, else by the founding a slot shares with the city in play (name, world seed and ... |
| 166 | 3 | `public boolean isFromNewerBuild()` | True when this file was written by a build that knows more than this one. |
| 175 | 3 | `public boolean isNoLongerReadable()` | True when this file is older than this build loads, below GameVersion.OLDEST_LOADABLE_FORMAT (0.7.108; until then, before the sector template only) - refused as a newer build's file is. |
| 180 | 3 | `public boolean isReadableHere()` | Loadable by this build: neither from a newer one nor older than it reads. |

