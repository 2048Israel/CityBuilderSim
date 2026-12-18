package ham.citybuildersim;

import java.util.*;

/**
 * Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing.
 * WHY (RES3): neither a pooled price nor a catalogue table proves who obtains an actual home.
 */
public final class HousingChoiceCheck {
    static int fails;
    static void check(String label,boolean yes){System.out.println((yes?"  ok   ":"  FAIL ")+label);if(!yes)fails++;}
    static void near(String label,double a,double b){check(label+" ("+a+", expected "+b+")",Math.abs(a-b)<=Math.max(1e-8,Math.ulp(b)*32));}
    static HousingChoice.Demand d(String key,double n,int size,int children,int tier,double budget){return new HousingChoice.Demand(key,n,size,children,false,tier,false,budget);}
    static HousingChoice.Offer o(String key,double n,int size,double area,double quality,double garden,boolean accessible,double rent){
        return new HousingChoice.Offer(new HousingInventory.Key(900,key),n,size,size<=2?0:size/2,area,quality,garden,accessible,rent,0);}
    static double count(HousingChoice.Result r,String cell,String home){return r.leases().stream().filter(l->(cell==null||l.cell().equals(cell))&&(home==null||l.home().dwelling().equals(home))).mapToDouble(HousingChoice.Lease::count).sum();}
    static HousingChoice.Result clear(List<HousingChoice.Demand> d,List<HousingChoice.Offer> o){return HousingChoice.clear(d,o,List.of(),7);}
    static void retainedHalfLeases(){
        System.out.println("--- funded half-paying incumbents precede a rich new mover ---");
        var home=o("paired",1,2,40,1,0,false,20);
        var a=d("old-a",1,1,0,0,12);var b=d("old-b",1,1,0,0,12);var rich=d("new-rich",1,1,0,5,100);
        var old=List.of(new HousingChoice.Lease(a.key(),home.key(),.5,5,1,new HousingChoice.Funding(0,1,0)),new HousingChoice.Lease(b.key(),home.key(),.5,5,1,new HousingChoice.Funding(0,1,0)));
        var r=HousingChoice.clear(List.of(rich,b,a),List.of(home),old,8);
        near("both old households keep their actual half shares",r.leases().stream().filter(l->!l.cell().equals(rich.key())).mapToDouble(HousingChoice.Lease::households).sum(),2);
        near("a rich new mover cannot displace those funded incumbents",count(r,rich.key(),null),0);
        near("one real door is occupied once",count(r,null,null),1);
        near("only the new mover remains unplaced",r.unplaced(),1);
        near("retained and unplaced households close the source",r.leases().stream().mapToDouble(HousingChoice.Lease::households).sum()+r.unplaced(),a.count()+b.count()+rich.count());
        near("the two half charges follow the current class quote",r.leases().stream().mapToDouble(HousingChoice.Lease::bill).sum(),20);
        check("every retained half share remains within its funded budget",r.leases().stream().allMatch(l->l.bill()<=12*l.households()));
        var reversed=HousingChoice.clear(List.of(a,b,rich),List.of(home),List.of(old.get(1),old.get(0)),8);
        check("incumbent order confers no priority",r.leases().equals(reversed.leases()));
    }

    static void mixedContracts(){
        System.out.println("--- coalescing cannot subsidize an unaffordable full-price incumbent ---");
        var home=o("mixed",2,6,120,1,0,false,20);
        var d=d("mixed",2,1,0,0,16);
        var merged=HousingChoice.clear(List.of(d),List.of(home),List.of(new HousingChoice.Lease(d.key(),home.key(),1.5,30,2,new HousingChoice.Funding(1,1,0))),8,false);
        var split=HousingChoice.clear(List.of(d),List.of(home),List.of(new HousingChoice.Lease(d.key(),home.key(),1,20,1,new HousingChoice.Funding(1,0,0)),new HousingChoice.Lease(d.key(),home.key(),.5,10,1,new HousingChoice.Funding(0,1,0))),8,false);
        near("merged B16 retains only the individually affordable half household",merged.leases().stream().mapToDouble(HousingChoice.Lease::households).sum(),1);
        near("split B16 retains only the individually affordable half household",split.leases().stream().mapToDouble(HousingChoice.Lease::households).sum(),1);
        near("merged and split contracts retain equivalent physical space",count(merged,null,null),count(split,null,null));
        var full=HousingChoice.clear(List.of(d("full",1,1,0,0,20)),List.of(home),List.of(new HousingChoice.Lease("full",home.key(),1,20,1,new HousingChoice.Funding(1,0,0))),8,false);
        near("pure full B20 remains stable",full.kept(),1);
        var half=HousingChoice.clear(List.of(d("half",1,1,0,0,16)),List.of(home),List.of(new HousingChoice.Lease("half",home.key(),.5,10,1,new HousingChoice.Funding(0,1,0))),8,false);
        near("pure half B16 remains stable",half.kept(),.5);
    }
    static List<HousingChoice.Lease> canonical(List<HousingChoice.Lease> leases){return leases.stream().sorted(Comparator.comparing(HousingChoice.Lease::cell).thenComparing(l->l.home().toString())).toList();}
    static void paidExcessContracts(){
        System.out.println("--- paid excess proof boundaries preserve held claims, modes and actual stock ---");
        var a=o("A",1,6,120,1,0,false,20);var b=o("B",1,6,120,1,0,false,20);
        var pair=new HousingChoice.Lease("old",a.key(),1,20,2,new HousingChoice.Funding(0,2,0));
        var old=List.of(pair);var ds=List.of(d("old",2,2,0,0,20));
        var p=HousingChoice.completePaidExcess(ds,List.of(a,b),old,7);
        near("whole affordable paid excess moves to vacant B",p.moved(),1);
        check("old A footprint and bill remain exact",p.leases().getFirst().count()==1&&p.leases().getFirst().bill()==20);
        check("old remaining payer becomes full truthfully",p.leases().getFirst().funding().equals(new HousingChoice.Funding(1,0,0)));
        check("new B takes exactly one normal full payer",p.leases().getLast().funding().equals(new HousingChoice.Funding(1,0,0))&&p.leases().getLast().households()==1);
        // RES3c, 2026-11-25: every half paired where the payers left equal the doors only in exact arithmetic (the 1900
        // town's month 26, CpiReferenceFinding's: a D90 lease of 0.0015320668 doors). The households less the pairs came
        // out a rounding under the doors, the Invalid lease stopped the month and the home fuel was never struck.
        double edgeFull=0.001322724656172436,edgeHalf=4.186842980481003E-4,edgeCount=0.0015320668051964862,edgeHouseholds=0.0017414089542205362;
        double edgePairs=edgeHalf/2;
        check("fixture: the households less the paired halves come out under the doors in floating point",edgeHouseholds-edgePairs<edgeCount);
        var edgeHome=o("A-edge",edgeCount,6,120,1,0,false,20);   // the lease fills its own door, so a mover goes to B
        var edge=new HousingChoice.Lease("edge",edgeHome.key(),edgeCount,edgeCount*20,edgeHouseholds,new HousingChoice.Funding(edgeFull,edgeHalf,0));
        HousingChoice.Completion ep=null;
        try{ep=HousingChoice.completePaidExcess(List.of(d("edge",edgeHouseholds,2,0,0,30)),List.of(edgeHome,b),List.of(edge),7);}catch(IllegalArgumentException e){System.out.println("   "+e);}
        check("every half paired at the doors' edge completes, with no Invalid lease",ep!=null);
        if(ep!=null){
            var stays=ep.leases().stream().filter(l->l.home().equals(edgeHome.key())).findFirst().orElseThrow();
            check("...every pair's mover moves",Math.abs(ep.moved()-edgePairs)<=1e-12*edgePairs);
            check("...the old door keeps its doors and its bill exactly",stays.count()==edgeCount&&stays.bill()==edge.bill());
            check("...its households all full payers now, and no fewer than its doors",stays.funding().half()==0&&stays.households()>=stays.count());
        }
        p=HousingChoice.completePaidExcess(List.of(d("old",2,2,0,0,12)),List.of(a,b),old,7);
        check("B12 cannot leave an unaffordable remaining full payer",p.moved()==0&&p.leases().equals(old));
        var hosted=List.of(new HousingChoice.Lease("host",a.key(),.5,20,1,new HousingChoice.Funding(1,0,0)),new HousingChoice.Lease("guest",a.key(),.5,0,1,new HousingChoice.Funding(0,0,1)));
        p=HousingChoice.completePaidExcess(List.of(d("host",1,2,0,0,20),d("guest",1,2,0,0,0)),List.of(a,b),hosted,7);
        check("full funded donor and sponsored guest remain exact",p.moved()==0&&p.leases().equals(hosted));
        var a2=o("A",2,6,120,1,0,false,20);
        var fullMixed=List.of(new HousingChoice.Lease("host",a2.key(),1.5,40,2,new HousingChoice.Funding(2,0,0)),hosted.getLast());
        p=HousingChoice.completePaidExcess(List.of(d("host",2,2,0,0,20),d("guest",1,2,0,0,0)),List.of(a2,b),fullMixed,7);
        check("mixed physical full donors contain no paid excess",p.moved()==0&&p.leases().equals(fullMixed));
        var a15=o("A",1.5,6,120,1,0,false,20);
        var halfMixed=List.of(new HousingChoice.Lease("host",a15.key(),1,30,2,new HousingChoice.Funding(1,1,0)),hosted.getLast());
        p=HousingChoice.completePaidExcess(List.of(d("host",2,2,0,0,20),d("guest",1,2,0,0,0)),List.of(a15,b),halfMixed,7);
        near("mixed contract moves only its half-price deficit",p.moved(),.5);
        check("mixed contract keeps sponsored claim exact",p.leases().get(1).equals(halfMixed.get(1)));
        var richOld=List.of(pair,new HousingChoice.Lease("rich",b.key(),1,20));
        p=HousingChoice.completePaidExcess(List.of(ds.getFirst(),d("rich",1,2,0,5,100)),List.of(a,b),richOld,7);
        check("all normal movers reserve B before paid upgrades",p.moved()==0&&p.leases().equals(richOld));
        var equivalent=List.of(new HousingChoice.Lease("left",a2.key(),1,20,2,new HousingChoice.Funding(0,2,0)),new HousingChoice.Lease("right",a2.key(),1,20,2,new HousingChoice.Funding(0,2,0)));
        var sources=List.of(d("left",2,2,0,0,20),d("right",2,2,0,0,20));
        p=HousingChoice.completePaidExcess(sources,List.of(a2,b),equivalent,7);
        near("equivalent deficit receives half the one normal vacancy",p.leases().getFirst().households(),1.5);
        var reverse=HousingChoice.completePaidExcess(List.of(sources.getLast(),sources.getFirst()),List.of(b,a2),List.of(equivalent.getLast(),equivalent.getFirst()),7);
        check("paid excess ties are independent of input order",canonical(p.leases()).equals(canonical(reverse.leases())));
        p=HousingChoice.completePaidExcess(List.of(d("old",2,4,2,0,20)),List.of(a,o("studio",1,2,40,1,0,false,20)),old,7);
        check("children cannot upgrade into a compact vacancy",p.moved()==0&&p.leases().equals(old));
        p=HousingChoice.completePaidExcess(ds,List.of(a,o("premium",1,6,120,1,0,false,100)),old,7);
        check("unaffordable premium spare creates no placement",p.moved()==0&&p.leases().equals(old));
        var recurring=new HousingChoice.Offer(b.key(),1,6,3,120,1,0,false,20,1);
        p=HousingChoice.completePaidExcess(ds,List.of(a,recurring),old,7);
        check("new recurring costs count against the original source",p.moved()==0&&p.leases().equals(old));
    }
    /**
     * What is crowded still once the paid excess has doors of its own (HO1, 2026-12-01: KeptCheck's city stopped its month here on the gate box). The crowded total is the
     * leases' households past their doors, summed as they were placed, and the moved total is summed by cell: where every paid half finds a door the two are one
     * quantity added in two orders, and the moved can stand a rounding over the crowded.
     */
    static void crowdedTotals(){
        System.out.println("--- what is crowded still: the two totals are one quantity summed in two orders, and the guests are never counted out ---");
        int over=0,books=0;boolean all=true,none=true,kept=true;double widest=0;
        for(int n=3;n<60;n++){
            List<HousingChoice.Demand> ds=new ArrayList<>();List<HousingChoice.Lease> book=new ArrayList<>();double doors=0,crowded=0,halves=0;
            double[] a=new double[n];for(int i=0;i<n;i++){a[i]=.1*(i+1)/(1+.37*n);doors+=a[i];}
            var home=o("A-sum",doors*(1+1e-9),6,120,1,0,false,20);var spare=o("B-sum",3*doors,6,120,1,0,false,20);
            for(int i=0;i<n;i++){String key="half-"+i;ds.add(d(key,2*a[i],2,0,0,30));
                book.add(new HousingChoice.Lease(key,home.key(),a[i],20*a[i],2*a[i],new HousingChoice.Funding(0,2*a[i],0)));}
            for(var l:book){crowded+=l.households()-l.count();halves+=l.funding().half()/2;}
            var p=HousingChoice.completePaidExcess(ds,List.of(home,spare),book,7);books++;
            all&=Math.abs(p.moved()-halves)<=FamilyModel.packingRounding(halves);
            if(p.moved()>crowded){over++;widest=Math.max(widest,(p.moved()-crowded)/crowded);}
            none&=HousingMarket.stillCrowded(crowded,p.moved(),0,"check")<=FamilyModel.packingRounding(crowded);
            // ...and with guests in the city, counted crowded and hosted beside them
            for(double hosted:new double[]{.02,3}){
                double left=HousingMarket.stillCrowded(hosted+crowded,p.moved(),hosted,"check");
                kept&=left>=hosted-FamilyModel.packingRounding(hosted)&&left-hosted<=FamilyModel.packingRounding(hosted+crowded);
            }
        }
        check("fixture: every paid half of the "+books+" books moves to a door of its own",all);
        check("fixture: in some of them the moved total is a rounding over the crowded one ("+over+", at most "+widest+" of it)",over>0&&widest<=1e-12);
        check("...and nobody is crowded still, to a rounding, in any: no month stops on the last digit of a sum",none);
        check("...with guests beside them, the crowded still are the guests, to the same rounding",kept);
        near("somebody crowded still is the difference exactly, as it was",HousingMarket.stillCrowded(5,2,1.5,"check"),5-2.0);
        check("...the guests whole at a rounding under them",HousingMarket.stillCrowded(500.02,500.02-.02+1e-12,.02,"check")==.02);
        for(double[] erased:new double[][]{{1,1+1e-9,0},{5,4,1+1e-9},{500.02,500.01,.02}}){
            boolean stopped=false;
            try{HousingMarket.stillCrowded(erased[0],erased[1],erased[2],"check");}catch(IllegalStateException e){stopped=e.getMessage().contains("erases emergency provenance");}
            check("the fault: "+erased[1]+" moved of "+erased[0]+" crowded with "+erased[2]+" hosted takes somebody who paid no half, and stops",stopped);
        }
    }
    static void fractionalExcessBook(){
        System.out.println("--- fractional new books keep old claims exact under running and coalesced stock caps ---");
        boolean stock=true,sources=true,claims=true,resources=true;int frames=0;
        for(double scale:new double[]{1e-6,1,1e6})for(int frame=0;frame<12;frame++){
            List<HousingChoice.Demand> ds=new ArrayList<>();List<HousingChoice.Lease> old=new ArrayList<>();
            double aStock=0,bStock=0;double[] a=new double[32],b=new double[32];
            for(int i=0;i<a.length;i++){a[i]=.1*(i+1)*scale;b[i]=.03*(i+2)*scale;aStock+=a[i];bStock+=b[i];}
            var home=o("fraction-A",aStock,6,120,1,0,false,20);var spare=o("fraction-B",bStock+.07*(frame+1)*scale,6,120,1,0,false,20);
            for(int i=0;i<a.length;i++){String key=String.format(Locale.ROOT,"fraction-%02d",i);
                ds.add(d(key,2*a[i]+b[i],2,0,0,30));
                old.add(new HousingChoice.Lease(key,home.key(),a[i],20*a[i],2*a[i],new HousingChoice.Funding(0,2*a[i],0)));
                old.add(new HousingChoice.Lease(key,spare.key(),b[i],20*b[i]));
            }
            var p=HousingChoice.completePaidExcess(ds,List.of(home,spare),old,7);frames++;
            for(var o:List.of(home,spare))stock&=p.leases().stream().filter(l->l.home().equals(o.key())).mapToDouble(HousingChoice.Lease::count).reduce(0,(x,y)->x+y)<=o.count();
            for(int i=0;i<ds.size();i++){var d=ds.get(i);double hh=0,cost=0;
                for(var l:p.leases())if(l.cell().equals(d.key())){hh+=l.households();cost+=l.bill();
                    if(l.home().equals(home.key()))claims&=l.count()==a[i]&&l.bill()==20*a[i];}
                sources&=Math.abs(hh-d.count())<=FamilyModel.packingRounding(d.count());
                resources&=cost<=d.count()*d.budget()+FamilyModel.packingRounding(cost);
            }
        }
        check(frames+" fractional books respect strict final stock including equal-key coalescence",stock);
        check("fractional completion preserves every old A footprint and bill bit for bit",claims);
        check("fractional completion conserves each actual household source",sources);
        check("fractional completion reserves each source's old recurring resources",resources);
    }
    /** Tenure (RES3c, 2026-11-25): the doors follow the people across cells, and a sitter keeps its door within the census line. */
    static void tenureFollowsThePeople(){
        System.out.println("--- tenure follows the people: a household that changes cell takes its door, a sitter keeps it within the census line ---");
        var home=o("four",10,4,90,1,0,false,10);
        check("fixture: a door built for four, two bedrooms, holds six on the census line",home.capacity()==4&&home.people()==HousingChoice.line(2)&&home.people()==6);
        String small="COUPLE_CHILD:UNSKILLED",grown="LARGE_FAMILY:UNSKILLED";
        var lease=new HousingChoice.Lease(small,home.key(),8,80);
        var route=new HouseholdBalance.HousingRoute(Map.of(small,10.0),Map.of(small,Map.of(grown,2.5)));
        var carried=HousingMarket.carry(List.of(lease),route);
        near("a quarter of the cell's households changed cell and take a quarter of its doors",carried.stream().filter(l->l.cell().equals(grown)).mapToDouble(HousingChoice.Lease::count).sum(),2);
        near("...the households that stayed keep the rest",carried.stream().filter(l->l.cell().equals(small)).mapToDouble(HousingChoice.Lease::count).sum(),6);
        near("...and the bills go with the doors, none made or lost",carried.stream().mapToDouble(HousingChoice.Lease::bill).sum(),80);
        check("a route with no one changing cell carries nothing",HousingMarket.carry(List.of(lease),HouseholdBalance.HousingRoute.NONE).equals(List.of(lease)));
        var family=new HousingChoice.Demand(grown,2,6,4,false,0,false,0);
        var held=carried.stream().filter(l->l.cell().equals(grown)).toList();
        var sat=HousingChoice.clear(List.of(family),List.of(home),held,8,true,Set.of(grown));
        near("a sitting family of six keeps its door past the four it was built for, within the census line, on no budget",sat.kept(),2);
        near("...its bill still due at the class's quote: the landlord carries the arrears",sat.leases().stream().filter(l->l.cell().equals(grown)).mapToDouble(HousingChoice.Lease::bill).sum(),20);
        near("a household that can be evicted and cannot pay keeps no door",HousingChoice.clear(List.of(family),List.of(home),held,8,true,Set.of()).kept(),0);
        var seven=new HousingChoice.Demand(grown,2,7,5,false,0,false,0);
        near("...nor does a sitter past the census line",HousingChoice.clear(List.of(seven),List.of(home),held,8,true,Set.of(grown)).kept(),0);
    }

    /** A paid door's subtraction residue must not change the free host places' rationing. */
    static void emergencyRounding() {
        System.out.println("--- a rounding residue is nobody in an emergency (HCT1) ---");
        try {
            Game game=new Game(GameFiles.scratch("hct1-emergency-rounding"));
            double gap=0;
            for(double occupied:new double[]{1,Math.nextDown(1.0),1-4*FamilyModel.packingRounding(1)}) {
                var host=o("host",1,2,40,1,0,false,10);
                var full=new HousingChoice.Offer(new HousingInventory.Key(900,"full"),1,4,1,70,1,0,false,10,0);
                var demands=List.of(d("host",1,1,0,0,10),d("resident",occupied,4,0,0,10),
                        d("poor",1,1,0,0,0),d("funded",1,1,0,0,10));
                var leases=List.of(new HousingChoice.Lease("host",host.key(),1,10),
                        new HousingChoice.Lease("resident",full.key(),occupied,10*occupied));
                var placed=doubleGuests(game,demands,List.of(host,full),leases,3+occupied);
                if(1-occupied<=FamilyModel.packingRounding(1)) {
                    gap=Math.max(gap,Math.abs(count(placed,"poor",null)-.25));
                    gap=Math.max(gap,Math.abs(count(placed,"funded",null)-.25));
                    near("free guests retain one household between them",placed.leases().stream().filter(l->l.cell().equals("poor")||l.cell().equals("funded")).mapToDouble(HousingChoice.Lease::households).sum(),1);
                    near("a paid residue creates no extra rent",placed.leases().stream().mapToDouble(HousingChoice.Lease::bill).sum(),10+10*occupied);
                } else check("a vacant share beyond packing rounding remains a real paid offer",
                        placed.leases().stream().filter(l->l.cell().equals("funded")).mapToDouble(HousingChoice.Lease::bill).sum()>0);
                check("emergency rounding keeps the resident's household and rent to the bit",
                        placed.leases().stream().filter(l->l.cell().equals("resident")).anyMatch(l->l.households()==occupied&&l.bill()==10*occupied));
                check("emergency leases never consume more doors than stand",count(placed,null,null)<=2);
                near("every guest is placed or remains counted",placed.leases().stream().mapToDouble(HousingChoice.Lease::households).sum()+placed.unplaced(),3+occupied);
            }
            near("one ULP of a paid door cannot change either free guest's share",gap,0);
            double cityStock=Math.scalb(1d,20),cityOccupied=Math.nextDown(cityStock);
            var cityHome=new HousingChoice.Offer(new HousingInventory.Key(900,"city-full"),cityStock,4,1,70,1,0,false,10,0);
            var cityClaim=new HousingChoice.Lease("city-resident",cityHome.key(),cityOccupied,10*cityOccupied);
            var cityDemands=List.of(d("city-resident",cityOccupied,4,0,0,10),d("city-guest",4,1,0,0,10));
            var cityResult=doubleGuests(game,cityDemands,List.of(cityHome),List.of(cityClaim),cityOccupied+4);
            check("a metropolis's positive paid vacancy is inside its original stock's packing bound",
                    cityStock>cityOccupied&&cityStock-cityOccupied<=FamilyModel.packingRounding(cityStock));
            check("a paid stock residue creates exactly no new guest lease",cityResult.leases().stream().noneMatch(l->l.cell().equals("city-guest")));
            check("the scaled incumbent keeps its household and rent bits",cityResult.leases().stream()
                    .anyMatch(l->l.cell().equals("city-resident")&&l.households()==cityOccupied&&l.bill()==10*cityOccupied));
            var host=o("host",1,2,40,1,0,false,10);
            var lease=List.of(new HousingChoice.Lease("host",host.key(),1,10));
            var original=List.of(d("host",1,1,0,0,10),d("family",1,1,0,0,0),d("rival",1,1,0,1,0));
            var before=doubleGuests(game,original,List.of(host),lease,3);
            double dust=FamilyModel.packingRounding(3)/4,real=4*FamilyModel.packingRounding(3);
            double guestGap=0;boolean realGuest=false,dustNone=true;
            for(int i=0;i<48;i++) {
                String key="a-dust-"+i;
                for(double n:new double[]{dust,real}) {
                    var guests=new ArrayList<>(original);guests.add(d(key,n,1,0,0,0));
                    var after=doubleGuests(game,guests,List.of(host),lease,3+n);
                    if(n==dust) {
                        guestGap=Math.max(guestGap,Math.abs(count(after,"family",null)-count(before,"family",null)));
                        dustNone&=count(after,key,null)==0;
                    } else realGuest|=count(after,key,null)>0;
                }
            }
            check("a census residue is no new guest in any later doubling",dustNone);
            near("a residual guest's key cannot reorder the real waiting cells",guestGap,0);
            check("a guest beyond the original census's packing bound is retained",realGuest);
        } catch(ReflectiveOperationException e) {throw new AssertionError(e);}
    }

    /** Allocated flow is real even when an equivalent pool's share is below census residue resolution. */
    static void emergencySharingCommit() {
        System.out.println("--- accepted sharing flow keeps its host funding and saved provenance (HCT1 P1) ---");
        try {
            for(boolean reverse:new boolean[]{false,true}) {
                Game game=new Game(GameFiles.scratch("hct1-sharing-commit-"+reverse));
                double room=Math.scalb(1d,-32),part=room/2,each=(1024-room)/2;
                var families=game.getFamilies();families.setSeekers(each,each);
                String student=game.getHouseholdBalance().cells().stream().filter(c->c instanceof StudentHousehold).findFirst().orElseThrow().key();
                String unemployed=game.getHouseholdBalance().cells().stream().filter(c->c instanceof UnemployedHousehold u
                        &&u.status()==UnemployedHousehold.Status.OFF_EI).findFirst().orElseThrow().key();
                var home=o("sharing-commit-host",room,6,70,1,0,false,10);
                var demands=new ArrayList<>(List.of(d("host",room,1,0,0,10),d(student,each,1,0,0,0),d(unemployed,each,1,0,0,0)));
                if(reverse)Collections.reverse(demands);
                double source=demands.stream().mapToDouble(HousingChoice.Demand::count).sum();
                check("fixture: real host room is above the source bound but each equal allocated share is below it",
                        source==1024&&room>FamilyModel.packingRounding(source/5)&&part>0&&part<=FamilyModel.packingRounding(source/5));
                // The initial paid host book is valid before the emergency phase; the two real seeker cells are unplaced.
                var initial=new HousingMarket.State();var c=new HousingMarket.ClassState();
                c.recipe=home.key().recipe();c.dwelling=home.key().dwelling();c.capacity=home.capacity();c.available=true;
                c.ask=10;c.homes=c.occupied=c.demand=room;initial.classes=List.of(c);initial.demand=List.copyOf(demands);
                initial.leases=List.of(new HousingChoice.Lease("host",home.key(),room,10*room));
                initial.suitable=room;initial.noSuitable=initial.unplaced=source-room;
                var market=new HousingMarket();market.restore(initial);
                var offers=HousingMarket.class.getDeclaredField("offers");offers.setAccessible(true);offers.set(market,List.of(home));
                var phase=HousingMarket.class.getDeclaredMethod("emergencySharing",Game.class,double.class);
                phase.setAccessible(true);phase.invoke(market,game,source);
                var result=market.result();
                // Publish the phase's unchanged leases and strike their occupancy exactly as clear() does before saving.
                var leases=HousingMarket.class.getDeclaredField("leases");leases.setAccessible(true);leases.set(market,result.leases());
                market.strikePriceDemand(List.of(home));
                double occupied=result.leases().stream().mapToDouble(HousingChoice.Lease::count).sum();
                double funded=result.leases().stream().mapToDouble(l->l.funding().doors()).sum();
                double sponsored=result.leases().stream().mapToDouble(l->l.funding().sponsored()).sum();
                // HCC.near's 1e-8 floor would hide this caused violation. Use the existing bound at the actual book's size.
                double rounding=FamilyModel.packingRounding(room);
                check("accepted sharing never debits a funded host without its guest lease",Math.abs(occupied-funded)<=rounding);
                check("hosted records exactly the sponsored households actually committed",Math.abs(market.hosted()-sponsored)<=rounding);
                check("both equivalent pools keep their positive allocated household shares",List.of(student,unemployed).stream().allMatch(key->
                        result.leases().stream().filter(l->l.cell().equals(key+"#sharing")).mapToDouble(HousingChoice.Lease::households).sum()==part));
                check("only the two accepted five-person groups move the real seeker census",
                        families.getSeekersSharing(FamilyModel.Seeker.STUDENT)==5*part
                        &&families.getSeekersSharing(FamilyModel.Seeker.UNEMPLOYED)==5*part);
                check("the actual occupied host stock and original bill stay exact",occupied==room
                        &&result.leases().stream().mapToDouble(HousingChoice.Lease::bill).sum()==10*room);
                check("no temporary pool remains in the final contract book",result.leases().stream().noneMatch(l->l.cell().endsWith("#pool")));
                var json=new com.google.gson.Gson();String saved=json.toJson(market.forSave());
                boolean restored=true;String refusal="";
                try {var copy=new HousingMarket();copy.restore(json.fromJson(saved,HousingMarket.State.class));restored=saved.equals(json.toJson(copy.forSave()));}
                catch(IllegalArgumentException expected){restored=false;refusal=" ("+expected.getMessage()+")";}
                check("the actual emergency phase output passes unchanged save guards and round-trips exactly"+refusal,restored);
            }
        } catch(ReflectiveOperationException e) {throw new AssertionError(e);}
    }

    /** Runs the sharing phase from a validated book and publishes its unchanged output by clear()'s own steps. */
    static HousingMarket sharingPhase(Game game,List<HousingChoice.Demand> demands,List<HousingChoice.Offer> offers,
                                      List<HousingChoice.Lease> leases) throws ReflectiveOperationException {
        var state=new HousingMarket.State();state.demand=List.copyOf(demands);state.leases=List.copyOf(leases);
        for(var o:offers){var c=new HousingMarket.ClassState();c.recipe=o.key().recipe();c.dwelling=o.key().dwelling();
            c.capacity=o.capacity();c.available=true;c.ask=o.rent();c.homes=o.count();
            c.occupied=c.demand=leases.stream().filter(l->l.home().equals(o.key())).mapToDouble(HousingChoice.Lease::count).sum();state.classes.add(c);}
        double source=demands.stream().mapToDouble(HousingChoice.Demand::count).sum();
        state.suitable=leases.stream().mapToDouble(HousingChoice.Lease::households).sum();state.noSuitable=state.unplaced=source-state.suitable;
        var market=new HousingMarket();market.restore(state);
        var field=HousingMarket.class.getDeclaredField("offers");field.setAccessible(true);field.set(market,offers);
        var method=HousingMarket.class.getDeclaredMethod("emergencySharing",Game.class,double.class);method.setAccessible(true);method.invoke(market,game,source);
        field=HousingMarket.class.getDeclaredField("leases");field.setAccessible(true);field.set(market,market.result().leases());market.strikePriceDemand(offers);
        return market;
    }

    static void sharingBook(String label,HousingMarket market,List<HousingChoice.Offer> offers) {
        var leases=market.result().leases();
        for(var o:offers){double physical=leases.stream().filter(l->l.home().equals(o.key())).mapToDouble(HousingChoice.Lease::count).sum();
            double funded=leases.stream().filter(l->l.home().equals(o.key())).mapToDouble(l->l.funding().doors()).sum();
            check(label+": the actual physical shares stay within "+o.key().dwelling(),physical<=o.count());
            check(label+": the actual funding reconciles at stock precision for "+o.key().dwelling(),Math.abs(physical-funded)<=FamilyModel.packingRounding(o.count()));}
        double sponsored=leases.stream().mapToDouble(l->l.funding().sponsored()).sum();
        check(label+": hosting and sponsored contracts agree exactly",market.hosted()==sponsored);
        check(label+": no temporary pool is saved",leases.stream().noneMatch(l->l.cell().endsWith("#pool")));
        var json=new com.google.gson.Gson();String saved=json.toJson(market.forSave());boolean restored=true;String refusal="";
        try{var copy=new HousingMarket();copy.restore(json.fromJson(saved,HousingMarket.State.class));restored=saved.equals(json.toJson(copy.forSave()));}
        catch(IllegalArgumentException expected){restored=false;refusal=" ("+expected.getMessage()+")";}
        check(label+": unchanged strict save guards and JSON round-trip accept the actual book"+refusal,restored);
    }

    /** The existing census clamp is exercised within its own tolerance, before normal hosts or guest donations are committed. */
    static void emergencySharingControls() {
        System.out.println("--- accepted normal hosts, clipped guests and mixed sharing contracts (HCT1 P1 controls) ---");
        try {
            for(boolean normalHost:new boolean[]{true,false}) {
                Game game=new Game(GameFiles.scratch("hct1-sharing-clipped-"+normalHost));
                String student=game.getHouseholdBalance().cells().stream().filter(c->c instanceof StudentHousehold).findFirst().orElseThrow().key();
                String poor=game.getHouseholdBalance().cells().stream().filter(c->c instanceof UnemployedHousehold u
                        &&u.status()==UnemployedHousehold.Status.OFF_EI).findFirst().orElseThrow().key();
                // The sharing cap proposes one group; its five-person move is only one ULP above the real availability.
                double singles=5/FamilyModel.MAX_SHARING,requested=singles*FamilyModel.MAX_SHARING/5;
                double available=Math.nextDown(5d),accepted=available/5;
                check("fixture: the one-group move clips within the existing availability bound without an overshoot exception",
                        requested==1&&5*requested>available&&5*requested<=available+FamilyModel.packingRounding(available)&&accepted<requested);
                game.getFamilies().setSeekers(normalHost?512:0,available);
                var home=o("clipped-host",1,normalHost?12:6,100,1,0,false,10);
                var demands=new ArrayList<>(List.of(d(student,singles,1,0,0,normalHost?10:0)));
                if(normalHost)demands.add(d(poor,512,1,0,0,0));else demands.add(d("existing-host",1,1,0,0,10));
                List<HousingChoice.Lease> held=normalHost?List.of():List.of(new HousingChoice.Lease("existing-host",home.key(),1,10));
                var market=sharingPhase(game,demands,List.of(home),held);var leases=market.result().leases();
                check("the clipped source moves exactly its available people",game.getFamilies().getSeekersSharing(FamilyModel.Seeker.STUDENT)==available);
                check("the clipped pool retains exactly its accepted households",leases.stream().filter(l->l.cell().equals(student+"#sharing")).mapToDouble(HousingChoice.Lease::households).sum()==accepted);
                if(normalHost){
                    check("the proposed normal host funds only its accepted normal lease",leases.stream().filter(l->l.cell().equals(student+"#sharing")).mapToDouble(l->l.funding().full()).sum()==accepted);
                    check("the poorer pool receives exactly the accepted proposed host's room",leases.stream().filter(l->l.cell().equals(poor+"#sharing")).mapToDouble(l->l.funding().sponsored()).sum()==accepted);
                    check("the hosted poorer pool moves only the people its accepted room holds",game.getFamilies().getSeekersSharing(FamilyModel.Seeker.UNEMPLOYED)==5*accepted);
                } else check("the original host gives up only the accepted clipped guest's half share",leases.stream().filter(l->l.cell().equals("existing-host")).mapToDouble(HousingChoice.Lease::count).sum()==1-accepted/2);
                check("clipping preserves the exact funded physical occupancy",market.occupied()==(normalHost?accepted:1)
                        &&market.occupied()==leases.stream().mapToDouble(l->l.funding().doors()).sum());
                sharingBook(normalHost?"clipped proposed host":"clipped hosted guest",market,List.of(home));
            }
            Game game=new Game(GameFiles.scratch("hct1-sharing-mixed"));double available=Math.nextDown(15d);game.getFamilies().setSeekers(0,available);
            String student=game.getHouseholdBalance().cells().stream().filter(c->c instanceof StudentHousehold).findFirst().orElseThrow().key();
            var paid=o("mixed-paid",1,12,70,1,0,false,10);var host=o("mixed-host",1,12,70,1,0,false,10);
            var market=sharingPhase(game,List.of(d("existing-host",1,1,0,0,10),d(student,15/FamilyModel.MAX_SHARING,1,0,0,10)),List.of(paid,host),
                    List.of(new HousingChoice.Lease("existing-host",host.key(),1,10)));
            var leases=market.result().leases();var shifts=market.forSave().sharing;double groups=available/5,guests=groups-1;
            check("fixture: the same pool has both a paid normal contract and a sponsored contract",
                    leases.stream().filter(l->l.cell().equals(student+"#sharing")).mapToDouble(l->l.funding().full()).sum()==1
                    &&leases.stream().filter(l->l.cell().equals(student+"#sharing")).mapToDouble(l->l.funding().sponsored()).sum()==guests);
            check("fixture: the mixed pool's remaining two groups clip within the existing availability bound",
                    10>available-5&&10<=available-5+FamilyModel.packingRounding(available-5)&&guests<2);
            check("the mixed pool has one final transfer carrying both actual stages",shifts.size()==1&&shifts.getFirst().groups()==groups
                    &&shifts.getFirst().sourceCount()==15/FamilyModel.MAX_SHARING&&shifts.getFirst().targetCount()==0);
            check("the mixed pool moves each person once",game.getFamilies().getSeekersSharing(FamilyModel.Seeker.STUDENT)==available);
            check("the mixed pool updates its final count and pooled budget once",market.forSave().demand.stream()
                    .anyMatch(d->d.key().equals(student+"#sharing")&&d.count()==groups&&d.budget()==50));
            check("the mixed pool preserves exact physical stock and original plus new bills",market.occupied()==2&&market.receipts()==20);
            sharingBook("mixed normal and hosted pool",market,List.of(paid,host));
        } catch(ReflectiveOperationException e) {throw new AssertionError(e);}
    }

    static HousingChoice.Result doubleGuests(Game game,List<HousingChoice.Demand> demands,List<HousingChoice.Offer> offers,
                                             List<HousingChoice.Lease> leases,double source) throws ReflectiveOperationException {
        var market=new HousingMarket();
        double doors=leases.stream().mapToDouble(HousingChoice.Lease::count).sum();
        double housed=leases.stream().mapToDouble(HousingChoice.Lease::households).sum();
        double waiting=demands.stream().mapToDouble(HousingChoice.Demand::count).sum()-housed;
        for(var entry:Map.<String,Object>of("demand",demands,"offers",offers,
                "result",new HousingChoice.Result(leases,0,doors,housed-doors,0,0,waiting)).entrySet()) {
            var field=HousingMarket.class.getDeclaredField(entry.getKey());field.setAccessible(true);field.set(market,entry.getValue());
        }
        var method=HousingMarket.class.getDeclaredMethod("emergencyDoubling",Game.class,double.class);
        method.setAccessible(true);method.invoke(market,game,source);
        return market.result();
    }

    static void groupingBoundaries() {
        System.out.println("--- grouping money never crosses a hard budget boundary (HCT1) ---");
        double budget=.64363697222816;
        var good=o("within",1,2,40,1,0,false,Math.nextDown(budget));
        var dear=o("beyond",1,2,40,1,0,false,Math.nextUp(budget));
        var result=clear(List.of(d("buyer",1,1,0,0,budget)),List.of(good,dear));
        near("an adjacent affordable ask keeps its full eligible demand",count(result,"buyer","within"),1);
        check("an adjacent unaffordable ask is never funded",count(result,null,"beyond")==0);
        result=clear(List.of(d("low",1,1,0,0,budget),d("high",1,1,0,0,Math.nextUp(budget))),List.of(dear));
        check("an adjacent budget below the ask gets no lease",count(result,"low",null)==0);
        near("the adjacent budget that can pay keeps the home",count(result,"high",null),1);

        double bridgeGap=0,worstExtreme=0;boolean budgetPreferences=true,bridgeCaused=true,extremeCaused=true,preferencesCaused=true;
        for(int month=0;month<48;month++){
            var buyer=d("buyer",1,1,0,0,1);
            var first=o("first",1,1,50,1,0,false,.5);
            var last=o("last",1,1,50,1,0,false,.500000000003);
            var bridge=o("bridge",Math.ulp(1d),1,50,1,0,false,.5000000000015);
            double firstScore=HousingChoice.score(buyer,first),lastScore=HousingChoice.score(buyer,last),bridgeScore=HousingChoice.score(buyer,bridge);
            double arithmetic=FamilyModel.packingRounding(2*HousingChoice.BUDGET_WEIGHT);
            bridgeCaused&=firstScore-lastScore>arithmetic&&firstScore-bridgeScore<arithmetic&&bridgeScore-lastScore<arithmetic;
            var endpoints=HousingChoice.clear(List.of(buyer),List.of(first,last),List.of(),month);
            var bridged=HousingChoice.clear(List.of(buyer),List.of(first,bridge,last),List.of(),month);
            bridgeGap=Math.max(bridgeGap,Math.abs(count(endpoints,"buyer","first")-count(bridged,"buyer","first")));
            var extreme=o("extreme",1,1,Double.MIN_VALUE,1,0,false,.5);
            extremeCaused&=Double.isFinite(firstScore)&&HousingChoice.score(buyer,extreme)==Double.NEGATIVE_INFINITY;
            var finite=HousingChoice.clear(List.of(buyer),List.of(first,extreme),List.of(),month);
            worstExtreme=Math.max(worstExtreme,count(finite,"buyer","extreme"));
            var low=d("low",1,1,0,0,1);var high=d("high",1,1,0,0,10);
            var free=o("free",1,1,50,1,0,false,0);var premium=o("premium",1,1,50,1.1,0,false,1);
            preferencesCaused&=HousingChoice.affordable(low,premium)&&HousingChoice.score(low,free)>HousingChoice.score(low,premium)
                    &&HousingChoice.score(high,premium)>HousingChoice.score(high,free);
            var preferences=HousingChoice.clear(List.of(low,high),List.of(free,premium),List.of(),month);
            budgetPreferences&=count(preferences,"low","free")==1&&count(preferences,"high","premium")==1;
        }
        check("bridge endpoints differ beyond the arithmetic bound while each adjacent gap is inside",bridgeCaused);
        check("a negligible bridge cannot erase the endpoints' strict preference",bridgeGap<=FamilyModel.packingRounding(1));
        check("the accepted tiny area actually causes a nonfinite penalty",extremeCaused);
        check("an infinite area penalty never ties a finite alternative",worstExtreme==0);
        check("both budgets can pay but actually prefer different homes",preferencesCaused);
        check("different budget sensitivities retain their different preferred homes",budgetPreferences);
    }

    static HousingChoice.Result hostBook(Game game,int key,double tiny,boolean unfitAlternative) throws ReflectiveOperationException {
        var a=new HousingChoice.Offer(new HousingInventory.Key(900,"host-a-"+key),1,6,2,70,1,0,false,10,0);
        var b=new HousingChoice.Offer(new HousingInventory.Key(900,"host-b-"+key),1,6,2,70,1,100,false,10,0);
        var other=new HousingChoice.Offer(new HousingInventory.Key(900,"aaa-other"),1,6,2,70,1,0,false,10,0);
        var cells=List.of(d("host-a",1,1,0,0,10),d("host-b",1,1,0,0,10),
                d("resident",1-tiny,unfitAlternative?5:6,0,0,10),d("tiny-host",tiny,1,0,0,10),d("guest",1,2,0,0,0));
        var leases=new ArrayList<>(List.of(new HousingChoice.Lease("host-a",a.key(),1,10),
                new HousingChoice.Lease("host-b",b.key(),1,10),new HousingChoice.Lease("resident",other.key(),1-tiny,10*(1-tiny))));
        if(tiny>0)leases.add(new HousingChoice.Lease("tiny-host",other.key(),tiny,10*tiny));
        return doubleGuests(game,cells,List.of(a,b,other),leases,4);
    }

    static void hostRoomRounding() {
        System.out.println("--- host-room dust and incompatible alternatives confer no priority (HCT1) ---");
        try {
            Game game=new Game(GameFiles.scratch("hct1-host-room-rounding"));
            double tiny=FamilyModel.packingRounding(4)/64,dustGap=0,alternativeGap=0;
            boolean noDustGuest=true,keptClaim=true;
            for(int i=0;i<48;i++) {
                var before=hostBook(game,i,0,false);
                var after=hostBook(game,i,tiny,false);
                var unfit=hostBook(game,i,0,true);
                dustGap=Math.max(dustGap,Math.abs(count(before,"guest","host-a-"+i)-count(after,"guest","host-a-"+i)));
                alternativeGap=Math.max(alternativeGap,Math.abs(count(before,"guest","host-a-"+i)-count(unfit,"guest","host-a-"+i)));
                noDustGuest&=count(after,"guest","aaa-other")==0;
                keptClaim&=after.leases().stream().anyMatch(l->l.cell().equals("tiny-host")&&l.households()==tiny&&l.bill()==10*tiny);
                check("host-room completion stays within the three actual doors",count(after,null,null)<=3);
                near("all four households remain in the host-room book",after.leases().stream().mapToDouble(HousingChoice.Lease::households).sum()+after.unplaced(),4);
            }
            check("a census-sized host residue shelters no new guest",noDustGuest);
            check("the small host keeps its existing household and rent to the bit",keptClaim);
            near("host dust cannot reorder the real alternatives",dustGap,0);
            near("an incompatible host cannot rename the real alternatives",alternativeGap,0);
        } catch(ReflectiveOperationException e) {throw new AssertionError(e);}
    }

    static void residualOutcomes(){
        System.out.println("--- a vacant-door residue changes no unplaced household's reason (HCT1) ---");
        double stock=Math.scalb(1.0,20),rounding=FamilyModel.packingRounding(stock);
        for(boolean real:new boolean[]{false,true}){
            double occupied=real?stock-4*rounding:Math.nextDown(stock),vacant=stock-occupied;
            check("fixture: "+(real?"resolved vacancy exceeds":"vacancy residue is within")+" original-stock packing",vacant>0&&(real?vacant>rounding:vacant<=rounding));
            var home=o("outcome-stock",stock,1,40,1,0,false,1);
            var demands=List.of(d("funded",occupied,1,0,0,1),d("unplaced",10,1,0,0,0));
            var cleared=HousingChoice.clear(demands,List.of(home),List.of(),7,false);
            var summary=HousingChoice.summarize(demands,List.of(home),cleared.leases(),0,occupied,0,Map.of());
            for(var entry:Map.of("clearing",cleared,"summary",summary).entrySet()){
                var result=entry.getValue();String label=entry.getKey()+" "+(real?"resolved vacancy":"vacancy residue");
                check(label+" preserves the funded household and actual bill exactly",result.leases().size()==1&&result.leases().getFirst().households()==occupied&&result.leases().getFirst().count()==occupied&&result.leases().getFirst().bill()==occupied);
                check(label+" preserves all ten unplaced households",result.unplaced()==10&&result.unaffordable()+result.noSuitable()==10);
                check(label+" gives the actual unplaced reason",result.unaffordable()==(real?10:0)&&result.noSuitable()==(real?0:10));
            }
        }
    }
    private static final class CountedLeaseBook extends AbstractList<HousingChoice.Lease> {
        private final List<HousingChoice.Lease> rows;
        private int visits;

        CountedLeaseBook(List<HousingChoice.Lease> rows) {
            this.rows = rows;
        }

        @Override public HousingChoice.Lease get(int index) {
            HousingChoice.Lease lease = rows.get(index);
            visits++;
            return lease;
        }

        @Override public int size() {
            return rows.size();
        }
    }

    static void summaryLeaseVisits() {
        System.out.println("--- summarizing more census cells does not revisit the lease book ---");
        var left = o("summary-left", 2, 2, 40, 1, 0, false, 10);
        var right = o("summary-right", 2, 2, 40, 1, 0, false, 10);
        var offers = List.of(left, right);
        var rows = List.of(
                new HousingChoice.Lease("first", left.key(), .125, 1.25),
                new HousingChoice.Lease("second", left.key(), .375, 3.75, .75, new HousingChoice.Funding(0, .75, 0)),
                new HousingChoice.Lease("first", right.key(), .25, 2.5),
                new HousingChoice.Lease("first", left.key(), .125, 1.25, .25, new HousingChoice.Funding(0, .25, 0)));
        var demand = new ArrayList<>(List.of(d("first", .875, 1, 0, 0, 10), d("second", 1.125, 1, 0, 0, 0)));
        var smallBook = new CountedLeaseBook(rows);
        var small = HousingChoice.summarize(demand, offers, smallBook, 0, .375, 1, Map.of());
        for (int i = 0; i < 48; i++) {
            demand.add(d("waiting-" + i, .125, 1, 0, 0, 10));
        }
        var largeBook = new CountedLeaseBook(rows);
        var large = HousingChoice.summarize(demand, offers, largeBook, 0, .375, 1, Map.of());
        check("mixed paid and half-share leases keep their quantities, funding and order",
                small.leases().equals(rows) && large.leases().equals(rows));
        check("fractional cell totals and unmatched cells produce the exact unmet demand",
                small.unplaced() == .625 && small.unaffordable() == .375 && small.noSuitable() == .25
                        && large.unplaced() == 6.625 && large.unaffordable() == .375 && large.noSuitable() == 6.25);
        check("two and fifty census rows both read the lease book with no extra visits ("
                        + smallBook.visits + " and " + largeBook.visits + " visits)",
                smallBook.visits > 0 && largeBook.visits > 0 && largeBook.visits <= smallBook.visits);
    }

    static void normalResiduals(){
        System.out.println("--- a normal residual is nobody in the clearing graph (HCT1) ---");
        var a=d("real-a",1,2,0,0,10);var b=d("real-b",1,2,0,1,10);
        var free=o("one-free-door",1,2,40,1,0,false,0);
        double tiny=FamilyModel.packingRounding(a.count()+b.count())/64;
        check("fixture: the extra is positive and below the full normal census packing bound",tiny>0&&tiny<FamilyModel.packingRounding(a.count()+b.count()));
        var base=HousingChoice.clear(List.of(a,b),List.of(free),List.of(),7,false);
        var sitter=d("sitter",tiny,2,0,2,10);var occupied=o("occupied-door",tiny,2,40,1,0,false,10);
        var claim=new HousingChoice.Lease(sitter.key(),occupied.key(),tiny,10*tiny);
        var keptBase=HousingChoice.clear(List.of(a,b,sitter),List.of(free,occupied),List.of(claim),7,false);
        boolean same=true,kept=true,books=true;double largest=0;
        for(int i=0;i<48;i++){
            var residual=d("00-normal-residual-"+i,tiny,a.size(),a.children(),a.tier(),a.budget());
            var after=HousingChoice.clear(List.of(residual,a,b),List.of(free),List.of(),7,false);
            var afterClaim=HousingChoice.clear(List.of(residual,a,b,sitter),List.of(free,occupied),List.of(claim),7,false);
            for(String cell:List.of(a.key(),b.key())){
                double before=count(base,cell,null),now=count(after,cell,null);
                largest=Math.max(largest,Math.abs(before-now));
                same&=Double.doubleToLongBits(before)==Double.doubleToLongBits(now);
                same&=Double.doubleToLongBits(count(keptBase,cell,null))==Double.doubleToLongBits(count(afterClaim,cell,null));
            }
            kept&=afterClaim.leases().stream().anyMatch(l->l.cell().equals(sitter.key())&&l.households()==tiny&&l.bill()==10*tiny);
            double source=a.count()+b.count()+tiny;
            double accounted=after.leases().stream().mapToDouble(HousingChoice.Lease::households).sum()+after.unplaced();
            books&=Math.abs(source-accounted)<=FamilyModel.packingRounding(source);
        }
        System.out.println("   48 normal residual names; largest real served change "+largest);
        check("a normal residual key cannot change either real group's served household bits",same);
        check("an existing positive tiny claim keeps its household and rent bits",kept);
        check("the normal clearing still accounts for the original census",books);
        double boundary=.64363697222816;
        var cheap=o("paid-a",1,2,40,1,0,false,Math.nextDown(boundary));
        var dear=o("paid-b",1,2,40,1,0,false,Math.nextUp(boundary));
        var buyer=d("real-buyer",1,1,0,0,10);
        double paidTiny=FamilyModel.packingRounding(buyer.count())/64;
        var paidBase=HousingChoice.clear(List.of(buyer),List.of(cheap,dear),List.of(),7,false);
        near("fixture: the funded buyer shares equivalent paid offers before the ghost",count(paidBase,buyer.key(),"paid-a"),.5);
        double paidGap=0;boolean paidBooks=true;
        for(int i=0;i<48;i++){
            var ghost=d("00-budget-ghost-"+i,paidTiny,1,0,0,boundary);
            var paid=HousingChoice.clear(List.of(ghost,buyer),List.of(cheap,dear),List.of(),7,false);
            for(String home:List.of("paid-a","paid-b"))paidGap=Math.max(paidGap,Math.abs(count(paidBase,buyer.key(),home)-count(paid,buyer.key(),home)));
            double source=buyer.count()+paidTiny;
            double accounted=paid.leases().stream().mapToDouble(HousingChoice.Lease::households).sum()+paid.unplaced();
            paidBooks&=Math.abs(source-accounted)<=FamilyModel.packingRounding(source);
        }
        System.out.println("   48 below-census budget ghosts; largest real paid-offer change "+paidGap);
        near("a below-census budget ghost cannot partition the real buyer's equivalent paid offers",paidGap,0);
        check("the paid-offer census still accounts for its positive ghost input",paidBooks);
    }


    private static HousingMarket nativeMarket(Game g){return g.getSectors().realEstate().housingMarket();}
    private static void nativeCount(String label,double actual,double expected){
        check(label+" ("+actual+", expected "+expected+")",Double.isFinite(actual)&&Double.isFinite(expected)
                &&Math.abs(actual-expected)<=FamilyModel.packingRounding(Math.max(Math.abs(actual),Math.abs(expected))));
    }
    private static void nativeMoney(String label,double actual,double expected){
        check(label+" ("+actual+", expected "+expected+")",Double.isFinite(actual)&&Double.isFinite(expected)&&Math.abs(actual-expected)<=MoneyAudit.tolerance(Math.max(Math.abs(actual),Math.abs(expected))));
    }
    private static void nativeBuild(Game g,String name,long quantity){
        var template=LongPlaytest.template(g,name);var stack=g.getBuildingManager().getStack(template);long before=stack==null?0:stack.getUnderConstruction();
        check("native paid order succeeds: "+quantity+" "+name,LongPlaytest.build(g,name,quantity));
        stack=g.getBuildingManager().getStack(template);check("native order enters the work queue: "+name,stack!=null&&stack.getUnderConstruction()-before==quantity);
    }
    private static void nativeConstruction(Game g,String label){
        long completed=0;for(var event:g.getBuildLog().all())if(event.building.equals("House"))completed+=event.quantity;
        var stack=g.getBuildingManager().getStack(g.getBuildingManager().getTemplateByName("House"));
        System.out.println("   "+label+" construction: absolute month="+g.getMonth()+", elapsed="+(g.getMonth()-Game.FOUNDING_MONTH)
                +", completed House="+completed+", standing House="+stack.getQuantity()+", House sites="+stack.getUnderConstruction());
    }
    private static void nativeBook(Game g,String label){
        nativeConstruction(g,label);
        var market=nativeMarket(g);var state=market.forSave();var inventory=g.getBuildingManager().getHousingInventory();
        Set<HousingInventory.Key> standing=new HashSet<>();for(var stock:inventory.stock())standing.add(stock.key());
        check(label+": native clearing has the complete catalogue",state.month==g.getMonth()&&state.classes.size()==HousingRecipe.MAX_CLASSES);
        double total=0,placed=0,sponsored=0,stock=0,occupied=0,fundedDoors=0;
        Map<String,HousingChoice.Demand> census=new HashMap<>();for(var d:state.demand){census.put(d.key(),d);total+=d.count();}
        for(var c:state.classes){
            var key=new HousingInventory.Key(c.recipe,c.dwelling);double physical=0,funded=0,bills=0;
            for(var l:state.leases)if(l.home().equals(key)){physical+=l.count();funded+=l.funding().doors();bills+=l.bill();}
            stock+=c.homes;occupied+=physical;fundedDoors+=funded;
            if(standing.contains(key))check(label+": physical RE stock bounds "+key,c.occupied<=c.homes&&c.homes<=inventory.owned(key,HousingInventory.Owner.REAL_ESTATE));
            else check(label+": an unbuilt class has no occupied, funded or billed stock "+key,c.homes==0&&c.occupied==0&&physical==0&&funded==0&&bills==0);
            nativeCount(label+": class occupancy equals actual leases "+key,c.occupied,physical);
            nativeCount(label+": hosts retain exactly funded occupancy "+key,physical,funded);
            for(var l:state.leases)if(l.home().equals(key))nativeMoney(label+": contract bill follows its funding "+l.cell(),l.bill(),funded>0?l.funding().doors()*bills/funded:0);
        }
        for(var l:state.leases){
            placed+=l.households();sponsored+=l.funding().sponsored();
            nativeCount(label+": contract households retain their funding "+l.cell(),l.households(),l.funding().households());
            check(label+": lease has a real census cell "+l.cell(),census.containsKey(l.cell())&&!l.cell().endsWith("#pool"));
        }
        for(var d:state.demand){double n=state.leases.stream().filter(l->l.cell().equals(d.key())).mapToDouble(HousingChoice.Lease::households).sum();
            check(label+": placements stay inside the cell census "+d.key(),n<=d.count()+FamilyModel.packingRounding(d.count()));}
        nativeCount(label+": placed and unplaced close the actual census",placed+state.unplaced,total);
        nativeCount(label+": hosted households equal sponsored contracts",state.hosted,sponsored);
        nativeMoney(label+": the landlord bills only actual lease receipts",market.receipts(),g.getSectors().realEstate().getRentIncome());
        System.out.println("   "+label+" snapshot: absolute month="+g.getMonth()+", elapsed="+(g.getMonth()-Game.FOUNDING_MONTH)
                +", stock="+stock+", occupied doors="+occupied+", funded doors="+fundedDoors+", census="+total+", placed="+placed
                +", sponsored="+sponsored+", receipts="+market.receipts()+", current sharing="+state.sharing);
        for(var flow:state.sharing){
            var source=census.get(flow.source());var target=census.get(flow.target());
            check(label+": recorded sharing has its source and target census",source!=null&&target!=null);
            if(source!=null&&target!=null){
                nativeCount(label+": five singles leave per accepted group",source.count(),flow.sourceCount()-5*flow.groups());
                nativeCount(label+": each accepted group enters its target",target.count(),flow.targetCount()+flow.groups());
                nativeCount(label+": sharing conserves actual people",source.count()+5*target.count(),flow.sourceCount()+5*flow.targetCount());
                var cell=g.getHouseholdBalance().cellByKey(flow.source());
                check(label+": native sharing source is a real working single",cell instanceof WorkingHousehold w&&w.shape()==FamilyStructure.SINGLE_ADULT);
                if(cell instanceof WorkingHousehold w){
                    nativeCount(label+": family singles census commits the transfer",g.getFamilies().get(w.shape(),w.tier(),w.stage()),source.count());
                    nativeCount(label+": family shared census commits the transfer",g.getFamilies().get(FamilyStructure.SHARED_ADULTS,w.tier(),w.stage()),target.count());
                }
            }
        }
    }
    private static void nativeAudits(Game g,String label){
        var pools=g.getLastMoneyAudit();var households=g.getLastHouseholdsAudit();
        check(label+": both audits belong to the played month",pools!=null&&households!=null&&pools.month==g.getMonth()&&households.month==g.getMonth());
        if(pools!=null&&households!=null){
            check(label+": all money pools conserve",Math.abs(pools.residual)<=MoneyAudit.tolerance(Math.abs(pools.before)+Math.abs(pools.after)+pools.inflows+pools.outflows));
            check(label+": household money conserves",Math.abs(households.residual)<=MoneyAudit.tolerance(households.moved()+Math.abs(households.before)+Math.abs(households.after)));
        }
        nativeMoney(label+": no cash moves after the audit",g.getPostAuditDrift(),0);
    }
    private static void nativeArray(String label,double[] a,double[] b){
        boolean same=a.length==b.length;
        for(int i=0;same&&i<a.length;i++)same=Double.isFinite(a[i])&&Double.isFinite(b[i])
                &&Math.abs(a[i]-b[i])<=Math.min(.01,FamilyModel.packingRounding(Math.max(Math.abs(a[i]),Math.abs(b[i]))));
        check(label,same);
    }
    private static void nativePersisted(Game live,Game loaded,String label){
        var json=new com.google.gson.Gson();var a=live.getHouseholdBalance();var b=loaded.getHouseholdBalance();
        check(label+": persisted contracts, asks, actual sharing and hosting match exactly",json.toJson(nativeMarket(live).forSave()).equals(json.toJson(nativeMarket(loaded).forSave())));
        check(label+": native titles match exactly",json.toJson(live.getBuildingManager().getHousingInventory().forSave()).equals(json.toJson(loaded.getBuildingManager().getHousingInventory().forSave())));
        check(label+": persisted home positions match exactly",json.toJson(a.homePositionsForSave()).equals(json.toJson(b.homePositionsForSave())));
        nativeArray(label+": persisted family census matches",live.getFamilies().toSaveArray(),loaded.getFamilies().toSaveArray());
        nativeArray(label+": persisted population census matches",live.getCohorts().toSaveArray(),loaded.getCohorts().toSaveArray());
        nativeArray(label+": persisted household balances match",a.toSaveArray(),b.toSaveArray());
        nativeArray(label+": saved per-cell stocks and afterFixed match",a.toCellSaveArray(),b.toCellSaveArray());
    }
    /** Native production cause nearest the exact boundary control; the old class may also pass this city. */
    private static void nativeContinuation(){
        System.out.println("--- a paid catalogue town commits sponsored sharing, native save and three more months (HCT1) ---");
        java.io.PrintStream report=System.out;
        try(var quiet=new java.io.PrintStream(java.io.OutputStream.nullOutputStream())){
            // Only game narration is quiet; labeled assertions remain on the harness's report stream.
            Founding founding=Founding.named("HCT1 Native",Founding.Preset.WEALTHY,WorldEconomy.DEFAULT_MEAN_INFLATION).withUnfitted(false);
            GameFiles files=GameFiles.scratch("hct1-native-continuation");Game live=new Game(files,founding);
            System.setOut(quiet);live.newGame(founding);live.getAutoBuilder().setCashAnyway(true,live.getDecisions());live.getAutoBuilder().setOn(true,live.getDecisions());System.setOut(report);
            nativeBuild(live,"House",12);nativeBuild(live,"Convenience Store",3);nativeBuild(live,"Mixed Farm",2);
            long completed=0;
            System.setOut(quiet);int before=live.getMonth();int ran=live.simulateMonths(1);System.setOut(report);
            check("native bootstrap advances a full production month",ran==1&&live.getMonth()==before+1);
            for(var event:live.getBuildLog().all())if(event.month==live.getMonth()&&event.building.equals("House"))completed+=event.quantity;
            nativeBook(live,"native first clearing month "+live.getMonth());nativeAudits(live,"native first clearing month "+live.getMonth());
            var house=live.getBuildingManager().getTemplateByName("House");var stack=live.getBuildingManager().getStack(house);
            check("native first clearing has five actually completed paid houses and seven real House sites",live.getMonth()-Game.FOUNDING_MONTH==1&&completed==5&&stack.getQuantity()==5&&stack.getUnderConstruction()==7);
            var state=nativeMarket(live).forSave();check("native city caused current recorded five-person sharing",state.month==live.getMonth()&&!state.sharing.isEmpty());
            double acceptedSponsored=0;
            for(var flow:state.sharing){
                var target=state.leases.stream().filter(l->l.cell().equals(flow.target())).toList();double groups=target.stream().mapToDouble(HousingChoice.Lease::households).sum();
                System.out.println("   native shared target acceptance: "+flow+", accepted target households="+groups+", contracts="+target);
                check("new native shared target starts empty: "+flow.target(),flow.targetCount()==0&&flow.groups()>0);
                check("recorded native groups are the exact target contracts: "+flow.target(),groups==flow.groups());
                for(var lease:target){check("new shared target has its own exact sponsored funding and zero bill: "+lease.cell(),lease.bill()==0&&lease.funding().full()==0&&lease.funding().half()==0
                            &&lease.funding().sponsored()==lease.households()&&lease.count()==lease.households()/2);acceptedSponsored+=lease.funding().sponsored();}
            }
            System.out.println("   native new-target acceptance: sharing entries="+state.sharing.size()+", sponsored target households="+acceptedSponsored);
            check("native acceptance is caused in new shared target cells, beyond aggregate sponsorship (groups "+acceptedSponsored+")",acceptedSponsored>0);
            System.setOut(quiet);var saved=live.saveGame(10,"HCT1 native sponsored sharing");Game loaded=new Game(files);loaded.loadGameSave(10);System.setOut(report);
            check("whole native scratch slot-ten save succeeds",saved.whole());
            check("native catalogue-aware load accepts the actual city",loaded.getLoadFailure()==null&&loaded.getMonth()==live.getMonth());
            nativeBook(loaded,"native loaded month "+loaded.getMonth());nativePersisted(live,loaded,"native immediate load month "+live.getMonth());
            // The ordinary next player stage is identical on both; no unsaved settled bill is reconstructed on load.
            nativeBuild(live,"House",20);nativeBuild(loaded,"House",20);
            for(int i=0;i<3;i++){
                System.setOut(quiet);int liveBefore=live.getMonth(),loadedBefore=loaded.getMonth();int liveRan=live.simulateMonths(1),loadedRan=loaded.simulateMonths(1);System.setOut(report);
                check("live and loaded cities each settle native month "+(Game.FOUNDING_MONTH+i+2),liveRan==1&&loadedRan==1&&live.getMonth()==liveBefore+1&&loaded.getMonth()==loadedBefore+1&&live.getMonth()-Game.FOUNDING_MONTH==i+2);
                nativeBook(live,"native live month "+live.getMonth());nativeBook(loaded,"native loaded month "+loaded.getMonth());nativeAudits(live,"native live month "+live.getMonth());nativeAudits(loaded,"native loaded month "+loaded.getMonth());
                nativePersisted(live,loaded,"native next settled month "+live.getMonth());
                var a=live.getHouseholdBalance();var b=loaded.getHouseholdBalance();String month=" in month "+live.getMonth();
                for(var cell:a.cells())nativeMoney("both settled cities bill the same owner cell "+cell.key()+month,a.ownerBillOf(cell.key()),b.ownerBillOf(cell.key()));
                nativeMoney("both settled cities record the same owner bills"+month,a.homeBillsBilled(),b.homeBillsBilled());
                nativeMoney("both settled cities pay the same owner bills"+month,a.homeBillsPaid(),b.homeBillsPaid());
                nativeMoney("both settled cities leave the same unpaid owner bills"+month,a.homeBillsUnpaid(),b.homeBillsUnpaid());
                nativeMoney("settled live owner bills close"+month,a.homeBillsBilled(),a.homeBillsPaid()+a.homeBillsUnpaid());
                nativeMoney("settled loaded owner bills close"+month,b.homeBillsBilled(),b.homeBillsPaid()+b.homeBillsUnpaid());
            }
        }catch(RuntimeException failure){System.setOut(report);check("native production continuation completes: "+failure,false);}
        finally{System.setOut(report);}
    }

    public static void main(String[] args){
        normalResiduals();
        residualOutcomes();
        summaryLeaseVisits();
        emergencyRounding();
        emergencySharingCommit();
        emergencySharingControls();
        hostRoomRounding();
        groupingBoundaries();
        tenureFollowsThePeople();
        mixedContracts();
        paidExcessContracts();
        crowdedTotals();
        fractionalExcessBook();
        retainedHalfLeases();
        System.out.println("--- suitable placements before preferences; studios cannot take children ---");
        var family=d("family",1,4,2,0,100);var single=d("single",1,1,0,0,100);
        var studios=o("studio",100,2,40,1,0,false,10);var home=o("family",1,4,80,1,0,false,10);
        var r=clear(List.of(single,family),List.of(home,studios));
        near("all compatible households placed",r.unplaced(),0);near("child family receives family door",count(r,"family","family"),1);
        r=clear(List.of(d("family",10,4,2,0,100)),List.of(home,studios));
        near("compact surplus does not erase family shortage",r.unplaced(),9);near("children never assigned a studio",count(r,"family","studio"),0);

        System.out.println("--- full recurring budgets and premium vacancy ---");
        var premium=o("premium",10,6,240,1.4,150,false,90);
        var ordinary=o("ordinary",1,4,75,1,0,false,10);
        var poor=d("poor",1,4,2,0,50);var rich=d("rich",1,4,2,5,150);
        r=clear(List.of(poor,rich),List.of(premium,ordinary));
        near("ordinary home reserved for affordable household",count(r,"poor","ordinary"),1);
        near("wealthy family chooses space, finish and garden",count(r,"rich","premium"),1);
        near("unoccupied premium homes generate no bill",r.leases().stream().mapToDouble(HousingChoice.Lease::bill).sum(),100);
        r=clear(List.of(poor),List.of(premium));near("unaffordable vacancy has a reason",r.unaffordable(),1);
        var fee=new HousingChoice.Offer(premium.key(),1,6,4,240,1.4,150,false,40,20);
        r=clear(List.of(poor),List.of(fee));near("all recurring obligations count before a preference",r.unaffordable(),1);

        System.out.println("--- retired accessibility and retained incumbents ---");
        var retired=new HousingChoice.Demand("retired",1,1,0,true,3,false,100);
        var ground=o("ground",1,2,55,1,0,true,20);var upstairs=o("upstairs",1,2,75,1,0,false,20);
        r=clear(List.of(retired),List.of(ground,upstairs));near("known accessibility wins for retired household",count(r,"retired","ground"),1);
        r=HousingChoice.clear(List.of(retired),List.of(ground,upstairs),List.of(new HousingChoice.Lease("retired",upstairs.key(),1,20)),8);
        near("valid affordable incumbent remains",r.kept(),1);near("soft preference does not force a move",count(r,"retired","upstairs"),1);
        var dear=new HousingChoice.Offer(upstairs.key(),1,2,1,75,1,0,false,101,0);
        r=HousingChoice.clear(List.of(retired),List.of(ground,dear),r.leases(),9);
        near("unaffordable incumbent can move",count(r,"retired","ground"),1);

        System.out.println("--- rationed fractional demand and genuinely equivalent ties ---");
        var a=d("a",2,1,0,0,100);var b=d("b",6,1,0,0,100);
        r=clear(List.of(a,b),List.of(o("x",2,2,40,1,0,false,10),o("y",2,2,40,1,0,false,10)));
        near("equivalent demand split pro rata",count(r,"a",null),1);near("larger equivalent demand gets its share",count(r,"b",null),3);
        near("equivalent offers split pro rata",count(r,"a","x"),.5);
        var reversed=clear(List.of(b,a),List.of(o("y",2,2,40,1,0,false,10),o("x",2,2,40,1,0,false,10)));
        check("reversing input order changes no lease",r.leases().equals(reversed.leases()));
        r=clear(List.of(d("poor",2,1,0,0,0),d("funded",6,1,0,0,100)),List.of(o("free-host",4,2,40,1,0,false,0)));
        near("budgets give no priority on a genuinely free offer",count(r,"poor",null),1);
        near("otherwise equivalent free guests split pro rata",count(r,"funded",null),3);
        r=clear(List.of(d("fraction",.75,1,0,0,100)),List.of(o("x",.25,2,40,1,0,false,10)));
        near("partial placement is conserved",count(r,null,null),.25);near("remaining demand counted once",r.unplaced(),.5);
        var huge=clear(List.of(d("a",2e9,1,0,0,100),d("b",6e9,1,0,0,100)),List.of(o("x",2e9,2,40,1,0,false,10),o("y",2e9,2,40,1,0,false,10)));
        check("count scaling creates no additional assignment rows",huge.leases().size()==4);
        near("scaled equivalent allocation is still pro rata",count(huge,"a",null),1e9);
        List<HousingChoice.Demand> fractional=new ArrayList<>();
        for(int i=0;i<64;i++)fractional.add(d("fraction-"+i,.1*(i+1),1,0,0,100));
        r=clear(fractional,List.of(o("four",4,2,40,1,0,false,10)));
        check("decimal pro-rata quantities never exceed four physical homes",count(r,null,null)<=4);
        double total=fractional.stream().mapToDouble(HousingChoice.Demand::count).sum();
        check("decimal allocations and residual demand conserve the source",Math.abs(count(r,null,null)+r.unplaced()-total)<=FamilyModel.packingRounding(total));
        boolean first=false,second=false;
        for(int month=0;month<24;month++){
            var rotated=HousingChoice.clear(List.of(d("first",1,1,0,0,100),d("second",1,1,0,1,100)),List.of(o("one",1,2,40,1,0,false,10)),List.of(),month);
            first|=count(rotated,"first",null)>0;second|=count(rotated,"second",null)>0;
        }
        check("incomparable ties rotate across months without enum entitlement",first&&second);

        System.out.println("--- emergency crowding is explicit, suitable placements happen first ---");
        r=clear(List.of(d("large",1,6,3,0,100)),List.of(home));near("smaller family home is emergency crowding",r.crowded(),1);near("crowding still occupies one real door",count(r,null,null),1);
        r=clear(List.of(d("large",1,6,3,0,100)),List.of(studios));near("emergency never bypasses adults-only rule",count(r,null,null),0);
        var adult=d("adult",1,2,0,0,100);var large=d("large",1,6,4,0,100);
        var compact=o("compact",1,2,32,1,0,false,10);var smallerFamily=o("smaller-family",1,4,70,1,0,false,10);
        check("fixture adult softly prefers the family space",HousingChoice.score(adult,smallerFamily)>HousingChoice.score(adult,compact));
        r=clear(List.of(adult,large),List.of(smallerFamily,compact));
        near("residual emergency reassignment preserves one normal placement",r.suitable(),1);
        near("residual emergency reassignment places the large family",r.crowded(),1);
        near("soft adult preference cannot strand a compatible family",r.unplaced(),0);
        near("adult moves to the compact normal door",count(r,"adult","compact"),1);
        near("large family uses the undersized family door explicitly",count(r,"large","smaller-family"),1);
        var opposite=clear(List.of(large,adult),List.of(compact,smallerFamily));
        check("emergency reassignment is independent of input order",r.leases().equals(opposite.leases()));
        r=HousingChoice.clear(List.of(adult,large),List.of(smallerFamily,compact),
                List.of(new HousingChoice.Lease("adult",smallerFamily.key(),1,10)),7);
        near("emergency does not evict a valid incumbent",r.kept(),1);
        near("incumbent's family door stays occupied by that incumbent",count(r,"adult","smaller-family"),1);
        near("blocked family is counted when an incumbent cannot move",r.unplaced(),1);
        var staying=d("staying",100,1,0,0,100);var moving=d("moving",1,1,0,0,100);
        var occupied=o("occupied",100,2,40,1,0,false,10);var vacant=o("vacant",1,2,40,1,0,false,10);
        r=HousingChoice.clear(List.of(staying,moving),List.of(occupied,vacant),
                List.of(new HousingChoice.Lease("staying",occupied.key(),Math.nextDown(100.0),Math.nextDown(100.0)*10)),7);
        check("an incumbent's one-ULP remainder creates no extra normal mover",r.suitable()==1);
        check("rounding residual eligibility never invents an incumbent or a door",count(r,"staying",null)<=100&&count(r,null,null)<=101);
        nativeContinuation();
        System.out.println(fails==0?"HousingChoiceCheck: ALL PASSED":fails+" FAILED");if(fails>0)System.exit(1);
    }
}
