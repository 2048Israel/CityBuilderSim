package ham.citybuildersim;

/**
 * Just enough of a save to label it on the slot list.
 *
 * WHY THIS IS NOT A SEPARATE FILE
 *
 * The obvious way to show "Month 213 - 1,240 people" on a menu is to write a
 * small .meta file beside each save. That is two files per slot which have to
 * agree, and the day they stop agreeing the menu lies about what is in a slot -
 * which is the one thing a save menu must never do.
 *
 * A native save streams only these fields, which match DataSave; its history
 * is never needed for a label. An older supported format goes through its
 * metadata converter chain before its header fields are interpreted. The
 * original format determines eligibility; migrated fields supply its figures.
 *
 * The menu reads the file itself rather than trusting separate metadata that
 * could outlive a failed save.
 */
public class SaveHeader {

    /** Keep only this small schema while skipping the city's large arrays and objects in the reader. */
    static com.google.gson.JsonObject metadata(java.io.Reader input) throws java.io.IOException {
        return metadata(input, java.util.Set.of());
    }

    /** Legacy metadata inputs are explicit, so a menu never needs the full city or its history. */
    static com.google.gson.JsonObject metadata(java.io.Reader input, java.util.Set<String> extraInputFields)
            throws java.io.IOException {
        var reader = new com.google.gson.stream.JsonReader(input);
        if (reader.peek() == com.google.gson.stream.JsonToken.END_DOCUMENT) return null;
        if (reader.peek() == com.google.gson.stream.JsonToken.NULL) { reader.nextNull(); return null; }
        if (reader.peek() != com.google.gson.stream.JsonToken.BEGIN_OBJECT)
            throw new IllegalArgumentException("This save file is empty or damaged.");
        var names = new java.util.HashSet<String>();
        for (var field : SaveHeader.class.getDeclaredFields())
            if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) names.add(field.getName());
        names.addAll(extraInputFields);
        var metadata = new com.google.gson.JsonObject();
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (names.contains(name)) metadata.add(name, com.google.gson.JsonParser.parseReader(reader));
            else reader.skipValue();
        }
        reader.endObject();
        if (reader.peek() != com.google.gson.stream.JsonToken.END_DOCUMENT)
            throw new IllegalArgumentException("This save file has trailing data.");
        return metadata;
    }

    /** Called only after raw conversion (or with safe unsupported-format metadata); eligibility keeps the original format. */
    static SaveHeader converted(com.google.gson.JsonObject json, int sourceFormat) {
        SaveHeader header = new com.google.gson.Gson().fromJson(json, SaveHeader.class);
        header.saveFormat = sourceFormat;
        return header;
    }

    /* Field names must match DataSave exactly - see above. */
    private int month;
    private long population;
    private double cash;

    private String slotName;
    private String gameVersion;
    private int saveFormat;
    private long savedAt;

    // GLB1-A. Read at the same time as the rest of the slot, with SAVE1's header conversions.
    private String savePairToken, cityId, worldKind, earthData;
    private Double earthLat, earthLon;

    public String getSavePairToken() { return savePairToken; }
    public String getCityId() { return cityId; }
    public Double getEarthLat() { return earthLat; }
    public Double getEarthLon() { return earthLon; }

    public boolean hasEarthSite() {
        return World.Kind.EARTH.name().equals(worldKind) && earthData != null && !earthData.isBlank()
                && earthLat != null && Math.abs(earthLat) <= 90
                && earthLon != null && Double.isFinite(earthLon);
    }

    /** The city's name (0.7.10), DataSave's founding record's; absent on an older save. */
    private String cityName;

    /**
     * The world's seed (DataSave's key of that name; LB4): with the name, the founding a slot shares with the city in play. Null on a save that has none,
     * which never matches: DataSave.getFounding derives a seed for an old save at load and this header cannot, so a match there would be a guess.
     */
    private Long worldSeed;

    /**
     * What the city was founded with (DataSave's key of that name, set once at the founding and never changed; LB5): with the name and the seed, the founding
     * a slot shares with the city in play, so that a re-found on the same name and world is not taken for the city it replaced. Null on a save that has none,
     * which never matches. Read from the save as it is: nothing is added to the file.
     */
    private Double foundingCash;

    /*
     * What the Rankings board reads of a saved city beside its history (LB3, SavedCities): the money's name, the world's
     * prices, the money's unit, and the land and the people by age band as they stood at the last save. Raw, as saved: the
     * class that owns each decodes it (WorldEconomy.restore, Denomination.restore, PopulationCohorts.restore), never an
     * index here.
     */
    private String currencyPlural;
    private double[] worldEconomy;
    private double[] denomination;
    private double[] cohorts;
    private String[] bandNames;
    /** The city's dry ground in square feet (DataSave.landOwned); 0 on a save from before land existed. */
    private double landOwned;

    public int getMonth()          { return month; }
    public long getPopulation()    { return population; }
    public double getCash()        { return cash; }
    public String getSlotName()    { return slotName; }
    public String getGameVersion() { return gameVersion; }
    public int getSaveFormat()     { return saveFormat; }
    public long getSavedAt()       { return savedAt; }
    /** The world's seed as saved, or null on a save that does not carry it (LB4: such a slot is never the city in play). */
    public Long getWorldSeed()     { return worldSeed; }
    /** The cash the city was founded with as saved, or null on a save that does not carry it (LB5: such a slot is never the city in play). */
    public Double getFoundingCash() { return foundingCash; }

    /** The city's money in the plural ("Arden dollars"), or null on a save that does not carry it. */
    public String getCurrencyPlural() { return currencyPlural; }
    /** WorldEconomy.toSaveArray(), or null: WorldEconomy.restore reads it. */
    public double[] getWorldEconomy() { return worldEconomy; }
    /** Denomination.toSaveArray() (the unit and the reforms), or null: Denomination.restore reads it. */
    public double[] getDenomination() { return denomination; }
    /** The pyramid, PopulationCohorts.toSaveArray(), or null: PopulationCohorts.restore reads it with getBandNames(). */
    public double[] getCohorts()      { return cohorts; }
    /** The age bands the cohorts were written with, or null on a save from before they travelled. */
    public String[] getBandNames()    { return bandNames; }
    /** The city's dry ground in square feet as last saved; 0 when the save does not know. */
    public double getLandOwned()      { return landOwned; }

    public boolean hasName() {
        return slotName != null && !slotName.isBlank();
    }

    /**
     * The city in the slot, by name - for the slot list. A save from before
     * 0.7.10 has none and is the city every save was, Danzik, which is what it
     * loads as (Founding.legacy()), so the list and the load agree.
     */
    public String getCityName() {
        return cityName == null || cityName.isBlank() ? Founding.DEFAULT_CITY_NAME : cityName;
    }

    /**
     * Whether {@code other} holds the same founded city (SVS1, finding 7's only-copy reading): by the city's identity when both
     * saves have one, else by the founding a slot shares with the city in play (name, world seed and founding cash, LB4/LB5),
     * where every part must be there - a guess is never a match.
     */
    public boolean sameCityAs(SaveHeader other) {
        if (other == null) return false;
        if (cityId != null && other.cityId != null) return cityId.equals(other.cityId);
        return cityName != null && worldSeed != null && foundingCash != null
                && cityName.equals(other.cityName) && worldSeed.equals(other.worldSeed) && foundingCash.equals(other.foundingCash);
    }

    /** True when this file was written by a build that knows more than this one. */
    public boolean isFromNewerBuild() {
        return SaveConversions.isFromNewerBuild(saveFormat);
    }

    /**
     * True when this file is older than this build loads, below
     * GameVersion.OLDEST_LOADABLE_FORMAT (0.7.108; until then, before the
     * sector template only) - refused as a newer build's file is.
     */
    public boolean isNoLongerReadable() {
        return SaveConversions.isNoLongerReadable(saveFormat);
    }

    /** Loadable by this build: neither from a newer one nor older than it reads. */
    public boolean isReadableHere() {
        return SaveConversions.canRead(saveFormat);
    }
}
