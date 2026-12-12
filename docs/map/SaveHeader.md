# SaveHeader.java - 149 lines · 22 methods · 0 constants · model

`ham/citybuildersim/SaveHeader.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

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
> is never needed for a label. An older supported format goes through the
> loader's converter chain before its header fields are interpreted. The
> original format determines eligibility; migrated fields supply its figures.
> 
> The menu reads the file itself rather than trusting separate metadata that
> could outlive a failed save.

**Uses:** [SaveConversions](SaveConversions.md) (3), [Founding](Founding.md) (1)

**Used by (14):** [Game](Game.md), [GameFiles](GameFiles.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [OpeningPolicies](OpeningPolicies.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveDump](SaveDump.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SavedCities](SavedCities.md), [ScaleCheck](ScaleCheck.md), [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `private int month` | Field names must match DataSave exactly - see above. |
| 55 | `private long population` |  |
| 56 | `private double cash` |  |
| 58 | `private String slotName` |  |
| 59 | `private String gameVersion` |  |
| 60 | `private int saveFormat` |  |
| 61 | `private long savedAt` |  |
| 64 | `private String cityName` | The city's name (0.7.10), DataSave's founding record's; absent on an older save. |
| 70 | `private Long worldSeed` | The world's seed (DataSave's key of that name; LB4): with the name, the founding a slot shares with the city in play. |
| 77 | `private Double foundingCash` | What the city was founded with (DataSave's key of that name, set once at the founding and never changed; LB5): with the name and the seed, the founding a slot shares with the city in play, so that a re-found on the sa... |
| 85 | `private String currencyPlural` | What the Rankings board reads of a saved city beside its history (LB3, SavedCities): the money's name, the world's prices, the money's unit, and the land and the people by age band as they stood at the last save. |
| 86 | `private double[] worldEconomy` |  |
| 87 | `private double[] denomination` |  |
| 88 | `private double[] cohorts` |  |
| 89 | `private String[] bandNames` |  |
| 91 | `private double landOwned` | The city's dry ground in square feet (DataSave.landOwned); 0 on a save from before land existed. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 129 | **type** `public class SaveHeader` | Just enough of a save to label it on the slot list. |
| 24 | 21 | `static com.google.gson.JsonObject metadata(java.io.Reader input) throws java.io.IOException` | Keep only this small schema while skipping the city's large arrays and objects in the reader. |
| 47 | 5 | `static SaveHeader converted(com.google.gson.JsonObject json, int sourceFormat)` | Called only after raw conversion (or with safe unsupported-format metadata); eligibility keeps the original format. |
| 93 | 1 | `public int getMonth()` |  |
| 94 | 1 | `public long getPopulation()` |  |
| 95 | 1 | `public double getCash()` |  |
| 96 | 1 | `public String getSlotName()` |  |
| 97 | 1 | `public String getGameVersion()` |  |
| 98 | 1 | `public int getSaveFormat()` |  |
| 99 | 1 | `public long getSavedAt()` |  |
| 101 | 1 | `public Long getWorldSeed()` | The world's seed as saved, or null on a save that does not carry it (LB4: such a slot is never the city in play). |
| 103 | 1 | `public Double getFoundingCash()` | The cash the city was founded with as saved, or null on a save that does not carry it (LB5: such a slot is never the city in play). |
| 106 | 1 | `public String getCurrencyPlural()` | The city's money in the plural ("Arden dollars"), or null on a save that does not carry it. |
| 108 | 1 | `public double[] getWorldEconomy()` | WorldEconomy.toSaveArray(), or null: WorldEconomy.restore reads it. |
| 110 | 1 | `public double[] getDenomination()` | Denomination.toSaveArray() (the unit and the reforms), or null: Denomination.restore reads it. |
| 112 | 1 | `public double[] getCohorts()` | The pyramid, PopulationCohorts.toSaveArray(), or null: PopulationCohorts.restore reads it with getBandNames(). |
| 114 | 1 | `public String[] getBandNames()` | The age bands the cohorts were written with, or null on a save from before they travelled. |
| 116 | 1 | `public double getLandOwned()` | The city's dry ground in square feet as last saved; 0 when the save does not know. |
| 118 | 3 | `public boolean hasName()` |  |
| 127 | 3 | `public String getCityName()` | The city in the slot, by name - for the slot list. |
| 132 | 3 | `public boolean isFromNewerBuild()` | True when this file was written by a build that knows more than this one. |
| 141 | 3 | `public boolean isNoLongerReadable()` | True when this file is older than this build loads, below GameVersion.OLDEST_LOADABLE_FORMAT (0.7.108; until then, before the sector template only) - refused as a newer build's file is. |
| 146 | 3 | `public boolean isReadableHere()` | Loadable by this build: neither from a newer one nor older than it reads. |

