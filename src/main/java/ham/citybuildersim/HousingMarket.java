package ham.citybuildersim;

import ham.citybuildersim.sectors.RealEstate;
import ham.citybuildersim.sectors.Retail;
import java.util.*;

/**
 * One monthly residential quote and clearing, with saved class prices and actual leases.
 * WHY (RES3): pooled rents attributed a cheap flat's demand to a vacant premium
 * home. Quotes are asks; only occupied assignments create rental receipts.
 */
public final class HousingMarket {
    /** Liquid savings can fund one year of recurring housing; no unfunded credit is assumed. */
    public static final int SAVINGS_MONTHS = 12;
    /** A monthly transfer between existing cells, not a permanent preference or financial axis. */
    public record Sharing(String source,String target,double groups,double sourceCount,double targetCount,
                          double sourceBudget,double targetBudget) { }
    public static final class ClassState {
        public int recipe,capacity;
        public String dwelling;
        public double ask, capital, carry, demand, homes, occupied, target;
        public double lastTrade, tradeQuantity, tradeValue;
        /** A door's power at the homes' tariff, its share of its building's (EconomyManager.housingCarryParts().power()), and the part of it
         *  its tenant pays the utility (the share the grid lights): what the unbuilt quote clears the hurdle with (PW8, unbuiltQuote()). A
         *  save without them reads none, and the next quote() strikes them; a currency reform scales them with the carry (redenominate(),
         *  REV-PW8's P1). */
        public double power, bill;
        public int stale;
        public boolean available;
        HousingInventory.Key key() { return new HousingInventory.Key(recipe,dwelling); }
        ClassState copy() { ClassState c=new ClassState();c.recipe=recipe;c.capacity=capacity;c.dwelling=dwelling;c.ask=ask;c.capital=capital;
            c.carry=carry;c.demand=demand;c.homes=homes;c.occupied=occupied;c.target=target;c.power=power;c.bill=bill;
            c.lastTrade=lastTrade;c.tradeQuantity=tradeQuantity;c.tradeValue=tradeValue;c.stale=stale;c.available=available;return c; }
    }
    /** A bounded save snapshot; a load restores it without quoting, clearing or repricing. */
    public static final class State {
        public int month=Integer.MIN_VALUE;
        public List<ClassState> classes=new ArrayList<>();
        public List<HousingChoice.Lease> leases=new ArrayList<>();
        public List<HousingChoice.Demand> demand=new ArrayList<>();
        public List<HousingChoice.Offer> pipeline=new ArrayList<>();
        public List<Sharing> sharing=new ArrayList<>();
        public double kept,suitable,crowded,unaffordable,noSuitable,unplaced;
        public double hosted;
        public double rentPriceIndex;
        /** The households housed past the census line, by cell (overcrowding()); an older save has none. */
        public Map<String,Double> overcrowded=new LinkedHashMap<>();
        /** ...those it placed within the line, by cell (boarding, lodging or on a share, not overcrowded); an older save has none. */
        public Map<String,Double> withinTheLine=new LinkedHashMap<>();
        /** The payers boarding with a housed family, by cell, and the month's board, what each boarder cell was billed in
         *  its rent line and each host cell credited as income (strikeBoard()); an older save has none. */
        public Map<String,Double> boarding=new LinkedHashMap<>(),boardPaid=new LinkedHashMap<>(),boardReceived=new LinkedHashMap<>();
        /** The board the clearing's boarders owe, by the home they board in, billed at the next month's household
         *  settlement with the rents (strikeBoard(), REV-RES3b on 19fcb37f0 and on 0925f4661); an older save has none. */
        public List<Board> owed=new ArrayList<>();
        /** The month's board credited to hosts whose boarder's cell had no household left to bill, and owed on a home no
         *  host household was left in (strikeBoard()); an older save has none. */
        public double boardUnsettled,boardUnhosted;
    }
    private final Map<HousingInventory.Key,ClassState> classes=new LinkedHashMap<>();
    private List<HousingChoice.Lease> leases=List.of();
    private int month=Integer.MIN_VALUE;
    private HousingChoice.Result result=new HousingChoice.Result(List.of(),0,0,0,0,0,0);
    private List<HousingChoice.Demand> demand=List.of();
    private List<HousingChoice.Offer> offers=List.of();
    private List<HousingChoice.Offer> pipeline=List.of();
    private List<Sharing> sharing=List.of();
    private double hosted;
    /** Chained comparable paid rent, opened at the first actual rent per capacity; saved through DataSave. */
    private double rentPriceIndex;
    /** Derived pre-migration workspace, discarded by clearing and rebuilt after load. */
    private boolean arrivalProjection, arrivalsNeedFamily;
    private double formingFamilies, formingAdults;
    /** The households housed past the census line this clearing, by cell (overcrowding()), saved with the state. */
    private Map<String,Double> overcrowded=Map.of();
    /** ...those it placed within the line, the payers boarding, and the board paid and received, by cell, saved with it. */
    private Map<String,Double> withinTheLine=Map.of(),boarding=Map.of(),boardPaid=Map.of(),boardReceived=Map.of();
    private double boardUnsettled,boardUnhosted;
    /** The board each boarding cell owes this clearing, by the home it boards in (overcrowding()), settled at the next
     *  month's household settlement on the census the leases were struck on, with the rents (strikeBoard()); saved. */
    private List<Board> owed=List.of();
    /** A boarding cell's board on a home: what overcrowding() set it owing, half the door's ask a household up to its budget. */
    public record Board(String cell,HousingInventory.Key home,double due){}
    /** The most door-equivalents this clearing's trim held to the standing stock past its packing resolution (holdToStock()). */
    private double pastTheStock;
    /** Emergency guests whose host already funds the door; no extra rent or credit is invented. */
    public double hosted(){return hosted;}
    /** Households living past the census line, overcrowded as the censuses counted them, never without a door (overcrowding()). */
    public double overcrowded(){double n=0;for(double v:overcrowded.values())n+=v;return n;}
    /** Their people, at their cells' sizes. */
    public double overcrowdedPeople(){var sizes=sizes();double n=0;for(var e:overcrowded.entrySet())n+=e.getValue()*sizes.getOrDefault(e.getKey(),0);return n;}
    /** Households overcrowding() placed within the census line, boarding, lodging or on a share at no more than two persons
     *  a room: not overcrowded, yet wanting a home of their own (Game.getHouseholdsWantingAHome()); saved with the state. */
    public double withinTheLine(){return sum(withinTheLine);}
    /** The households whose budget funds a share that found no door standing and board with a housed family (overcrowding()),
     *  overcrowded or within the line as their door's persons a room fall, paying their hosts board (strikeBoard()); saved. */
    public double boarders(){return sum(boarding);}
    /** This month's board, the last clearing's boarders', billed into their cells' rent lines at the household settlement
     *  and credited in full to their hosts' cells as income (strikeBoard()); what a boarder could not fund is its unfunded,
     *  as its rent's is. Saved. */
    public double boardPaid(){return sum(boardPaid);}
    /** ...the board credited to hosts whose boarder's cell had no household left to bill, a departure the rents' own
     *  line carries (HouseholdBalance.getUnsettledRent()); and owed on a home no host household was left in, billed to
     *  nobody. Neither has a cause in the month as the game plays it: the leases' census is the settlement's. Saved. */
    public double boardUnsettled(){return boardUnsettled;}
    public double boardUnhosted(){return boardUnhosted;}
    /** The month's board as its settlement struck it, from the saved state: what the load path re-plans on
     *  (HouseholdBalance.planOnly()), so a reloaded plan is the settled month's. */
    public HouseholdBalance.BoardStrike boardStruck(){return new HouseholdBalance.BoardStrike(boardPaid,boardReceived,boardUnsettled);}
    /** The board this clearing's boarders owe, settled at the next month's household settlement; saved. */
    public double boardOwed(){double n=0;for(var b:owed)n+=b.due();return n;}
    public Map<String,Double> boardOwedByCell(){Map<String,Double> m=new LinkedHashMap<>();for(var b:owed)m.merge(b.cell(),b.due(),Double::sum);return m;}
    public double boardReceived(){return sum(boardReceived);}
    /** By cell: past the line, within it, boarding, and the board paid and received. */
    public Map<String,Double> overcrowdedByCell(){return overcrowded;}
    public Map<String,Double> withinTheLineByCell(){return withinTheLine;}
    public Map<String,Double> boardingByCell(){return boarding;}
    public Map<String,Double> boardPaidByCell(){return boardPaid;}
    public Map<String,Double> boardReceivedByCell(){return boardReceived;}
    /** The most door-equivalents this clearing held to the standing stock past the packing resolution: a pass that placed
     *  doors no house has, trimmed rather than thrown partway through the month (holdToStock()); LongPlaytest flags it. */
    public double pastTheStock(){return pastTheStock;}
    private static double sum(Map<String,Double> m){double n=0;for(double v:m.values())n+=v;return n;}
    public double sharingGroups(){return sharing.stream().mapToDouble(Sharing::groups).sum();}
    public List<HousingChoice.Demand> demands(){return demand;}
    /** The last clearing's doors as offered (not saved: a load has none until its next clearing). */
    public List<HousingChoice.Offer> offers(){return offers;}
    public boolean active() { return month!=Integer.MIN_VALUE; }
    public int clearedMonth() { return month; }
    public List<HousingChoice.Lease> leases() { return leases; }
    public List<ClassState> classes() { return classes.values().stream().map(ClassState::copy).toList(); }
    public HousingChoice.Result result() { return result; }
    /** A cell's bills over its count: its own leases' and those of every key it carries before a '#' (sharing and pool keys), summed in the leases' order. */
    public double rentFor(String cell,double count) {
        if(!(count>0))return 0;
        List<HousingChoice.Lease> now=leases;
        RentIndex r=rentIndex;
        if(r==null||r.of()!=now)rentIndex=r=RentIndex.of(now);
        double[] bills=r.bills().get(cell);
        return (bills==null?0:Arrays.stream(bills).sum())/count;
    }
    /**
     * rentFor()'s index of one lease list (SSP1): each lease's bill under its cell and under every key before a '#' in it, in the
     * leases' order, so a cell's sum is the stream's over the same bills in the same order. WHY: rentFor() scanned every lease for
     * every cell, three or four times a month, so its cost grew with the cells times the leases (4.5% of a month at 1,224); a lease
     * list is never changed in place (List.copyOf, toList()), so one built on it holds until the market's leases are replaced.
     */
    private record RentIndex(List<HousingChoice.Lease> of,Map<String,double[]> bills) {
        static RentIndex of(List<HousingChoice.Lease> leases){
            Map<String,List<Double>> by=new HashMap<>();
            for(var l:leases){
                String s=l.cell();
                by.computeIfAbsent(s,k->new ArrayList<>()).add(l.bill());
                for(int i=s.indexOf('#');i>=0;i=s.indexOf('#',i+1))by.computeIfAbsent(s.substring(0,i),k->new ArrayList<>()).add(l.bill());
            }
            Map<String,double[]> bills=new HashMap<>(by.size()*2);
            by.forEach((k,v)->bills.put(k,v.stream().mapToDouble(Double::doubleValue).toArray()));
            return new RentIndex(leases,bills);
        }
    }
    private RentIndex rentIndex;
    public double receipts() { return leases.stream().mapToDouble(HousingChoice.Lease::bill).sum(); }
    /**
     * THE ASKED BURDEN (RES3c, 2026-11-25): what a mover weighs, every household's cheapest suitable class's ask, the
     * rent its next vacant door asks, over the city's take-home pay; NaN off the typed market. A class asks one rent,
     * let or vacant, so a class whose doors are all let still names the price of the next one built.
     * WHY: the paid burden, receipts over take-home, counts what doubled-up households pay. On the 1900 city 41% of
     * households paid nothing as guests and lodgers, the paid burden fell to 0.296 (main 0.717), and Migration read
     * a cheap city where the House asked its anchor. A mover weighs the asking rent (the orchestrator's call). The
     * doors are read from the saved classes, not the clearing's offers, which a load does not keep.
     * A household that fits two to a share in a class's door (HousingChoice.halves(), within the census line) weighs the
     * cheaper of the door's ask and a paid half share's, half the ask: a room in a shared house is an asked rent too, and
     * only a guest pays nothing (the orchestrator's call, 2026-11-25).
     */
    public double askedBurden(Game game,double disposable){return asked(game,disposable,true);}
    /** The same with every household asked a whole door's rent: what a household alone weighs, before a half share is open to it. */
    public double aloneBurden(Game game,double disposable){return asked(game,disposable,false);}
    private double asked(Game game,double disposable,boolean shares){
        if(!active()||!(disposable>0))return Double.NaN;
        double asked=0;var doors=supply(game);
        for(var d:demand){double best=Double.POSITIVE_INFINITY;
            for(var o:doors)if(o.count()>0&&HousingChoice.suitable(d,o,false))best=Math.min(best,shares&&HousingChoice.halves(d,o)?o.rent()/2:o.rent());
            if(Double.isFinite(best))asked+=d.count()*best;}
        return asked/disposable;
    }
    public double rentPriceIndex() { return rentPriceIndex; }
    public double occupied() { return leases.stream().mapToDouble(HousingChoice.Lease::count).sum(); }
    /** Reserve this press's domestic formation before admitting people who start work next press. */
    public void prepareMigration(Game game){
        arrivalProjection=true;formingFamilies=formingAdults=0;
        arrivalsNeedFamily=game.getCohorts().get(AgeBand.BABY)+game.getCohorts().get(AgeBand.CHILD)+game.getCohorts().get(AgeBand.TEEN)>0;
        if(!active())return;
        var current=game.getFamilies();var preview=new FamilyModel();
        preview.restore(current.toSaveArray());preview.rememberHouseholds(current.remembersHouseholds());
        var people=game.getPopulationManager();double[] jobs=new double[PayTier.values().length];
        var posts=people.getJobs();var fill=people.getJobFillRate();
        for(JobType job:JobType.values())jobs[PayTier.of(job).ordinal()]+=posts[job.ordinal()]*fill[job.ordinal()];
        // HF1, as Game's month: the housed out of work in the families, those alone taken out after; the unhoused outside.
        double housed=Math.max(0,Math.min(people.getUnemployed(),game.getUnemployment().getHoused()));
        preview.rebuild(game.getCohorts(),jobs,game.getCrime().prisoners(),people.getUnemployed()-housed+people.getStudyingTotal(),current.getOwnerAdults(),housed);
        preview.setSeekers(game.getUnemployment().getHoused(),people.getStudyingTotal());
        double beforeFamily=0,beforeAdult=0,afterFamily=0,afterAdult=0;
        for(FamilyStructure shape:FamilyStructure.values()){
            double old=0;for(PayTier tier:PayTier.values())old+=current.getFormed(shape,tier);
            // The record against the record (HF1): the alone out of work's households are in both, struck before the split.
            double n=0;for(PayTier tier:PayTier.values())n+=preview.getFormed(shape,tier);
            if(!shape.isRetired()&&shape.dependants()>0){beforeFamily+=old;afterFamily+=n;}else{beforeAdult+=old;afterAdult+=n;}
        }
        // ...and the seekers outside the record, the students (and the out of work, a caller's before HF1), a family where they carry children.
        for(FamilyModel m:new FamilyModel[]{current,preview}){
            double outside=Math.max(0,m.getSeekers(FamilyModel.Seeker.UNEMPLOYED)-m.getAloneOutOfWork())+m.getSeekers(FamilyModel.Seeker.STUDENT);
            double fam=m.dependantsPerAtHomeHousehold()>0?outside:0,alone=outside-fam;
            if(m==current){beforeFamily+=fam;beforeAdult+=alone;}else{afterFamily+=fam;afterAdult+=alone;}
        }
        formingFamilies=Math.max(0,afterFamily-beforeFamily);formingAdults=Math.max(0,afterAdult-beforeAdult);
    }
    /** Read-only migration bound: actual remaining door/guest capacity, with the raw incoming household mix. */
    public FamilyModel.Room roomLeft(Game game,FamilyModel.Room legacy){
        if(!active())return null;
        var inventory=game.getBuildingManager().getHousingInventory();double family=0,compact=0,homes=0,children=0,adults=0;
        Map<String,Boolean> familyCells=new HashMap<>();for(var d:demand)familyCells.put(d.key(),d.children()>0);
        // HO1: the households that own their home live in it, a door of their own that is no slot and none of Real Estate's stock: housed, in their own class, where the cap below counts doors.
        double housedOwners=0;for(var stock:inventory.stock())housedOwners+=inventory.occupied(stock.key(),HousingInventory.Owner.HOUSEHOLD);
        for(var stock:inventory.stock()){
            var c=classes.get(stock.key());if(c==null||!c.available)continue;
            double owned=inventory.owned(c.key(),HousingInventory.Owner.REAL_ESTATE);homes+=owned;
            // Who holds a share, two to a door: a lodger holds none (lodging()), so it is neither a slot taken nor displaced.
            double assigned=leases.stream().filter(l->l.home().equals(c.key())).mapToDouble(HousingMarket::shares).sum();
            // A demolition/title transfer can precede the next monthly clearing.
            // Reserve other rooms for its displaced tenants before admitting arrivals.
            double lost=Math.max(0,assigned-2*owned);
            double parents=leases.stream().filter(l->l.home().equals(c.key())&&familyCells.getOrDefault(l.cell(),false))
                    .mapToDouble(HousingMarket::shares).sum();
            double lostFamilies=Math.min(lost,Math.max(0,parents-2*owned));
            children+=lostFamilies;adults+=lost-lostFamilies;
            double slots=Math.max(0,2*owned-assigned);
            if(c.capacity>FamilyModel.STUDIO_MAX_SIZE)family+=slots;else compact+=slots;
        }
        // Who lives past the census line or beside another family within it (overcrowding()) still seeks a door of its own:
        // its room is kept as the doorless's.
        if(result.unplaced()>0||!overcrowded.isEmpty()||!withinTheLine.isEmpty())for(var d:demand){double taken=leases.stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            double missing=Math.max(0,d.count()-taken+overcrowded.getOrDefault(d.key(),0.0)+withinTheLine.getOrDefault(d.key(),0.0));if(d.children()>0)children+=missing;else adults+=missing;}
        family=Math.max(0,family-children);double inCompact=Math.min(compact,adults);compact-=inCompact;family=Math.max(0,family-(adults-inCompact));
        if(arrivalProjection){
            family=Math.max(0,family-formingFamilies);inCompact=Math.min(compact,formingAdults);compact-=inCompact;family=Math.max(0,family-(formingAdults-inCompact));
        }
        double incoming=0,heads=0,parents=0;
        for(Household c:game.getHouseholdBalance().cells())if(c instanceof WorkingHousehold w){
            double n=game.getFamilies().getFormed(w.shape(),w.tier(),w.stage());incoming+=n;heads+=n*c.size();
            if(c.shape().dependants()>0)parents+=n;
        }
        double seeking=demand.stream().mapToDouble(HousingChoice.Demand::count).sum();
        // The approach ramp measures physical crowding; affordability already has its own migration pull.
        // Counting only paid leases here would freeze an empty founding city's workers out of its vacant homes.
        return new FamilyModel.Room(family,compact,0,seeking,Math.min(homes+housedOwners,legacy.withADoor),arrivalProjection?(arrivalsNeedFamily?1:0):incoming>0?parents/incoming:legacy.withDependants,
                arrivalProjection?1:incoming>0?heads/incoming:legacy.peoplePerHousehold);
    }
    public double price(HousingInventory.Key key) { ClassState c=classes.get(key);return c==null?0:c.ask; }
    /** A posted class ask can change without inventing a lease or a trade. */
    public void setAsk(HousingInventory.Key key,double ask){nonnegative(ask);ClassState c=classes.get(key);
        if(c==null)throw new IllegalArgumentException("Unknown housing quote");c.ask=ask;}
    public double meanPerCapacity(BuildingsTemplate t) {
        HousingRecipe r=t.getHousingRecipe(); if(r==null||t.getCapacity()<=0)return 0;
        double total=0;for(var d:r.mix())total+=d.count()*price(new HousingInventory.Key(t.getId(),d.id()));
        return total/t.getCapacity();
    }
    /** Descriptive pooled compatibility getter; it is never an independently traded quote. */
    public double paidPerCapacity(boolean family){double money=0,weight=0;
        for(var l:leases){ClassState c=classes.get(l.home());if((c.capacity>FamilyModel.STUDIO_MAX_SIZE)==family){money+=l.bill();weight+=l.count()*c.capacity;}}
        if(weight>0)return money/weight;
        for(ClassState c:classes.values())if(c.available&&(c.capacity>FamilyModel.STUDIO_MAX_SIZE)==family){money+=c.ask;weight+=c.capacity;}
        return weight>0?money/weight:0;
    }
    /** Strikes each class's capital at the home's market value and its carry; no second construction timer. */
    private void quote(Game game) {
        var bm=game.getBuildingManager();var em=game.getEconomyManager();var re=game.getSectors().realEstate();
        double totalBasis=0;
        Map<Integer,Double> carry=new HashMap<>();
        // ...and each form's power at the homes' tariff (PW8): the tenant's, kept out of the carry, cleared with the unbuilt quote.
        Map<Integer,Double> power=new HashMap<>();
        Set<HousingInventory.Key> opening=new HashSet<>();
        // RES4: the forms with a structure standing, the ones Parking holds a pool for (Parking.allocate() on the same stock rows).
        Set<Integer> standing=new HashSet<>();
        for(var s:bm.getHousingInventory().stock())if(s.structures()>0)standing.add(s.key().recipe());
        for(BuildingsTemplate t:bm.getTemplates()){
            if(!re.key().equals(t.getSector()))continue;
            // The capital a landlord's gross yield is struck on is the home's market value, the base its repairs and property
            // tax are on (EconomyManager.housingStructureValue(), RES3c): not the door, which charges only the materials beyond
            // the builders' yard, so a dated 1900 block asked a yield on under two thirds of the value its carry was struck on.
            double structure=em.housingStructureValue(t);
            double land=em.housingLandValue(t);
            double full=structure+land;
            // Whole-project utilities and payroll belong here once, alongside the repair/property carry.
            // RES4: a standing form's homes carry (1 - phi) of the project's carry and its parking pool the phi share, so homes
            // plus facility reconcile to the project once; phi is struck on the same structure and land as Parking.month(). An
            // unbuilt form has no pool and no lease income (none imaginary, RES4.md), so its homes carry the whole project and a
            // block let in full at its own quote still clears its hurdle (RES3c, unbuiltQuote()).
            HousingForms.Form f=HousingForms.of(t.getId());
            double phi=f==null||!standing.contains(t.getId())?0:Parking.capital(f,Math.max(0,structure),Math.max(0,land)).phi();
            var parts=em.housingCarryParts(t);
            carry.put(t.getId(),parts.total()*(1-phi));
            power.put(t.getId(),em.tenantsWholeCost()?parts.power():0);
            HousingRecipe r=t.getHousingRecipe();if(r==null)continue;
            for(var d:r.mix()){
                var key=new HousingInventory.Key(t.getId(),d.id());
                ClassState c=classes.get(key);boolean initial=c==null;
                if(initial){c=new ClassState();c.recipe=key.recipe();c.dwelling=key.dwelling();classes.put(key,c);}
                c.capacity=d.capacity();
                c.capital=f==null?full*d.costWeight()/r.costWeight():f.homeCapital(d.id(),Math.max(0,full-land),land);
                boolean known=bm.isTemplateKnown(t);
                if(initial||(!c.available&&known))opening.add(key);
                c.available=known;
            }
        }
        var stock=bm.getHousingInventory().stock();
        Map<HousingInventory.Key,Double> onSite=new HashMap<>();
        for(ClassState c:classes.values()){c.homes=0;c.carry=0;c.power=0;c.bill=0;}
        double lit=em.homesElectrifiedShare();
        for(var s:stock){ClassState c=classes.get(s.key());if(c==null)continue;
            c.homes=bm.getHousingInventory().owned(s.key(),HousingInventory.Owner.REAL_ESTATE);
            onSite.put(s.key(),s.pipeline());
            totalBasis+=(c.homes+s.pipeline())*c.capital;}
        // An unbuilt form is absent from physical stock, but still has a real
        // operating quote. Compare the gross market anchor with actual cost recovery.
        for(BuildingsTemplate t:bm.getTemplates()){
            HousingRecipe recipe=t.getHousingRecipe();if(!re.key().equals(t.getSector())||recipe==null)continue;
            for(var d:recipe.mix()){
                var key=new HousingInventory.Key(t.getId(),d.id());ClassState c=classes.get(key);
                double share=d.costWeight()/recipe.costWeight();
                // Actual titles/sites partition debt once. An unbuilt blueprint
                // cannot inherit another class's loans or promise their rent.
                double debt=totalBasis>0&&c.homes+onSite.getOrDefault(key,0.0)>0?re.carriedInterest()*c.capital/totalBasis:0;
                c.carry=carry.getOrDefault(t.getId(),0.0)*share+debt;
                c.power=power.getOrDefault(t.getId(),0.0)*share;
                c.bill=c.power*lit;
            }
        }
        for(ClassState c:classes.values())if(opening.contains(c.key())){
            double anchor=c.capital*RealEstate.LANDLORD_YIELD/12;
            c.ask=c.homes==0?unbuiltQuote(c,anchor):anchor;
        }
    }
    public HousingChoice.Result clear(Game game,List<HousingChoice.Demand> cells){
        return clear(game,cells,HouseholdBalance.HousingRoute.NONE);
    }
    /** The month's clearing, the households that changed cell taking their doors along the route (carry()). */
    public HousingChoice.Result clear(Game game,List<HousingChoice.Demand> cells,HouseholdBalance.HousingRoute route){
        if(month==game.getMonth())return result;
        leases=carry(leases,route);
        quote(game);
        var inventory=game.getBuildingManager().getHousingInventory();
        demand=List.copyOf(cells);offers=supply(game);
        double source=demand.stream().mapToDouble(HousingChoice.Demand::count).sum();
        hosted=0;arrivalProjection=false;formingFamilies=formingAdults=0;
        List<HousingChoice.Offer> pending=new ArrayList<>();
        for(var s:inventory.stock())if(s.pipeline()>0){var d=s.dwelling();var f=HousingForms.of(s.key().recipe());
            pending.add(new HousingChoice.Offer(s.key(),s.pipeline(),d.capacity(),d.bedrooms(),d.area(),d.quality(),
                    f==null?0:f.garden(),f!=null&&f.stepFree(),price(s.key()),0));}
        pipeline=List.copyOf(pending);
        result=HousingChoice.clear(demand,offers,leases,game.getMonth(),true,sitting(game));
        retainHosted();
        emergencySharing(game,source);
        emergencyDoubling(game,source);
        if(completeNormalFootprints())emergencyDoubling(game,source);
        if(completePaidExcess(game.getMonth()))emergencyDoubling(game,source);
        lodging();
        var housed=result.leases();
        overcrowding(game.getMonth());
        leases=result.leases();month=game.getMonth();
        strikePriceDemand(offers,housed);
        Map<HousingInventory.Key,Double> actual=new LinkedHashMap<>();
        for(var s:inventory.stock())actual.put(s.key(),classes.get(s.key()).occupied);
        inventory.matchClasses(actual);
        return result;
    }
    /** Current physical occupancy and funded whole-door pressure, from the clearing's actual budget profiles. */
    void strikePriceDemand(List<HousingChoice.Offer> pricedOffers){strikePriceDemand(pricedOffers,leases);}
    /** housed: the census line's placements. Who lives past it (overcrowding()) still presses for a door, as it did with none. */
    private void strikePriceDemand(List<HousingChoice.Offer> pricedOffers,List<HousingChoice.Lease> housed){
        for(ClassState c:classes.values()){c.occupied=0;c.demand=0;}
        for(var l:leases){ClassState c=classes.get(l.home());c.occupied+=l.count();c.demand+=l.count();}
        // Emergency shelter does not supply a door of one's own. Occupied physical shares
        // plus the remaining funded demand count each household once, including guests.
        // Send that residual to its best compatible affordable class, never every alternative.
        for(var d:demand){
            // The transfer has pooled both counts and resources into this cell. Its old target budget cannot fund
            // every newly added household; price pressure uses the same current budget the clearing can actually pay.
            final var seeker=d;
            double used=0;
            for(var l:housed)if(l.cell().equals(d.key())){
                used+=l.households();
                var home=pricedOffers.stream().filter(o->o.key().equals(l.home())).findFirst().orElseThrow();
                // Funded doors include a host's donated room. Physical shares would
                // count that donation again even when its guest cannot pay.
                if(HousingChoice.suitable(seeker,home,false)&&HousingChoice.affordable(seeker,home)){
                    double funded=home.rent()>0?l.bill()/home.rent():l.households();
                    classes.get(l.home()).demand+=Math.max(0,l.households()-funded);
                }
            }
            double left=Math.max(0,d.count()-used),best=Double.NEGATIVE_INFINITY;
            if(left<=FamilyModel.packingRounding(d.count()))continue;
            List<HousingChoice.Offer> tied=new ArrayList<>();
            for(var o:pricedOffers)if(HousingChoice.suitable(seeker,o,false)&&HousingChoice.affordable(seeker,o)){
                double score=HousingChoice.score(seeker,o);int order=Double.compare(score,best);
                if(order>0){best=score;tied.clear();}if(order>=0)tied.add(o);
            }
            // Equal preferences have no catalogue-order entitlement. Split the one-count pressure
            // by comparable supply, with one quote unit for a class not built yet.
            double weight=tied.stream().mapToDouble(o->Math.max(1,o.count())).sum();
            for(var o:tied)classes.get(o.key()).demand+=left*Math.max(1,o.count())/weight;
        }
    }
    private record LeaseKey(String cell,HousingInventory.Key home) { }
    /**
     * TENURE FOLLOWS THE PEOPLE (RES3c, 2026-11-25). A lease is a cell's, and a household that changes cell (a child
     * born, a job lost, a pension drawn) would leave its door behind for a stranger and seek a new one with what it
     * has now: a working family of six at a zero budget had no door although it never moved out. So each household
     * that changes cell takes its share of its old cell's leases, as it takes its share of the cell's savings
     * (HouseholdBalance.housingRoute(), the money's own route). Whether it keeps the door is the clearing's: a sitter
     * keeps it within the census line on its arrears, an evictable cell within its budget (HousingChoice).
     */
    static List<HousingChoice.Lease> carry(List<HousingChoice.Lease> leases,HouseholdBalance.HousingRoute route){
        if(route.moved().isEmpty())return leases;
        List<HousingChoice.Lease> out=new ArrayList<>();
        for(var l:leases){var to=route.moved().get(l.cell());double b=route.before().getOrDefault(l.cell(),0.0);
            if(to==null||!(b>0)){out.add(l);continue;}
            double sent=0;
            for(var e:to.entrySet()){double f=Math.min(1-sent,e.getValue()/b);if(!(f>0))continue;sent+=f;
                var q=l.scale(f);out.add(new HousingChoice.Lease(e.getKey(),q.home(),q.count(),q.bill(),q.households(),q.funding()));}
            if(sent<1)out.add(l.scale(1-sent));
        }
        return HousingChoice.coalesce(out);
    }
    /** A lease's households that hold a share of its doors, two to a door; the rest are its lodgers. */
    public static double shares(HousingChoice.Lease l){return Math.min(l.households(),2*l.count());}
    /** Every known class's standing doors at its ask, as the clearing offers them. */
    private List<HousingChoice.Offer> supply(Game game){
        List<HousingChoice.Offer> supply=new ArrayList<>();
        for(var t:game.getBuildingManager().getTemplatesBySector(Sectors.REAL_ESTATE)){
            if(game.foundedUnfitted()&&!t.knownAt(game.getMonth(),game.getResearch()))continue;
            var recipe=t.getHousingRecipe();if(recipe==null)continue;
            for(var d:recipe.mix()){
            var key=new HousingInventory.Key(t.getId(),d.id());ClassState c=classes.get(key);if(c==null)continue;var f=HousingForms.of(t.getId());
            supply.add(new HousingChoice.Offer(key,c.homes,d.capacity(),d.bedrooms(),d.area(),d.quality(),
                    f==null?0:f.garden(),f!=null&&f.stepFree(),c.ask,0));
            }
        }
        return List.copyOf(supply);
    }
    /**
     * TENURE (RES3c, 2026-11-25). Main's rule is Jerus's (2026-09-11): an incumbent keeps its door until it is past
     * EI with its savings gone. A cell that cannot yet be evicted sits on, and its unpaid rent is booked as main books
     * it, the landlord's arrears (the bill stays due; HouseholdBalance counts what it could not fund); only a cell that
     * can be evicted keeps no more than its budget funds, its savings in the budget.
     * WHY: kept on the budget alone, a family on EI lost its door the month its budget fell, and the 1900 city's first
     * crunch month put 13 households with no home where main had none (CreditCrunchCheck 3). An eviction takes months
     * of arrears, and the landlord carries them.
     */
    static Set<String> sitting(Game game){
        Set<String> sitting=new HashSet<>();if(game==null||game.getHouseholdBalance()==null)return sitting;
        for(Household c:game.getHouseholdBalance().cells())if(!c.canBeEvicted()){sitting.add(c.key());sitting.add(c.key()+"#sharing");}
        return sitting;
    }

    /* ----- host places within the census line (RES3c, 2026-11-25) ----- */
    /** The places beside lone host households of one size on one class of home. */
    private record HostKey(HousingInventory.Key home,int size) { }
    /**
     * A lone household on its door leaves the one place beside it, two to a door; a guest takes it only if the pair
     * stays within the door's census line (HousingChoice.PERSONS_PER_ROOM), so the places are kept by the host's size.
     * WHY: kept by class alone, a family of six doubled into a two-bedroom door beside another four, ten in three rooms.
     */
    private static Map<HostKey,Double> hostPlaces(List<HousingChoice.Lease> all,Map<String,Integer> sizes){
        Map<HostKey,Double> places=new TreeMap<>(Comparator.comparing((HostKey k)->k.home().toString()).thenComparingInt(HostKey::size));
        for(var l:all){Integer size=sizes.get(l.cell());double n=Math.max(0,2*l.count()-l.households());
            if(size!=null&&n>FamilyModel.packingRounding(Math.max(2*l.count(),l.households())))places.merge(new HostKey(l.home(),size),n,Double::sum);}
        return places;
    }
    /** Hosts give up the places their guests took: half a door a place, from the leases that gave it pro rata. */
    private static void giveUp(List<HousingChoice.Lease> all,Map<String,Integer> sizes,Map<HostKey,Double> places,Map<HostKey,Double> taken){
        for(int i=0;i<all.size();i++){var l=all.get(i);Integer size=sizes.get(l.cell());if(size==null)continue;
            var key=new HostKey(l.home(),size);double n=taken.getOrDefault(key,0.0);if(!(n>0))continue;
            double room=Math.max(0,2*l.count()-l.households());
            if(room<=FamilyModel.packingRounding(Math.max(2*l.count(),l.households())))continue;
            all.set(i,new HousingChoice.Lease(l.cell(),l.home(),l.count()-n*room/(2*places.get(key)),l.bill(),l.households(),l.funding()));}
    }
    /** A host place as an offer: the home as built, free, open to one the census line still fits beside its host. */
    private static HousingChoice.Offer hostRoom(HousingInventory.Key key,HousingChoice.Offer o,int host,double n){
        return new HousingChoice.Offer(key,n,o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),0,0,o.people()-host);
    }
    private Map<String,Integer> sizes(){Map<String,Integer> sizes=new HashMap<>();for(var d:demand)sizes.put(d.key(),d.size());return sizes;}
    private Map<HousingInventory.Key,HousingChoice.Offer> homes(){Map<HousingInventory.Key,HousingChoice.Offer> homes=new HashMap<>();for(var o:offers)homes.put(o.key(),o);return homes;}

    /** Prior guests keep priority only in the real room funded by this clearing's paying hosts, beside a host the line fits. */
    private void retainHosted(){
        Map<String,HousingChoice.Demand> cells=new HashMap<>();for(var d:demand)cells.put(d.key(),d);
        var homes=homes();var sizes=sizes();
        List<HousingChoice.Lease> all=new ArrayList<>(result.leases());
        Map<String,Double> prior=new HashMap<>(),left=new HashMap<>();
        for(var d:demand){double placed=all.stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();left.put(d.key(),Math.max(0,d.count()-placed));}
        Map<LeaseKey,Double> claims=new LinkedHashMap<>();
        for(var l:leases){var c=classes.get(l.home());var d=cells.get(l.cell());var o=homes.get(l.home());
            if(c==null||d==null||o==null||!HousingChoice.suitable(d,o,true))continue;
            // Only the doubling's guests hold half a door to keep. A lodger has none: it lodges again after the doubling
            // (lodging()), and given this room first it would take the share a guest who can pay needs.
            double guests=Math.min(l.funding().sponsored(),2*Math.max(0,l.count()-l.funding().doors()));
            if(!(guests>0))continue;claims.merge(new LeaseKey(l.cell(),l.home()),guests,Double::sum);prior.merge(l.cell(),guests,Double::sum);
        }
        var places=hostPlaces(all,sizes);
        // A claim asks of the host sizes it fits beside, pro rata to their places; each host size rations its own places.
        Map<LeaseKey,Map<HostKey,Double>> asks=new LinkedHashMap<>();Map<HostKey,Double> asked=new HashMap<>(),taken=new HashMap<>();
        for(var e:claims.entrySet()){var k=e.getKey();double n=e.getValue()*Math.min(1,left.getOrDefault(k.cell(),0.0)/prior.get(k.cell()));
            int guest=cells.get(k.cell()).size(),line=homes.get(k.home()).people();
            Map<HostKey,Double> fits=new LinkedHashMap<>();double room=0;
            for(var p:places.entrySet())if(p.getKey().home().equals(k.home())&&guest+p.getKey().size()<=line){fits.put(p.getKey(),p.getValue());room+=p.getValue();}
            if(!(n>0)||!(room>0))continue;
            Map<HostKey,Double> ask=new LinkedHashMap<>();
            for(var f:fits.entrySet()){double a=n*f.getValue()/room;ask.put(f.getKey(),a);asked.merge(f.getKey(),a,Double::sum);}
            asks.put(k,ask);
        }
        List<HousingChoice.Lease> guests=new ArrayList<>();double extra=0;
        for(var e:asks.entrySet()){double n=0;
            for(var a:e.getValue().entrySet()){double got=a.getValue()*Math.min(1,places.get(a.getKey())/asked.get(a.getKey()));n+=got;taken.merge(a.getKey(),got,Double::sum);}
            if(!(n>0))continue;
            guests.add(new HousingChoice.Lease(e.getKey().cell(),e.getKey().home(),n/2,0,n,new HousingChoice.Funding(0,0,n)));extra+=n;}
        giveUp(all,sizes,places,taken);
        all.addAll(guests);hosted+=extra;
        result=HousingChoice.summarize(demand,offers,bounded(all),result.kept(),result.suitable(),result.crowded()+extra,Map.of());
    }

    /**
     * LODGING (RES3c, 2026-11-25). Who funds no share of any standing home boards with the housed, beyond two to a
     * share and up to the census line (HousingChoice.PERSONS_PER_ROOM), the hosts carrying its share: no bill, no new
     * money, no payer added, and the doors occupied stay the doors occupied. The market keeps no single door's count,
     * so a class's people are taken as spread evenly over its occupied doors: a lodger boards only where they keep room
     * for it, and the class's people never pass the line.
     *
     * WHY: the doubling places a guest two to a share and no further, so a household past its EI with its savings
     * gone was left with no home at all: on the 1900 city one EI cohort's expiry left 252 households with no door in
     * a month (m253) beside family doors with people's room to spare. 1900's unemployed doubled up and took lodging:
     * a fifth to a third of urban households took boarders (Modell and Hareven 1973, "Urbanization and the Malleable
     * Household"), and relief was negligible, so nobody new pays for it. Who can fund a share is no lodger here:
     * overcrowding() places it past the line at its ask, or boards it with a housed family when no door stands (call A
     * over R1g's "waits for the building", the orchestrator's call of 2026-11-26).
     */
    private void lodging(){
        Map<String,HousingChoice.Demand> cells=new HashMap<>();for(var d:demand)cells.put(d.key(),d);
        var homes=homes();
        Map<LeaseKey,HousingChoice.Lease> all=new LinkedHashMap<>();
        Map<String,Double> placed=new HashMap<>();Map<HousingInventory.Key,Double> room=new HashMap<>(),doors=new HashMap<>();
        for(var l:result.leases()){
            all.merge(new LeaseKey(l.cell(),l.home()),l,HousingChoice.Lease::plus);placed.merge(l.cell(),l.households(),Double::sum);
            var d=cells.get(l.cell());var o=homes.get(l.home());
            if(d!=null&&o!=null){room.merge(l.home(),o.people()*l.count()-d.size()*l.households(),Double::sum);doors.merge(l.home(),l.count(),Double::sum);}
        }
        double extra=0;
        for(var d:demand){
            double need=d.count()-placed.getOrDefault(d.key(),0.0);
            if(need<=FamilyModel.packingRounding(d.count())||paysAShare(d))continue;
            var boards=offers.stream().filter(o->HousingChoice.suitable(d,o,true)&&room.getOrDefault(o.key(),0.0)>0)
                    .sorted(Comparator.comparingDouble(o->-HousingChoice.score(d,o))).toList();
            for(var o:boards){
                double r=room.get(o.key());if(d.size()>r/doors.get(o.key()))continue;
                double n=Math.min(need,r/d.size());if(!(n>0))continue;
                all.merge(new LeaseKey(d.key(),o.key()),new HousingChoice.Lease(d.key(),o.key(),0,0,n,new HousingChoice.Funding(0,0,n)),HousingChoice.Lease::plus);
                room.merge(o.key(),-n*d.size(),Double::sum);need-=n;extra+=n;
                if(need<=FamilyModel.packingRounding(d.count()))break;
            }
        }
        if(!(extra>0))return;
        hosted+=extra;
        Map<String,Double> oldBudgets=new HashMap<>();for(var shift:sharing)oldBudgets.put(shift.target(),shift.targetBudget());
        result=HousingChoice.summarize(demand,offers,new ArrayList<>(all.values()),result.kept(),result.suitable(),result.crowded()+extra,oldBudgets);
    }
    /** Whether a cell's budget funds half a share it fits of a home that stands: who does is not lodged by lodging(); it
     *  takes a door or share past the line at its ask, and boards only where none stands (overcrowding()). */
    private boolean paysAShare(HousingChoice.Demand d){
        for(var o:offers)if(o.count()>0&&HousingChoice.halves(d,o)&&(o.rent()+o.recurring())/2<=d.budget())return true;
        return false;
    }

    /**
     * OVERCROWDED (RES3c, 2026-11-25). A household the census line leaves with no door lives past the line, never
     * doorless: the censuses of 1891 and 1901 counted 7.04 million families in 6.26 million houses in England and Wales,
     * and called more than two persons a room overcrowded, not homeless (the orchestrator's call A). It takes the nearest
     * door or share past the line, by the placement's own score (HousingChoice.clear() on offers with the line lifted,
     * every other test kept): a door still standing at its ask, then half of one at half of it, for one whose budget
     * funds it; one whose budget funds neither, or finds neither standing, lodges with the housed as lodging() does, no
     * bill and no new money, a household beside each occupied door a round. It is the last pass: every placement the
     * line has room for is settled before it; who can fund a share it fits takes a door or share past the line at its
     * ask like anyone, and finding no door standing boards with a housed family (boarders()), as a fifth to a third of
     * urban households took boarders about 1900 (Modell and Hareven 1973), paying its hosts board, booked on both
     * sides by strikeBoard(); no landlord is paid and no class is billed for it. retainAndClear() keeps a door within
     * the line only, so it runs again at each clearing. Who it houses is counted by the census's own line on the door it
     * lives on (REV-RES3b P1-4): past two persons a room overcrowded (overcrowded()), within it not (withinTheLine()),
     * both saved with the state; either still seeks a door of its own (roomLeft()) and still presses the rent as when it
     * had none (strikePriceDemand()). Nothing it decides is taken before all of it is (holdToStock(), REV-RES3b P1-3).
     *
     * WHY: with every door full and the ground gone, the line left HousingDoorCheck's town (AUTO2 seed 12) 47.986
     * households with no door at m888, every one a family of six with no door the line fits beside another, and with
     * the room mend 114.574 at m897: the line had become a law of homelessness the censuses never counted. And a
     * household that could pay was kept from the paid rounds too (RES3c, 2026-11-26): at AUTO2 seed 0's m1950 on the
     * gate box (5.71 million people, 92,939 arriving) 20.728 well-paid families of six with four children - 3.97
     * professional, 5.13 senior professional and 11.62 elite households, budgets 5.4 to 44.2 - had no door within the
     * line and waited with no door at all while the town stood with room for a million households, the ensemble's one
     * finding (LongPlaytest's "households with no home"). Every family door was full, so the paid rounds alone left them
     * waiting (R1g's rule, "who can fund a share and finds none waits for the building"); boarding them, the same seed
     * ran to m2400 with no finding and every audit exact (7.95 million people against 8.27 million, inflation 2.59%
     * against 2.58% a year), and the orchestrator's call put call A over R1g for payers.
     */
    private void overcrowding(int now){
        overcrowded=Map.of();withinTheLine=Map.of();boarding=Map.of();owed=List.of();pastTheStock=0;
        List<HousingChoice.Lease> all=new ArrayList<>(result.leases());
        Map<String,Double> placed=new HashMap<>();for(var l:all)placed.merge(l.cell(),l.households(),Double::sum);
        List<HousingChoice.Demand> left=new ArrayList<>();
        for(var d:demand){double n=d.count()-placed.getOrDefault(d.key(),0.0);
            if(n>FamilyModel.packingRounding(d.count()))left.add(with(d,n,d.budget()));}
        // A residue within the whole match's packing resolution is nobody (summarize()): it is housed past no line.
        double source=demand.stream().mapToDouble(HousingChoice.Demand::count).sum();
        if(left.isEmpty()||left.stream().mapToDouble(HousingChoice.Demand::count).sum()<=FamilyModel.packingRounding(source))return;
        Map<HousingInventory.Key,Double> occupied=new HashMap<>();for(var l:all)occupied.merge(l.home(),l.count(),Double::sum);
        Map<String,Double> crowded=new LinkedHashMap<>(),within=new LinkedHashMap<>();double extra=0,lodged=0;
        var homes=homes();var sizes=sizes();
        // A door still standing at its ask, then half of one at half of it: share households of the cell to a door, past
        // the census line if their persons are more than two a room (HousingChoice.line()).
        for(int share=1;share<=2&&!left.isEmpty();share++){
            List<HousingChoice.Offer> vacant=new ArrayList<>();
            for(var o:offers){double n=Math.max(0,o.count()-occupied.getOrDefault(o.key(),0.0));if(n>0)vacant.add(pastTheLine(o,share*n,share));}
            if(vacant.isEmpty())break;
            var taken=HousingChoice.clear(left,vacant,List.of(),now).leases();
            for(var l:taken){double n=l.count(),doors=n/share;
                all.add(share==1?l:new HousingChoice.Lease(l.cell(),l.home(),doors,l.bill(),n,new HousingChoice.Funding(0,n,0)));
                var o=homes.get(l.home());boolean past=o==null||share*sizes.getOrDefault(l.cell(),0)>HousingChoice.line(o.bedrooms());
                occupied.merge(l.home(),doors,Double::sum);(past?crowded:within).merge(l.cell(),n,Double::sum);extra+=n;}
            left=remaining(left,taken);
        }
        // Who pays for neither lodges, and who could pay but found no door boards: a household beside each occupied door a
        // round, nearest first, no landlord's bill; the boarder owes its hosts board, half the door's ask a household up to
        // its budget, billed with the rents by strikeBoard(). The census's line is read on the door it lives on (REV-RES3b P1-4): the
        // door's people, the incumbents' a door and the lodgers' before it spread a household to a door a round, and its own.
        Map<String,Boolean> pays=new HashMap<>();Map<String,Double> budgets=new HashMap<>();
        for(var d:left){pays.put(d.key(),paysAShare(d));budgets.put(d.key(),d.budget());}
        Map<HousingInventory.Key,Double> people=new HashMap<>(),lodgedOn=new HashMap<>(),lodgedPeople=new HashMap<>();
        for(var l:all)people.merge(l.home(),l.households()*sizes.getOrDefault(l.cell(),0),Double::sum);
        Map<String,Double> boards=new LinkedHashMap<>();List<Board> dues=new ArrayList<>();
        while(!left.isEmpty()){
            List<HousingChoice.Offer> doors=new ArrayList<>();
            for(var o:offers){double n=occupied.getOrDefault(o.key(),0.0);if(n>0)doors.add(pastTheLine(o,n,0));}
            var taken=doors.isEmpty()?List.<HousingChoice.Lease>of():HousingChoice.clear(left,doors,List.of(),now).leases();
            double round=0,before=left.stream().mapToDouble(HousingChoice.Demand::count).sum();
            for(var l:taken){double n=l.count();var h=l.home();var o=homes.get(h);int size=sizes.getOrDefault(l.cell(),0);
                double on=occupied.getOrDefault(h,0.0),lodgers=lodgedOn.getOrDefault(h,0.0),layer=on>0?Math.floor(lodgers/on+1e-9):0;
                double persons=(on>0?people.getOrDefault(h,0.0)/on:0)+(layer>0?layer*lodgedPeople.getOrDefault(h,0.0)/lodgers:0)+size;
                boolean past=o==null||persons>HousingChoice.line(o.bedrooms());
                all.add(new HousingChoice.Lease(l.cell(),h,0,0,n,new HousingChoice.Funding(0,0,n)));(past?crowded:within).merge(l.cell(),n,Double::sum);round+=n;
                lodgedOn.merge(h,n,Double::sum);lodgedPeople.merge(h,n*size,Double::sum);
                if(pays.getOrDefault(l.cell(),false)){boards.merge(l.cell(),n,Double::sum);
                    if(o!=null)dues.add(new Board(l.cell(),h,n*Math.min((o.rent()+o.recurring())/2,budgets.getOrDefault(l.cell(),0.0))));}}
            if(!(round>FamilyModel.packingRounding(before)))break;
            extra+=round;lodged+=round;left=remaining(left,taken);
        }
        if(!(extra>0))return;
        Map<LeaseKey,HousingChoice.Lease> merged=new LinkedHashMap<>();
        for(var l:all)merged.merge(new LeaseKey(l.cell(),l.home()),l,HousingChoice.Lease::plus);
        // Each home's doors summed in summarize()'s order and held to the homes standing, as bounded() holds the other passes: a vacancy
        // read as stock less a floating sum, taken whole, can pass the stock by an ulp (D90 1,988.0000000000002 of 1,988, RES3c 2026-11-25,
        // which the inventory's match refused mid-month). The lodgers and the households stay; only the door-equivalents and their bill trim.
        // Who the trim takes off a door lodges on it, as lodging()'s do: its contract sponsored, no bill, counted hosted and crowded. The
        // paid contracts scaled with the households kept fell short of them (RES3c, 2026-11-26): at AUTO2 seed 6's m568 a lease of 2.73e-12
        // households of D90, 1.82e-12 of a door left of 5,160, was short 9.1e-13 against its own resolution of 2.7e-24, threw "Invalid
        // lease" partway through the month, and the audit found the month's money, food and utilities unbooked (M1: 105 months in 80 runs).
        var held=holdToStock(merged.values(),offers);
        Map<String,Double> oldBudgets=new HashMap<>();for(var shift:sharing)oldBudgets.put(shift.target(),shift.targetBudget());
        var cleared=HousingChoice.summarize(demand,offers,held.leases(),result.kept(),result.suitable(),result.crowded()+extra+held.trimmed(),oldBudgets);
        // Decided: only now does the market take any of it (REV-RES3b P1-3), so nothing above can leave the month part-applied.
        hosted+=lodged+held.trimmed();pastTheStock=held.past();result=cleared;
        overcrowded=Collections.unmodifiableMap(crowded);withinTheLine=Collections.unmodifiableMap(within);
        boarding=Collections.unmodifiableMap(boards);owed=List.copyOf(dues);
    }
    /** The leases held to the homes standing, the households the trim took off a door, and its most past the resolution. */
    record Held(List<HousingChoice.Lease> leases,double trimmed,double past){}
    /**
     * Each home's doors summed in the order given and held to the homes standing: who the trim takes off a door lodges on it,
     * its contract sponsored, no bill (the households and their funding kept, so the lease is valid by construction). A
     * trim within the packing resolution is a floating sum's ulp; past it, a pass placed doors no house has, held to the
     * stock all the same and reported (past, LongPlaytest's finding) rather than thrown partway through the month, where
     * Game's catch could not take back what the month had already moved (REV-RES3b P1-3; the throw at AUTO2 seed 6's m568).
     */
    static Held holdToStock(java.util.Collection<HousingChoice.Lease> leases,List<HousingChoice.Offer> offers){
        Map<HousingInventory.Key,Double> limits=new HashMap<>(),used=new HashMap<>();for(var o:offers)limits.put(o.key(),o.count());
        List<HousingChoice.Lease> held=new ArrayList<>();double trimmed=0,past=0;
        for(var l:leases){double before=used.getOrDefault(l.home(),0.0),limit=limits.getOrDefault(l.home(),0.0),n=l.count();
            if(before+n>limit){double fit=Math.max(0,limit-before);while(fit>0&&before+fit>limit)fit=Math.nextDown(fit);
                past=Math.max(past,n-fit-FamilyModel.packingRounding(limit));
                double f=fit/n;var fu=l.funding();
                double full=fu.full()*f,half=fu.half()*f,off=(fu.full()-full)+(fu.half()-half);trimmed+=off;
                l=new HousingChoice.Lease(l.cell(),l.home(),fit,l.bill()*f,l.households(),new HousingChoice.Funding(full,half,fu.sponsored()+off));}
            used.put(l.home(),before+l.count());held.add(l);}
        return new Held(held,trimmed,Math.max(0,past));
    }
    /** The household cell a lease's cell belongs to (a sharing or pool key carries its cell's before the '#', as rentFor() reads). */
    private static String owner(String cell){int i=cell.indexOf('#');return i<0?cell:cell.substring(0,i);}
    /**
     * The board (REV-RES3b P1-1): each boarding cell pays the cells housed on the doors of the home it boards in, by their
     * doors, what overcrowding() set it owing, half the door's ask a household up to its budget, as boarders paid their
     * hosts about 1900 (Modell and Hareven 1973). It goes the rents' own way (REV-RES3b on 0925f4661: settled on a path
     * of its own, out of the opening savings, a wage-funded boarder paid nothing its budget funded and what went unpaid
     * was erased). Struck here, at the next month's household settlement once the stock has followed the people, on the
     * census the clearing struck the leases on (HouseholdBalance.housingCensusCells(), REV-RES3b on 19fcb37f0), and
     * then billed as a rent is: a boarder's board is the second part of its rent line (HouseholdBalance.advanceMonth()),
     * paid out of the month's income first and then as the household's other bills are, what it cannot fund its
     * unfunded, with the eviction, default and write-off a rent's shortfall has; its host is its landlord, credited the
     * board in full as the month's income, as the landlord books a rent in full at the clearing. A boarder's cell with
     * no household left to bill is a departure, the rents' rule: its hosts were credited and no household was charged,
     * the rents' own line on the households' identity (getUnsettledRent()). A home with no host household left is owed
     * nothing and its boarders are billed none (boardUnhosted()). No class is billed; the boarder's lease stays
     * sponsored. Struck once: what was owed is then cleared, and what was billed and credited is saved, so the load
     * path re-plans on the settled month's rent lines and incomes (boardStruck()).
     */
    HouseholdBalance.BoardStrike strikeBoard(HouseholdBalance balance){
        boardPaid=Map.of();boardReceived=Map.of();boardUnsettled=0;boardUnhosted=0;
        if(owed.isEmpty())return HouseholdBalance.BoardStrike.NONE;
        Map<HousingInventory.Key,Map<String,Double>> hosts=new HashMap<>();
        for(var l:leases)if(l.count()>0){var c=balance.cellByKey(owner(l.cell()));
            if(c!=null&&c.households>0)hosts.computeIfAbsent(l.home(),k->new LinkedHashMap<>()).merge(c.key(),l.count(),Double::sum);}
        Map<String,Double> paid=new LinkedHashMap<>(),received=new LinkedHashMap<>();
        double unsettled=0,unhosted=0;
        for(var b:owed){if(!(b.due()>0)||!Double.isFinite(b.due()))continue;
            var on=hosts.get(b.home());
            if(on==null){unhosted+=b.due();continue;}
            double doors=0;for(double v:on.values())doors+=v;
            for(var h:on.entrySet())received.merge(h.getKey(),b.due()*h.getValue()/doors,Double::sum);
            var c=balance.cellByKey(owner(b.cell()));
            if(c!=null&&c.households>0)paid.merge(c.key(),b.due(),Double::sum);else unsettled+=b.due();}
        owed=List.of();
        boardPaid=Collections.unmodifiableMap(paid);boardReceived=Collections.unmodifiableMap(received);
        boardUnsettled=unsettled;boardUnhosted=unhosted;
        return boardStruck();
    }
    /** A class's doors offered past the census line, at its ask over share (0: a lodger's, no bill), every other test kept. */
    private static HousingChoice.Offer pastTheLine(HousingChoice.Offer o,double n,int share){
        return new HousingChoice.Offer(o.key(),n,o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),
                share>0?o.rent()/share:0,share>0?o.recurring()/share:0,Integer.MAX_VALUE);
    }
    /** What a pass left of its households. */
    private static List<HousingChoice.Demand> remaining(List<HousingChoice.Demand> left,List<HousingChoice.Lease> taken){
        Map<String,Double> got=new HashMap<>();for(var l:taken)got.merge(l.cell(),l.households(),Double::sum);
        List<HousingChoice.Demand> rest=new ArrayList<>();
        for(var d:left){double n=d.count()-got.getOrDefault(d.key(),0.0);if(n>FamilyModel.packingRounding(d.count()))rest.add(with(d,n,d.budget()));}
        return rest;
    }

    /** A doubling node: a home's places beside one host size, or (host null) its vacant doors' paid halves. */
    private record EmergencyRoom(HousingChoice.Offer home,HostKey host) { }
    /** Stable flow-node identity: an unrelated room must not renumber a real home's monthly tie key. Zero is a paid half. */
    private static HousingInventory.Key emergencyKey(HousingChoice.Offer home,int host){
        return new HousingInventory.Key(-1-home.key().recipe(),home.key().dwelling()+"#room:"+host);
    }
    /** Guests and hosts retain separate household counts while sharing one actual door and rent bill. */
    private void emergencyDoubling(Game game,double source){
        List<HousingChoice.Lease> all=new ArrayList<>(result.leases());double extra=0;
        // Each group keeps the book's encounter order for the compensated stream sums.
        Map<String,List<HousingChoice.Lease>> byCell=new HashMap<>();
        Map<HousingInventory.Key,List<HousingChoice.Lease>> byHome=new HashMap<>();
        for(var l:all){
            byCell.computeIfAbsent(l.cell(),key->new ArrayList<>()).add(l);
            byHome.computeIfAbsent(l.home(),key->new ArrayList<>()).add(l);
        }
        List<HousingChoice.Demand> without=new ArrayList<>();
        for(var d:demand){
            var current=byCell.get(d.key());
            double used=current==null?0.0:current.stream().mapToDouble(HousingChoice.Lease::households).sum();
            // A later doubling may see a cell made by a prior subtraction; its source is still the month's census.
            double n=Math.max(0,d.count()-used);if(n>FamilyModel.packingRounding(source))without.add(with(d,n,d.budget()));}
        // Match free host places and paid vacant shares together. Otherwise a guest
        // who can fund a vacant share can strand a poor guest in the free-host pass.
        // Same-kind five-adult groups were formed in emergencySharing; these guests
        // keep their existing household cells. Negative keys are local flow nodes,
        // translated back to their actual comparable classes before any lease is kept.
        List<HousingChoice.Offer> rooms=new ArrayList<>();
        Map<HousingInventory.Key,EmergencyRoom> nodes=new HashMap<>();
        // Host places are kept by the host's size and a vacant door's halves at half its line, so no pair passes it.
        var sizes=sizes();var homes=homes();var places=hostPlaces(all,sizes);
        for(var p:places.entrySet()){var o=homes.get(p.getKey().home());
            if(p.getValue()<=FamilyModel.packingRounding(source)||o==null||o.people()-p.getKey().size()<1)continue;
            var key=emergencyKey(o,p.getKey().size());
            rooms.add(hostRoom(key,o,p.getKey().size(),p.getValue()));nodes.put(key,new EmergencyRoom(o,p.getKey()));}
        for(var o:offers){
            var current=byHome.get(o.key());
            double occupied=current==null?0.0:current.stream().mapToDouble(HousingChoice.Lease::count).sum();
            // A rounding vacancy is no paid offer: even a dust node would regroup all the free guests by budget.
            double n=2*Math.max(0,o.count()-occupied);if(!(n>FamilyModel.packingRounding(2*o.count())))continue;
            var key=emergencyKey(o,0);
            rooms.add(new HousingChoice.Offer(key,n,o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),o.rent()/2,o.recurring()/2,o.people()/2));
            nodes.put(key,new EmergencyRoom(o,null));
        }
        var guests=HousingChoice.clear(without,rooms,List.of(),game.getMonth());
        Map<HostKey,Double> takenHosts=new HashMap<>();
        for(var l:guests.leases()){var node=nodes.get(l.home());if(node.host()!=null)takenHosts.merge(node.host(),l.count(),Double::sum);}
        giveUp(all,sizes,places,takenHosts);
        for(var l:guests.leases()){
            var node=nodes.get(l.home());double n=l.count();boolean host=node.host()!=null;
            all.add(new HousingChoice.Lease(l.cell(),node.home().key(),n/2,l.bill(),n,new HousingChoice.Funding(0,host?0:n,host?n:0)));extra+=n;
        }
        hosted+=takenHosts.values().stream().mapToDouble(Double::doubleValue).sum();
        Map<LeaseKey,HousingChoice.Lease> merged=new LinkedHashMap<>();
        for(var l:all){var key=new LeaseKey(l.cell(),l.home());var previous=merged.get(key);
            merged.put(key,previous==null?l:previous.plus(l));}
        all=bounded(new ArrayList<>(merged.values()));
        Map<String,Double> oldBudgets=new HashMap<>();for(var shift:sharing)oldBudgets.put(shift.target(),shift.targetBudget());
        result=HousingChoice.summarize(demand,offers,all,result.kept(),result.suitable(),result.crowded()+extra,oldBudgets);
    }
    /** Same-class normal space follows all movers; only actual paid-half contracts can expand. */
    private boolean completeNormalFootprints(){
        List<HousingChoice.Lease> before=result.leases(),all=new ArrayList<>(before);
        Map<String,HousingChoice.Demand> cells=new HashMap<>();for(var d:demand)cells.put(d.key(),d);
        Map<HousingInventory.Key,HousingChoice.Offer> homes=new HashMap<>();for(var o:offers)homes.put(o.key(),o);
        Map<HousingInventory.Key,Double> used=new HashMap<>(),wanted=new HashMap<>();
        double[] need=new double[before.size()];
        for(int i=0;i<before.size();i++){
            var l=before.get(i);used.merge(l.home(),l.count(),Double::sum);
            var d=cells.get(l.cell());var o=homes.get(l.home());
            if(d==null||o==null||!(l.bill()>0)||!(o.rent()>0)||!HousingChoice.suitable(d,o,false)||!HousingChoice.affordable(d,o))continue;
            double n=l.funding().half()/2;
            if(n<=FamilyModel.packingRounding(l.households()))continue;
            need[i]=n;wanted.merge(l.home(),n,Double::sum);
        }
        double expanded=0;
        for(int i=0;i<before.size();i++)if(need[i]>0){
            var l=before.get(i);var o=homes.get(l.home());
            double free=Math.max(0,o.count()-used.get(l.home()));
            double n=Math.min(l.households(),l.count()+need[i]*Math.min(1,free/wanted.get(l.home())));
            while(n>l.count()&&(n-l.count()>need[i]||l.bill()+(n-l.count())*o.rent()>l.households()*o.rent()))n=Math.nextDown(n);
            if(!(n>l.count()))continue;
            for(;;){
                double bill=l.bill()+(n-l.count())*o.rent();
                double converted=2*(n-l.count());var f=l.funding();
                all.set(i,new HousingChoice.Lease(l.cell(),l.home(),n,bill,l.households(),new HousingChoice.Funding(f.full()+converted,Math.max(0,f.half()-converted),f.sponsored())));
                double total=0;for(var q:all)if(q.home().equals(l.home()))total+=q.count();
                if(total<=o.count())break;
                double excess=total-o.count();
                if(excess>FamilyModel.packingRounding(total))throw new IllegalStateException("Normal completion exceeds current homes");
                n=Math.max(l.count(),Math.nextDown(n-excess));
            }
            expanded+=n-l.count();
        }
        if(!(expanded>0))return false;
        double crowded=stillCrowded(result.crowded(),expanded,hosted,"Normal completion");
        Map<String,Double> oldBudgets=new HashMap<>();for(var shift:sharing)oldBudgets.put(shift.target(),shift.targetBudget());
        result=HousingChoice.summarize(demand,offers,all,result.kept(),result.suitable()+expanded,crowded,oldBudgets);
        return true;
    }


    /**
     * The households crowded still, once `moved` of them have a whole door: the crowded less the moved, never less than the hosted (guests pay no half and stay with
     * their hosts). Both totals are sums of the same leases' shares in different orders, so where every paid half moves their difference can stand a rounding under
     * the hosted (KeptCheck's city on HO1's path stopped its month at one). A lease itself gives up no more than its own paid halves and keeps its guests to the bit.
     * The rounding is of the totals' size, what they were summed at; past it a guest, or somebody in no crowd, was moved, and the month stops (HO1, 2026-12-01).
     */
    static double stillCrowded(double crowded,double moved,double hosted,String pass){
        double left=crowded-moved;
        if(hosted-left>FamilyModel.packingRounding(crowded))
            throw new IllegalStateException(pass+" erases emergency provenance: crowded "+crowded+", moved "+moved+", hosted "+hosted);
        return hosted-left>FamilyModel.packingRounding(hosted)?hosted:Math.max(0,left);
    }

    private record Pool(Household source,HousingChoice.Demand original,HousingChoice.Demand target) { }
    /** New normal contracts follow every mover and same-class completion, without releasing old claims. */
    private boolean completePaidExcess(int currentMonth){
        var completed=HousingChoice.completePaidExcess(demand,offers,result.leases(),currentMonth);
        if(!(completed.moved()>0))return false;
        double crowded=stillCrowded(result.crowded(),completed.moved(),hosted,"Paid excess");
        Map<String,Double> oldBudgets=new HashMap<>();for(var shift:sharing)oldBudgets.put(shift.target(),shift.targetBudget());
        result=HousingChoice.summarize(demand,offers,completed.leases(),result.kept(),result.suitable()+completed.moved(),crowded,oldBudgets);
        return true;
    }
    private static HousingChoice.Demand with(HousingChoice.Demand d,double count,double budget){
        return new HousingChoice.Demand(d.key(),count,d.size(),d.children(),d.retired(),d.tier(),d.young(),budget);
    }
    /** Accept only actually placed groups, before their leases can fund host room or consume a host's share. */
    private static List<HousingChoice.Lease> acceptSharing(Game game,List<HousingChoice.Lease> placed,Map<String,Pool> pools,Map<String,Double> accepted){
        Map<String,Double> factors=new HashMap<>();
        for(var entry:pools.entrySet()){
            String key=entry.getKey();double q=placed.stream().filter(l->l.cell().equals(key)).mapToDouble(HousingChoice.Lease::households).sum();
            // q is allocated flow, not a new subtraction residue: its input already passed the source bound.
            if(!(q>0))continue;double actual=game.getFamilies().shareForTypedHousing(entry.getValue().source(),q);
            if(!(actual>0))continue;accepted.merge(key,actual,Double::sum);factors.put(key,actual/q);
        }
        List<HousingChoice.Lease> out=new ArrayList<>();
        for(var l:placed){Double factor=factors.get(l.cell());if(factor!=null)out.add(l.scale(factor));}
        return out;
    }
    /** Normal placements and their valid incumbents are settled before this emergency phase. */
    private void emergencySharing(Game game,double source){
        Map<String,HousingChoice.Demand> cells=new LinkedHashMap<>();for(var d:demand)cells.put(d.key(),d);
        Map<String,Pool> pools=new LinkedHashMap<>();List<HousingChoice.Demand> proposed=new ArrayList<>();
        for(Household c:game.getHouseholdBalance().cells()){
            var d=cells.get(c.key());if(d==null)continue;
            boolean working=c instanceof WorkingHousehold w&&w.shape()==FamilyStructure.SINGLE_ADULT;
            if(!working&&!(c instanceof StudentHousehold)&&!(c instanceof UnemployedHousehold))continue;
            double used=result.leases().stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            double groups=Math.min(Math.max(0,d.count()-used),d.count()*FamilyModel.MAX_SHARING)/5;
            // Groups are fifths of the census's singles, not a newly exact source made out of its residue.
            if(!(groups>FamilyModel.packingRounding(source/5)))continue;String target;int size,children;boolean young=d.young();
            if(c instanceof WorkingHousehold w){target=game.getHouseholdBalance().cell(FamilyStructure.SHARED_ADULTS,w.tier(),w.stage()).key();size=5;children=0;}
            else {target=c.key()+"#sharing";size=5*d.size();children=5*d.children();}
            var next=new HousingChoice.Demand(target,0,size,children,false,d.tier(),young,d.budget()*5);
            String key=c.key()+"#pool";pools.put(key,new Pool(c,d,next));
            proposed.add(new HousingChoice.Demand(key,groups,size,children,false,d.tier(),young,d.budget()*5));
        }
        Map<HousingInventory.Key,Double> used=new HashMap<>();for(var l:result.leases())used.merge(l.home(),l.count(),Double::sum);
        List<HousingChoice.Offer> free=new ArrayList<>();
        for(var o:offers){double n=Math.max(0,o.count()-used.getOrDefault(o.key(),0.0));
            if(n>FamilyModel.packingRounding(o.count()))free.add(new HousingChoice.Offer(o.key(),n,o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),o.rent(),o.recurring()));}
        var placed=HousingChoice.clear(proposed,free,List.of(),game.getMonth());
        Map<String,Double> accepted=new HashMap<>();
        var normalLeases=acceptSharing(game,placed.leases(),pools,accepted);
        // Only accepted normal groups can host another pool; later sponsored acceptance never rescales these hosts.
        List<HousingChoice.Lease> all=new ArrayList<>(result.leases());all.addAll(normalLeases);
        List<HousingChoice.Demand> missing=new ArrayList<>();
        for(var d:proposed){double n=d.count()-normalLeases.stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            if(n>FamilyModel.packingRounding(source/5))missing.add(with(d,n,d.budget()));}
        // Host places by the host's size: a group shelters only beside a host the census line still fits.
        var sizes=sizes();for(var d:proposed)sizes.put(d.key(),d.size());var homes=homes();var places=hostPlaces(all,sizes);
        List<HousingChoice.Offer> hosts=new ArrayList<>();Map<HousingInventory.Key,HostKey> nodes=new HashMap<>();
        for(var p:places.entrySet()){var o=homes.get(p.getKey().home());
            if(p.getValue()<=FamilyModel.packingRounding(source/5)||o==null||o.people()-p.getKey().size()<1)continue;
            var key=emergencyKey(o,p.getKey().size());hosts.add(hostRoom(key,o,p.getKey().size(),p.getValue()));nodes.put(key,p.getKey());}
        // Child families cannot use compact host rooms. Keep their actual remaining
        // compatible slots before adult groups' softer preference for family space.
        Set<String> pooled=new HashSet<>();for(var p:pools.values())pooled.add(p.original().key());
        double waitingChildren=0;int smallest=Integer.MAX_VALUE;
        for(var d:demand)if(d.children()>0&&!pooled.contains(d.key())){
            double taken=all.stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            double n=Math.max(0,d.count()-taken);if(n<=FamilyModel.packingRounding(source))continue;
            waitingChildren+=n;smallest=Math.min(smallest,d.size());
        }
        // Only a family place a waiting child family fits within the census line is kept for it.
        final int fits=smallest;
        java.util.function.Predicate<HousingChoice.Offer> forFamilies=o->o.capacity()>FamilyModel.STUDIO_MAX_SIZE&&o.people()>=fits;
        double familyHosts=hosts.stream().filter(forFamilies).mapToDouble(HousingChoice.Offer::count).sum();
        double reserved=Math.min(familyHosts,waitingChildren);
        if(reserved>0)for(int i=0;i<hosts.size();i++){var o=hosts.get(i);if(forFamilies.test(o))
            hosts.set(i,new HousingChoice.Offer(o.key(),o.count()*(1-reserved/familyHosts),o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),0,0,o.people()));}
        var sheltered=HousingChoice.clear(missing,hosts,List.of(),game.getMonth());
        var guestLeases=acceptSharing(game,sheltered.leases(),pools,accepted);
        Map<HostKey,Double> taken=new HashMap<>();
        for(var l:guestLeases)taken.merge(nodes.get(l.home()),l.households(),Double::sum);
        giveUp(all,sizes,places,taken);
        for(var l:guestLeases){double n=l.households();all.add(new HousingChoice.Lease(l.cell(),nodes.get(l.home()).home(),n/2,0,n,new HousingChoice.Funding(0,0,n)));hosted+=n;}
        all=bounded(all);
        List<Sharing> transfers=new ArrayList<>();Map<String,Double> oldBudgets=new HashMap<>();
        double normal=result.suitable(),crowded=result.crowded();
        for(var entry:pools.entrySet()){
            String key=entry.getKey();Pool pool=entry.getValue();
            double actual=accepted.getOrDefault(key,0.0);if(!(actual>0))continue;
            var from=cells.get(pool.original().key());var before=cells.getOrDefault(pool.target().key(),pool.target());
            transfers.add(new Sharing(from.key(),before.key(),actual,from.count(),before.count(),from.budget(),before.budget()));
            double count=before.count()+actual;
            cells.put(from.key(),with(from,Math.max(0,from.count()-5*actual),from.budget()));
            cells.put(before.key(),with(before,count,(before.budget()*before.count()+5*from.budget()*actual)/count));
            oldBudgets.put(before.key(),before.budget());
            for(int i=0;i<all.size();i++){var l=all.get(i);if(!l.cell().equals(key))continue;
                double n=l.households();var o=offers.stream().filter(a->a.key().equals(l.home())).findFirst().orElseThrow();
                if(o.capacity()>=pool.target().size()&&l.households()==l.count())normal+=n;else crowded+=n;
                all.set(i,new HousingChoice.Lease(before.key(),l.home(),l.count(),l.bill(),n,l.funding()));
            }
        }
        // No proposed-but-unplaced group becomes a household or receives a rental bill.
        all.removeIf(l->pools.containsKey(l.cell()));
        Map<LeaseKey,HousingChoice.Lease> coalesced=new LinkedHashMap<>();
        for(var l:all){var key=new LeaseKey(l.cell(),l.home());var before=coalesced.get(key);
            coalesced.put(key,before==null?l:before.plus(l));}
        all=bounded(new ArrayList<>(coalesced.values()));demand=List.copyOf(cells.values());sharing=List.copyOf(transfers);
        result=HousingChoice.summarize(demand,offers,all,result.kept(),normal,crowded,oldBudgets);
    }
    /** Keeps exact physical upper bounds while tolerating only the existing packing-rounding scale. */
    private List<HousingChoice.Lease> bounded(List<HousingChoice.Lease> input){
        Map<HousingInventory.Key,Double> limits=new HashMap<>(),totals=new HashMap<>(),used=new HashMap<>();
        for(var o:offers)limits.put(o.key(),o.count());for(var l:input)totals.merge(l.home(),l.count(),Double::sum);
        for(var e:totals.entrySet())if(e.getValue()-limits.getOrDefault(e.getKey(),0.0)>FamilyModel.packingRounding(e.getValue()))
            throw new IllegalStateException("Housing emergency allocation exceeds physical homes");
        List<HousingChoice.Lease> out=new ArrayList<>();
        for(var l:input){double before=used.getOrDefault(l.home(),0.0),limit=limits.getOrDefault(l.home(),0.0),n=l.count();
            if(before+n>limit)n=Math.max(0,Math.nextDown(limit-before));if(!(n>0))continue;
            double households=l.households()==l.count()?n:Math.max(n,Math.min(2*n,l.households()*(n/l.count())));
            used.put(l.home(),before+n);out.add(new HousingChoice.Lease(l.cell(),l.home(),n,l.bill()*n/l.count(),households,l.funding().scale(n/l.count())));}
        return out;
    }
    /** Forecast only: one disjoint source per current household and per incoming worker cohort. */
    public double candidateIncome(Game game,BuildingsTemplate t,long quantity){return forecast(game).income(t,quantity);}
    /** How many forecasts have been built (KT3): a harness's count, so that a reading of many homes can be shown to build one. */
    static long forecasts;
    /** One planner read reserves standing homes and funded sites once for every alternative. */
    public Forecast forecast(Game game){
        forecasts++;
        if(game==null)return new Forecast(null,List.of());
        // These are the closing household quantities and budgets attached to the
        // held contracts. Undoing five-to-one formation here drops its funded bill.
        // The separate arriving-worker cohort below uses the pre-valve formed mix.
        List<HousingChoice.Demand> planning=new ArrayList<>(demand);
        var bm=game.getBuildingManager();var tax=game.getEconomyManager().getTaxPolicy();
        double[] wages=game.getPopulationManager().getWagesPerType();
        Map<String,Double> formed=new LinkedHashMap<>();double heads=0,workers=0;
        // HF1 (REV-HF1 P3): a working cell's grown-ups are its earners and, since HF1, the out of work at its table (the housed
        // out of work are built into the families), so `workers` counts them too and the posts left for newcomers (jobs less
        // workers, below) are fewer by them: the town's own out of work take a post before a newcomer comes for it. Those who
        // live alone are counted too: getFormed is the record struck before takeOutAlone() (FamilyModel.rebuild), so their
        // households are in it as formed. Main counted none of the out of work.
        for(Household c:game.getHouseholdBalance().cells())if(c instanceof WorkingHousehold w){
            double n=game.getFamilies().getFormed(w.shape(),w.tier(),w.stage());
            formed.put(c.key(),n);heads+=n*c.size();workers+=n*c.earningWeight();
        }
        if(!(workers>0))for(var d:planning){
            Household c=game.getHouseholdBalance().cells().stream().filter(h->h.key().equals(d.key())).findFirst().orElse(null);
            if(c instanceof WorkingHousehold){formed.put(c.key(),d.count());heads+=d.count()*c.size();workers+=d.count()*c.earningWeight();}
        }
        double pipelineHeads=bm.getHousingInventory().stock().stream().mapToDouble(r->r.pipeline()*r.dwelling().capacity()).sum();
        double wanted=game.getSectors().realEstate().latentHeadShortfall()+game.getHouseholdCapacity()+pipelineHeads;
        double newHeads=Math.max(0,wanted-game.getCohorts().total());
        // The tenants a landlord and its lender count on are the ones the town draws: never more than Migration's own
        // target over the people here, which a dear or unsafe town cuts. Posts alone projected the 1900 stalled twin
        // 479 heads to come at m40 (552 posts, 203 of them withheld, for 231 workers), its target 577 for 533 at m60,
        // and the slice lender passed 67 units from m9 to m53 on rent rolls those never-coming tenants filled
        // (RES3c, 2026-11-25).
        var drawn=game.getMigration();
        if(drawn.hasDrawn())newHeads=Math.min(newHeads,Math.max(0,drawn.getLastTarget()-game.getCohorts().total()));
        double jobs=game.getPopulationManager().getTotalJobs()+bm.getPostsWithheld()+bm.getJobsUnderConstruction();
        double scale=heads>0&&workers>0?Math.min(newHeads/heads,Math.max(0,jobs-workers)/workers):0;
        for(Household c:game.getHouseholdBalance().cells())if(c instanceof WorkingHousehold w){
            double n=formed.getOrDefault(c.key(),0.0)*scale;if(!(n>0))continue;
            double net=0;int kinds=0;
            for(JobType job:JobType.values())if(PayTier.of(job)==c.tier()){
                net+=wages[job.ordinal()]*Math.max(0,1-tax.payslipShare(WageBand.of(job)));kinds++;
            }
            double budget=game.getHouseholdBalance().incomingHousingBudget(c,kinds>0?net/kinds:0,game.getHouseholds(),game.getSectors().retail().getStoreSellPrice(),game.spendFactor());
            planning.add(new HousingChoice.Demand(c.key()+"#incoming",n,c.size(),c.shape().dependants(),false,c.tier().ordinal(),w.stage()==AdultStage.YOUNG,budget));
        }
        List<HousingChoice.Offer> committed=new ArrayList<>();
        var inventory=bm.getHousingInventory();
        for(var r:inventory.stock()){
            var template=bm.getTemplate(r.key().recipe());if(!bm.isTemplateKnown(template))continue;
            var d=r.dwelling();var f=HousingForms.of(r.key().recipe());
            committed.add(new HousingChoice.Offer(r.key(),inventory.owned(r.key(),HousingInventory.Owner.REAL_ESTATE)+r.pipeline(),d.capacity(),d.bedrooms(),d.area(),d.quality(),f==null?0:f.garden(),f!=null&&f.stepFree(),price(r.key()),0));
        }
        var reserved=HousingChoice.clear(planning,committed,leases,month,false,sitting(game));
        List<HousingChoice.Demand> remaining=new ArrayList<>();
        Map<HousingInventory.Key,HousingChoice.Offer> homes=new HashMap<>();for(var o:committed)homes.put(o.key(),o);
        // Actual normal movers and privately funded paid-half deficits are disjoint.
        // Held bills stay reserved; an extra claim cannot leave an old tenant unable to pay.
        for(var d:planning){double taken=0,cost=0,extra=0;
            for(var l:reserved.leases())if(l.cell().equals(d.key())){
                var o=homes.get(l.home());taken+=l.households();cost+=l.bill()+l.count()*o.recurring();
                if(HousingChoice.suitable(d,o,false)&&HousingChoice.affordable(d,o))extra+=l.funding().half()/2;
            }
            double n=Math.max(0,d.count()-taken)+extra;if(n<=FamilyModel.packingRounding(d.count()))continue;
            double budget=Math.min(d.budget(),Math.max(0,d.budget()*d.count()-cost)/n);
            remaining.add(with(d,n,budget));
        }
        Map<HousingInventory.Key,Double> used=new HashMap<>();
        for(var l:reserved.leases())used.merge(l.home(),l.count(),Double::sum);
        List<HousingChoice.Offer> spare=new ArrayList<>();
        for(var o:committed)spare.add(new HousingChoice.Offer(o.key(),Math.max(0,o.count()-used.getOrDefault(o.key(),0.0)),
                o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),o.rent(),o.recurring()));
        var covered=HousingChoice.clear(remaining,spare,List.of(),month,false);
        List<HousingChoice.Demand> unmet=new ArrayList<>();
        for(var d:remaining){double placed=covered.leases().stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::count).sum();
            double n=Math.max(0,d.count()-placed);if(n<=FamilyModel.packingRounding(d.count()))continue;
            unmet.add(new HousingChoice.Demand(d.key(),n,d.size(),d.children(),d.retired(),d.tier(),d.young(),d.budget()));
        }
        return new Forecast(game,unmet);
    }
    public final class Forecast {
        private final Game city;
        private final List<HousingChoice.Demand> remaining;
        private final Map<HousingInventory.Key,Double> asks;
        private Forecast(Game city,List<HousingChoice.Demand> remaining){this.city=city;this.remaining=List.copyOf(remaining);
            Map<HousingInventory.Key,Double> prices=new HashMap<>();for(var c:classes.values())prices.put(c.key(),c.ask);asks=Map.copyOf(prices);}
        public double income(BuildingsTemplate t,long quantity){
            return match(t,quantity).leases().stream().mapToDouble(HousingChoice.Lease::bill).sum();
        }
        /** What {@code quantity} blocks of a form would let: the rent their leases bill and the power bill their tenants pay the utility (PW8). */
        public record Take(double rent,double bill){
            /** The tenants' whole cost of the doors let, rent and power: what a new block clears its hurdle with (EconomyManager.housingBuildHurdle()). */
            public double gross(){return rent+bill;}
        }
        /**
         * The rent and the tenants' power bill on the doors {@code quantity} blocks would let, off one match: each lease's homes at
         * their door's draw (HomePower.drawPerHome(), the building's shared by the dwellings' cost weights) at what a tenant pays a
         * kW (EconomyManager.homesBillPerKw()). The rent is income()'s, to the bit.
         */
        public Take take(BuildingsTemplate t,long quantity){
            var leases=match(t,quantity).leases();
            double rent=leases.stream().mapToDouble(HousingChoice.Lease::bill).sum();
            if(city==null||t==null||leases.isEmpty())return new Take(rent,0);
            double kw=0,draw=t.getElectricityConsumption()*city.getSectors().realEstate().drawScale(t);// the year's draw (RealEstate.drawScale())
            for(var l:leases)kw+=l.count()*HomePower.drawPerHome(t,l.home().dwelling(),draw);
            return new Take(rent,kw*city.getEconomyManager().homesBillPerKw());
        }
        /** Enough actual recipe units for the remaining compatible, affordable demand; no fictitious head-capacity demand. */
        public int quantityNeeded(BuildingsTemplate t){
            long limit=(long)Math.min(Integer.MAX_VALUE,Math.ceil(remaining.stream().mapToDouble(HousingChoice.Demand::count).sum()));
            var placed=match(t,limit);int wanted=0;
            if(t==null||t.getHousingRecipe()==null)return 0;
            for(var d:t.getHousingRecipe().mix()){
                double units=placed.leases().stream().filter(l->l.home().dwelling().equals(d.id())).mapToDouble(HousingChoice.Lease::count).sum();
                wanted=Math.max(wanted,(int)Math.ceil(Math.max(0,units-FamilyModel.packingRounding(units))/d.count()));
            }
            return wanted;
        }
        private HousingChoice.Result match(BuildingsTemplate t,long quantity){
            if(city==null||t==null||quantity<=0||t.getHousingRecipe()==null||!city.getBuildingManager().isTemplateKnown(t))
                return new HousingChoice.Result(List.of(),0,0,0,0,0,0);
            List<HousingChoice.Offer> proposed=new ArrayList<>();var recipe=t.getHousingRecipe();var f=HousingForms.of(t.getId());
            for(var d:recipe.mix()){var key=new HousingInventory.Key(t.getId(),d.id());proposed.add(new HousingChoice.Offer(key,(double)d.count()*quantity,d.capacity(),d.bedrooms(),d.area(),d.quality(),f==null?0:f.garden(),f!=null&&f.stepFree(),asks.getOrDefault(key,0.0),0));}
            return HousingChoice.clear(remaining,proposed,List.of(),month,false);
        }
    }
    public void sold(){
        double oldCost=0,currentCost=0,paid=0,capacity=0;
        for(ClassState c:classes.values()){
            double quantity=leases.stream().filter(l->l.home().equals(c.key())).mapToDouble(HousingChoice.Lease::count).sum();
            double value=leases.stream().filter(l->l.home().equals(c.key())).mapToDouble(HousingChoice.Lease::bill).sum();
            paid+=value;capacity+=quantity*c.capacity;
            if(c.tradeQuantity>0&&c.lastTrade>0){
                // No paid observation carries its previous price; a newly occupied class joins next month's basket.
                double price=quantity>0&&value>0?value/quantity:c.lastTrade;
                oldCost+=c.tradeQuantity*c.lastTrade;currentCost+=c.tradeQuantity*price;
            }
        }
        if(rentPriceIndex<=0){if(capacity>0&&paid>0)rentPriceIndex=paid/capacity;}
        else if(oldCost>0)rentPriceIndex*=currentCost/oldCost;
        for(ClassState c:classes.values()){
            if(!c.available)continue;
            c.tradeQuantity=leases.stream().filter(l->l.home().equals(c.key())).mapToDouble(HousingChoice.Lease::count).sum();
            c.tradeValue=leases.stream().filter(l->l.home().equals(c.key())).mapToDouble(HousingChoice.Lease::bill).sum();
            if(c.tradeQuantity>0){c.lastTrade=c.tradeValue/c.tradeQuantity;c.stale=0;}else c.stale++;
        }
    }
    /**
     * THE QUOTE OF A CLASS NOT YET BUILT (RES3c, 2026-11-26): the gross comparator, or what a landlord would build the class
     * for, its actual operating carry and the margin every build is held to (EconomyManager.housingBuildHurdle()), whichever
     * is more. The gross .058 stays gross (spec 4.4); the class's would-be tenants and their budgets decide whether it is built.
     * WHY: the floor was the carry alone, so wherever the gross yield on a home's value fell under its carry and margin, a
     * block let to its last door at its own quote could never clear its own hurdle. HousingCheck's staffing town (82 people,
     * 453 posts) drew 647 heads with no home for them, and its Studio, let in full, earned 1.815 against a 2.035 hurdle (a
     * carry of 1.53, 0.68 of it the pay of two diploma posts): only a class already standing, whose ask scarcity lifts,
     * could ever be built, and a new form never.
     * THE TENANT'S BILL (PW8): the hurdle is struck on the carry and the home's power, and a block clears it on its rent and the
     * power bill its tenants pay the utility together (EconomyManager.housingBuildHurdle()), so what a door asks is the hurdle's
     * share less its tenant's bill: the tenant pays the rent and the bill, the whole cost once, and a block let in full still clears.
     */
    private static double unbuiltQuote(ClassState c,double anchor){return Math.max(anchor,(c.carry+c.power)*(1+RealEstate.BUILD_MARGIN)-c.bill);}
    /** Existing lease-length log adjustment and expected-inflation drift, class by class. */
    public void reprice(double expectedMonthly){
        for(ClassState c:classes.values()){
            if(!c.available)continue;
            // An unbuilt class keeps its opening supply quote until it has a market.
            double pressure=c.homes>0?c.demand/c.homes:1;
            double anchor=c.capital*RealEstate.LANDLORD_YIELD/12;
            c.target=c.homes>0?anchor*Math.pow(pressure,RealEstate.SCARCITY_ELASTICITY):unbuiltQuote(c,anchor);
            double balanced=c.homes*RealEstate.GLUT_PRESSURE;
            // Allocation can round down by an ULP at a full door. Classify
            // economic vacancy with the same quantity bound as the match.
            if(c.demand>=balanced-FamilyModel.packingRounding(balanced)&&c.occupied>0)c.target=Math.max(c.target,c.carry*c.homes/c.occupied);
            // An unbuilt class has no sitting tenant for its ask to keep faith with: it quotes its target outright, as a builder
            // quotes a new block on the day's costs (RES3c). Walked at a lease's speed, a quote struck on a rising carry trailed it -
            // 2.7% under in HousingCheck's staffing town after 24 months of wages - and a block let in full never met its hurdle.
            if(c.homes==0&&c.target>0)c.ask=c.target;
            else c.ask=c.target>0?Retail.stickyPrice(c.ask,c.target,expectedMonthly,1.0/RealEstate.LEASE_MONTHS)
                    :Math.max(0,c.ask*(1-1.0/RealEstate.LEASE_MONTHS));
        }
    }
    public State forSave(){State s=new State();s.month=month;s.classes=classes();s.leases=new ArrayList<>(leases);s.demand=new ArrayList<>(demand);s.pipeline=new ArrayList<>(pipeline);s.sharing=new ArrayList<>(sharing);
        s.hosted=hosted;s.rentPriceIndex=rentPriceIndex;
        s.kept=result.kept();s.suitable=result.suitable();s.crowded=result.crowded();s.unaffordable=result.unaffordable();s.noSuitable=result.noSuitable();s.unplaced=result.unplaced();s.overcrowded=new LinkedHashMap<>(overcrowded);
        s.withinTheLine=new LinkedHashMap<>(withinTheLine);s.boarding=new LinkedHashMap<>(boarding);s.boardPaid=new LinkedHashMap<>(boardPaid);s.boardReceived=new LinkedHashMap<>(boardReceived);s.owed=new ArrayList<>(owed);s.boardUnsettled=boardUnsettled;s.boardUnhosted=boardUnhosted;return s;}
    private static void nonnegative(double n){if(!Double.isFinite(n)||n<0)throw new IllegalArgumentException("Invalid saved housing quantity");}
    private static void validate(State s){
        nonnegative(s.rentPriceIndex);
        if(s.classes==null||s.leases==null||s.demand==null||s.pipeline==null||s.sharing==null||s.classes.size()>HousingRecipe.MAX_CLASSES)
            throw new IllegalArgumentException("Invalid saved housing dimensions");
        Map<HousingInventory.Key,ClassState> rows=new HashMap<>();
        for(ClassState c:s.classes){
            if(c.dwelling==null||c.dwelling.isBlank()||c.capacity<1||rows.put(c.key(),c)!=null)throw new IllegalArgumentException("Invalid saved housing class");
            for(double n:new double[]{c.ask,c.capital,c.carry,c.demand,c.homes,c.occupied,c.target,c.lastTrade,c.tradeQuantity,c.tradeValue,c.power,c.bill})nonnegative(n);
            if(c.occupied>c.homes||c.demand<c.occupied||c.stale<0)throw new IllegalArgumentException("Invalid saved housing occupancy");
        }
        Map<HousingInventory.Key,Double> occupied=new HashMap<>(),funded=new HashMap<>(),bills=new HashMap<>();double sponsored=0;
        for(var l:s.leases){if(!rows.containsKey(l.home()))throw new IllegalArgumentException("Unknown saved lease class");
            nonnegative(l.count());nonnegative(l.bill());occupied.merge(l.home(),l.count(),Double::sum);
            funded.merge(l.home(),l.funding().doors(),Double::sum);bills.merge(l.home(),l.bill(),Double::sum);sponsored+=l.funding().sponsored();}
        for(ClassState c:s.classes){double rounding=FamilyModel.packingRounding(c.homes);
            if(Math.abs(c.occupied-occupied.getOrDefault(c.key(),0.0))>rounding||Math.abs(c.occupied-funded.getOrDefault(c.key(),0.0))>rounding)
                throw new IllegalArgumentException("Saved housing contracts do not reconcile to occupancy");
        }
        for(var l:s.leases){double doors=funded.get(l.home());double price=doors>0?bills.get(l.home())/doors:0;
            if(Math.abs(l.bill()-l.funding().doors()*price)>MoneyAudit.tolerance(bills.get(l.home())))
                throw new IllegalArgumentException("Saved housing bills do not reconcile to contracts");}
        for(double n:new double[]{s.kept,s.suitable,s.crowded,s.unaffordable,s.noSuitable,s.unplaced})nonnegative(n);
        nonnegative(s.hosted);if(s.hosted>s.crowded+FamilyModel.packingRounding(s.crowded))throw new IllegalArgumentException("Invalid saved emergency hosting");
        if(Math.abs(sponsored-s.hosted)>FamilyModel.packingRounding(sponsored))throw new IllegalArgumentException("Saved sponsored contracts do not reconcile to hosting");
        Map<String,HousingChoice.Demand> profiles=new HashMap<>();for(var d:s.demand)if(profiles.put(d.key(),d)!=null)throw new IllegalArgumentException("Duplicate saved housing cell");
        Map<String,Double> placed=new HashMap<>();Set<LeaseKey> leaseKeys=new HashSet<>();
        for(var l:s.leases){
            if(!profiles.containsKey(l.cell())||!leaseKeys.add(new LeaseKey(l.cell(),l.home())))throw new IllegalArgumentException("Invalid saved housing assignment");
            placed.merge(l.cell(),l.households(),Double::sum);
        }
        for(var d:s.demand)if(placed.getOrDefault(d.key(),0.0)>d.count()+FamilyModel.packingRounding(d.count()))
            throw new IllegalArgumentException("Saved housing assignments exceed their source cell");
        if(s.overcrowded!=null)for(var e:s.overcrowded.entrySet()){var n=e.getValue();
            if(n==null||!profiles.containsKey(e.getKey()))throw new IllegalArgumentException("Invalid saved overcrowding");nonnegative(n);
            if(n>placed.getOrDefault(e.getKey(),0.0)+FamilyModel.packingRounding(n))throw new IllegalArgumentException("Saved overcrowding exceeds its cell's placements");}
        // ...within the line too, the two together within the cell's placements, and the boarders within them (REV-RES3b P1-2).
        Map<String,Double> past=s.overcrowded==null?Map.of():s.overcrowded;
        if(s.withinTheLine!=null)for(var e:s.withinTheLine.entrySet()){var n=e.getValue();
            if(n==null||!profiles.containsKey(e.getKey()))throw new IllegalArgumentException("Invalid saved housing within the line");nonnegative(n);
            double both=n+past.getOrDefault(e.getKey(),0.0);
            if(both>placed.getOrDefault(e.getKey(),0.0)+FamilyModel.packingRounding(both))throw new IllegalArgumentException("Saved crowding exceeds its cell's placements");}
        if(s.boarding!=null)for(var e:s.boarding.entrySet()){var n=e.getValue();
            if(n==null||!profiles.containsKey(e.getKey()))throw new IllegalArgumentException("Invalid saved boarding");nonnegative(n);
            double both=past.getOrDefault(e.getKey(),0.0)+(s.withinTheLine==null?0:s.withinTheLine.getOrDefault(e.getKey(),0.0));
            if(n>both+FamilyModel.packingRounding(n))throw new IllegalArgumentException("Saved boarders exceed their cell's crowding");}
        double paidOut=0,paidIn=0;
        if(s.boardPaid!=null)for(var v:s.boardPaid.values()){if(v==null)throw new IllegalArgumentException("Invalid saved board");nonnegative(v);paidOut+=v;}
        if(s.boardReceived!=null)for(var v:s.boardReceived.values()){if(v==null)throw new IllegalArgumentException("Invalid saved board");nonnegative(v);paidIn+=v;}
        nonnegative(s.boardUnsettled);nonnegative(s.boardUnhosted);
        // ...what the hosts were credited is what the boarders were billed, and a departed boarder's (REV-RES3b on 0925f4661).
        if(Math.abs(paidOut+s.boardUnsettled-paidIn)>MoneyAudit.tolerance(paidIn))throw new IllegalArgumentException("Saved board paid and received do not reconcile");
        // ...and the board owed, each a boarding cell's on a home (REV-RES3b on 19fcb37f0).
        if(s.owed!=null)for(var b:s.owed){
            if(b==null||b.cell()==null||b.home()==null||!profiles.containsKey(b.cell())
                    ||!(s.boarding!=null&&s.boarding.getOrDefault(b.cell(),0.0)>0))throw new IllegalArgumentException("Invalid saved board owed");
            nonnegative(b.due());}
        Set<String> shifted=new HashSet<>(),targets=new HashSet<>();
        for(var t:s.sharing){
            for(double n:new double[]{t.groups(),t.sourceCount(),t.targetCount(),t.sourceBudget(),t.targetBudget()})nonnegative(n);
            var from=profiles.get(t.source());var to=profiles.get(t.target());
            if(from==null||to==null||!shifted.add(t.source())||!targets.add(t.target())||t.source().equals(t.target())
                    ||Math.abs(from.count()+5*t.groups()-t.sourceCount())>FamilyModel.packingRounding(t.sourceCount())
                    ||Math.abs(to.count()-t.groups()-t.targetCount())>FamilyModel.packingRounding(to.count()))
                throw new IllegalArgumentException("Saved housing sharing counts do not reconcile");
            double resources=t.targetBudget()*t.targetCount()+5*t.sourceBudget()*t.groups();
            if(Math.abs(to.budget()*to.count()-resources)>MoneyAudit.tolerance(resources))throw new IllegalArgumentException("Saved housing sharing resources do not reconcile");
        }
        double assigned=s.leases.stream().mapToDouble(HousingChoice.Lease::households).sum();
        double requested=s.demand.stream().mapToDouble(HousingChoice.Demand::count).sum();
        double rounding=FamilyModel.packingRounding(Math.max(assigned,requested));
        if(Math.abs(assigned-(s.kept+s.suitable+s.crowded))>rounding
                ||Math.abs(s.unplaced-(s.unaffordable+s.noSuitable))>rounding
                ||Math.abs(requested-assigned-s.unplaced)>rounding)
            throw new IllegalArgumentException("Saved housing allocation flows do not reconcile");
    }
    private static Map<String,Double> scaled(Map<String,Double> m,double scale){Map<String,Double> out=new LinkedHashMap<>();m.forEach((k,v)->out.put(k,v*scale));return Collections.unmodifiableMap(out);}
    private static Map<String,Double> kept(Map<String,Double> m){return m==null?Map.of():Collections.unmodifiableMap(new LinkedHashMap<>(m));}
    public void restore(State s){if(s!=null)validate(s);reset();if(s==null)return;month=s.month;for(ClassState c:s.classes)classes.put(c.key(),c.copy());leases=List.copyOf(s.leases);demand=List.copyOf(s.demand);pipeline=List.copyOf(s.pipeline);sharing=List.copyOf(s.sharing);
        hosted=s.hosted;rentPriceIndex=s.rentPriceIndex;overcrowded=s.overcrowded==null?Map.of():Collections.unmodifiableMap(new LinkedHashMap<>(s.overcrowded));
        withinTheLine=kept(s.withinTheLine);boarding=kept(s.boarding);boardPaid=kept(s.boardPaid);boardReceived=kept(s.boardReceived);owed=s.owed==null?List.of():List.copyOf(s.owed);boardUnsettled=s.boardUnsettled;boardUnhosted=s.boardUnhosted;
        result=new HousingChoice.Result(leases,s.kept,s.suitable,s.crowded,s.unaffordable,s.noSuitable,s.unplaced);}
    /** The native load additionally checks the complete physical catalogue, including unavailable quotes. */
    public void restore(State s,BuildingManager buildings){
        if(s!=null)validate(s);
        if(s!=null&&s.month!=Integer.MIN_VALUE&&s.classes.size()!=HousingRecipe.MAX_CLASSES)
            throw new IllegalArgumentException("Incomplete saved housing catalogue");
        if(s!=null)for(ClassState c:s.classes){
            BuildingsTemplate t=buildings.getTemplate(c.recipe);
            if(t==null||t.getHousingRecipe()==null||t.getHousingRecipe().mix().stream().noneMatch(d->d.id().equals(c.dwelling)&&d.capacity()==c.capacity))
                throw new IllegalArgumentException("Unknown saved housing class "+c.key());
        }
        restore(s);
    }
    public void reset(){classes.clear();leases=List.of();demand=List.of();offers=List.of();pipeline=List.of();sharing=List.of();hosted=0;overcrowded=Map.of();withinTheLine=Map.of();boarding=Map.of();boardPaid=Map.of();boardReceived=Map.of();owed=List.of();boardUnsettled=boardUnhosted=0;pastTheStock=0;rentPriceIndex=0;arrivalProjection=false;formingFamilies=formingAdults=0;month=Integer.MIN_VALUE;result=new HousingChoice.Result(List.of(),0,0,0,0,0,0);}
    public void redenominate(double scale){for(ClassState c:classes.values()){c.ask*=scale;c.capital*=scale;c.carry*=scale;c.target*=scale;c.lastTrade*=scale;c.tradeValue*=scale;c.power*=scale;c.bill*=scale;}
        rentPriceIndex*=scale;
        leases=leases.stream().map(l->new HousingChoice.Lease(l.cell(),l.home(),l.count(),l.bill()*scale,l.households(),l.funding())).toList();
        sharing=sharing.stream().map(t->new Sharing(t.source(),t.target(),t.groups(),t.sourceCount(),t.targetCount(),t.sourceBudget()*scale,t.targetBudget()*scale)).toList();
        demand=demand.stream().map(d->new HousingChoice.Demand(d.key(),d.count(),d.size(),d.children(),d.retired(),d.tier(),d.young(),d.budget()*scale)).toList();
        pipeline=pipeline.stream().map(o->new HousingChoice.Offer(o.key(),o.count(),o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),o.rent()*scale,o.recurring()*scale)).toList();
        // ...the last clearing's doors as offered, read between clearings, and the board owed, paid and received (REV-RES3b
        // on 19fcb37f0: a 1,000:1 reform left the board a thousand times the savings it moves between).
        offers=offers.stream().map(o->new HousingChoice.Offer(o.key(),o.count(),o.capacity(),o.bedrooms(),o.area(),o.quality(),o.garden(),o.stepFree(),o.rent()*scale,o.recurring()*scale)).toList();
        owed=owed.stream().map(b->new Board(b.cell(),b.home(),b.due()*scale)).toList();
        boardPaid=scaled(boardPaid,scale);boardReceived=scaled(boardReceived,scale);boardUnsettled*=scale;boardUnhosted*=scale;
        result=new HousingChoice.Result(leases,result.kept(),result.suitable(),result.crowded(),result.unaffordable(),result.noSuitable(),result.unplaced());}
}
