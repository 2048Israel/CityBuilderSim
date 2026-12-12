# SaveHeader.java - 125 lines · 21 methods · 0 constants · model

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
> The raw save and history go through the same converter chain as a load before
> Gson reads these fields, which match DataSave. The original format still
> determines eligibility; migrated fields supply the city's displayed figures.
> 
> The menu reads the file itself rather than trusting separate metadata that
> could outlive a failed save.

**Uses:** [SaveConversions](SaveConversions.md) (3), [Founding](Founding.md) (1)

**Used by (14):** [Game](Game.md), [GameFiles](GameFiles.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [OpeningPolicies](OpeningPolicies.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveDump](SaveDump.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SavedCities](SavedCities.md), [ScaleCheck](ScaleCheck.md), [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `private int month` | Field names must match DataSave exactly - see above. |
| 31 | `private long population` |  |
| 32 | `private double cash` |  |
| 34 | `private String slotName` |  |
| 35 | `private String gameVersion` |  |
| 36 | `private int saveFormat` |  |
| 37 | `private long savedAt` |  |
| 40 | `private String cityName` | The city's name (0.7.10), DataSave's founding record's; absent on an older save. |
| 46 | `private Long worldSeed` | The world's seed (DataSave's key of that name; LB4): with the name, the founding a slot shares with the city in play. |
| 53 | `private Double foundingCash` | What the city was founded with (DataSave's key of that name, set once at the founding and never changed; LB5): with the name and the seed, the founding a slot shares with the city in play, so that a re-found on the sa... |
| 61 | `private String currencyPlural` | What the Rankings board reads of a saved city beside its history (LB3, SavedCities): the money's name, the world's prices, the money's unit, and the land and the people by age band as they stood at the last save. |
| 62 | `private double[] worldEconomy` |  |
| 63 | `private double[] denomination` |  |
| 64 | `private double[] cohorts` |  |
| 65 | `private String[] bandNames` |  |
| 67 | `private double landOwned` | The city's dry ground in square feet (DataSave.landOwned); 0 on a save from before land existed. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 106 | **type** `public class SaveHeader` | Just enough of a save to label it on the slot list. |
| 23 | 5 | `static SaveHeader converted(com.google.gson.JsonObject json, int sourceFormat)` | Called only after raw conversion (or with safe unsupported-format metadata); eligibility keeps the original format. |
| 69 | 1 | `public int getMonth()` |  |
| 70 | 1 | `public long getPopulation()` |  |
| 71 | 1 | `public double getCash()` |  |
| 72 | 1 | `public String getSlotName()` |  |
| 73 | 1 | `public String getGameVersion()` |  |
| 74 | 1 | `public int getSaveFormat()` |  |
| 75 | 1 | `public long getSavedAt()` |  |
| 77 | 1 | `public Long getWorldSeed()` | The world's seed as saved, or null on a save that does not carry it (LB4: such a slot is never the city in play). |
| 79 | 1 | `public Double getFoundingCash()` | The cash the city was founded with as saved, or null on a save that does not carry it (LB5: such a slot is never the city in play). |
| 82 | 1 | `public String getCurrencyPlural()` | The city's money in the plural ("Arden dollars"), or null on a save that does not carry it. |
| 84 | 1 | `public double[] getWorldEconomy()` | WorldEconomy.toSaveArray(), or null: WorldEconomy.restore reads it. |
| 86 | 1 | `public double[] getDenomination()` | Denomination.toSaveArray() (the unit and the reforms), or null: Denomination.restore reads it. |
| 88 | 1 | `public double[] getCohorts()` | The pyramid, PopulationCohorts.toSaveArray(), or null: PopulationCohorts.restore reads it with getBandNames(). |
| 90 | 1 | `public String[] getBandNames()` | The age bands the cohorts were written with, or null on a save from before they travelled. |
| 92 | 1 | `public double getLandOwned()` | The city's dry ground in square feet as last saved; 0 when the save does not know. |
| 94 | 3 | `public boolean hasName()` |  |
| 103 | 3 | `public String getCityName()` | The city in the slot, by name - for the slot list. |
| 108 | 3 | `public boolean isFromNewerBuild()` | True when this file was written by a build that knows more than this one. |
| 117 | 3 | `public boolean isNoLongerReadable()` | True when this file is older than this build loads, below GameVersion.OLDEST_LOADABLE_FORMAT (0.7.108; until then, before the sector template only) - refused as a newer build's file is. |
| 122 | 3 | `public boolean isReadableHere()` | Loadable by this build: neither from a newer one nor older than it reads. |

