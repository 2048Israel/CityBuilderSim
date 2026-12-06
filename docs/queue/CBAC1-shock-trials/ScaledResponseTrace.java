import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

/** Scratch-only comparison: actual source snapshots, unchanged fixture methods, no city/save. */
public final class ScaledResponseTrace {
    static Object field(Object obj, String name) throws Exception {
        Class<?> type = obj instanceof Class<?> c ? c : obj.getClass();
        Field f = type.getDeclaredField(name); f.setAccessible(true);
        return f.get(obj instanceof Class<?> ? null : obj);
    }
    static Object call(Class<?> type, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = type.getDeclaredMethod(name, types); m.setAccessible(true);
        return m.invoke(null, args);
    }
    static Object invoke(Object object, String name, Class<?>[] types, Object... args) throws Exception {
        return object.getClass().getMethod(name,types).invoke(object,args);
    }
    static double value(Object object,String name,double... args) throws Exception {
        Class<?>[] types=new Class<?>[args.length];Arrays.fill(types,double.class);
        Object[] boxed=new Object[args.length];for(int i=0;i<args.length;i++)boxed[i]=args[i];
        return (Double)invoke(object,name,types,boxed);
    }
    static Object optional(Object object,String name,Object missing) throws Exception {
        try{return field(object,name);}catch(NoSuchFieldException ignored){return missing;}
    }
    static boolean bits(double a,double b){return Double.doubleToLongBits(a)==Double.doubleToLongBits(b);}
    static void trace(Class<?> check, Class<?> bankType, Path csv, String name,
                      String bank, double real, double fallen, int fallAt, int fallMonths, boolean stock) throws Exception {
        Object selected = Arrays.stream(bankType.getEnumConstants()).filter(x -> x.toString().equals(bank)).findFirst().orElseThrow();
        Object result = call(check, "economy", new Class<?>[]{bankType,double.class,double.class,int.class,int.class,boolean.class},
                selected,real,fallen,fallAt,fallMonths,stock);
        double[] core = (double[])field(result,"core"), dial = (double[])field(result,"dial"), estimate = (double[])field(result,"estimate");
        boolean[] stop = (boolean[])field(result,"atStop");
        int lastStop=-1,firstZero=-1,minMonth=0,stops=0; double sumCore=0,sumEstimate=0,sumDial=0;
        int tail=(Integer)field(check,"TAIL");
        Class<?> dmType=Class.forName("ham.citybuildersim.DebtManager",true,check.getClassLoader());
        Object dm=dmType.getConstructor().newInstance();
        double target=(Double)field(check,"TARGET"),neutral=(Double)field(dmType,"NEUTRAL_RATE");
        valueVoid(dm,"setInflationTarget",target);valueVoid(dm,"setPolicyRate",neutral);
        invoke(dm,"setAutopilot",new Class<?>[]{boolean.class},true);
        double currentCore=target,u=(Double)field(check,"NATURAL"),natural=u;
        double kappa=(Double)field(check,"KAPPA"),labourResponse=(Double)field(check,"LABOUR_RESPONSE"),labourReturn=(Double)field(check,"LABOUR_RETURN");
        double learning=(Double)field(dmType,"NEUTRAL_LEARNING"),legacyBand=(Double)field(check,"LEGACY_LABOUR_BAND"),legacyRelax=(Double)field(check,"LEGACY_RELAX");
        int mismatch=0,pureErrors=0,matureMonths=0,firstMature=-1,priceMoves=0;
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(csv.resolve(name+".csv")))) {
            out.println("run,month,core,annual_inflation,unemployment,old_trend,labour_gap,actual_dial_before,real_margin_before,requested_real_lean,half_requested_real_lean,estimate_before,response_before,episode_first_before,revised_before,gate_before,raw_rule,response_after,episode_first_after,gate_after,dial,estimate,at_stop,reference_core,reference_dial,reference_estimate,reference_stop,reference_bits_match");
            for (int i=0;i<core.length;i++) {
                if(bank.equals("FIXED"))valueVoid(dm,"setNeutralEstimate",neutral);
                double oldTrend=value(dm,"getUnemploymentTrend");
                if(stock)valueVoid(dm,"readLabour",u);
                double before=value(dm,"getNeutralEstimate"),beforeDial=value(dm,"getPolicyRate"),gap=value(dm,"getLabourGap");
                Object responseBefore=optional(dm,"responseRun",0),firstBefore=optional(dm,"responseFirstYear",Double.NaN);
                double raw=value(dm,"ruleRate",currentCore),margin=beforeDial-currentCore-value(dm,"neutralReal");
                double requested=value(dm,"ruleRate",currentCore)-value(dm,"neutralRate")-(currentCore-target);
                double miss=currentCore-target; // Standard fixture, its actual answeredMiss is called below.
                Class<?> strict=Class.forName("ham.citybuildersim.DebtManager$Strictness",true,check.getClassLoader());
                miss=(Double)call(dmType,"answeredMiss",new Class<?>[]{double.class,double.class,strict},currentCore,target,field(check,"STANDARD"));
                boolean corroborates=(Boolean)invoke(dm,"neutralEvidence",new Class<?>[]{double.class,double.class},miss,currentCore);
                double revised=value(dm,"revisedNeutral",currentCore,currentCore);
                double repeated=value(dm,"revisedNeutral",currentCore,currentCore);
                if(!bits(revised,repeated)||!bits(before,value(dm,"getNeutralEstimate"))||!responseBefore.equals(optional(dm,"responseRun",0))||!firstBefore.equals(optional(dm,"responseFirstYear",Double.NaN)))pureErrors++;
                double actualDial=value(dm,"ruleMonth",currentCore,0);
                boolean actualStop=!(raw>(Double)field(dmType,"MIN_POLICY_RATE")&&raw<(Double)field(dmType,"MAX_POLICY_RATE"));
                if(bank.equals("LEGACY_LABOUR")){
                    boolean contradicts=miss>0&&gap< -legacyBand||miss<0&&gap>legacyBand;
                    double next=actualStop?before:contradicts?before+legacyRelax*(neutral-before):before+learning*miss;
                    valueVoid(dm,"setNeutralEstimate",next);
                }
                if(bank.equals("FIXED"))valueVoid(dm,"setNeutralEstimate",neutral);
                if(actualStop&&corroborates&&bank.equals("LEARNS_AT_THE_FLOOR"))valueVoid(dm,"setNeutralEstimate",before+learning*miss);
                double after=value(dm,"getNeutralEstimate");
                int responseAfter=(Integer)optional(dm,"responseRun",0);
                boolean gateAfter=(Boolean)invoke(dm,"neutralEvidence",new Class<?>[]{double.class,double.class},miss,currentCore);
                if(Math.abs(responseAfter)==12){matureMonths++;if(firstMature<0)firstMature=i;}
                if(!stock&&!bits(before,after))priceMoves++;
                boolean match=bits(currentCore,core[i])&&bits(actualDial,dial[i])&&bits(after,estimate[i])&&actualStop==stop[i];
                if(!match)mismatch++;
                Object[] row={name,i,currentCore,currentCore,stock?u:Double.NaN,oldTrend,gap,beforeDial,margin,requested,.5*requested,before,responseBefore,firstBefore,revised,corroborates,raw,responseAfter,optional(dm,"responseFirstYear",Double.NaN),gateAfter,actualDial,after,actualStop,core[i],dial[i],estimate[i],stop[i],match};
                for(int j=0;j<row.length;j++){if(j>0)out.print(',');out.print(row[j]);}out.println();
                double actualReal=i>=fallAt&&i<fallAt+fallMonths?fallen:real;
                double realGap=actualReal-(actualDial-currentCore);
                currentCore+=kappa*realGap;
                if(stock)u=Math.max(0,Math.min(1,u-labourResponse*realGap+labourReturn*(natural-u)));
                if(stop[i]){lastStop=i;stops++;}
                if(firstZero<0 && dial[i]<=0)firstZero=i;
                if(core[i]<core[minMonth])minMonth=i;
                if(i>=core.length-tail){sumCore+=core[i];sumEstimate+=estimate[i];sumDial+=dial[i];}
            }
        }
        System.out.printf("VALIDATION %s fixtureRowMismatches=%d pureErrors=%d matureMonths=%d firstMature=%d noLabourEstimateMoves=%d%n",name,mismatch,pureErrors,matureMonths,firstMature,priceMoves);
        if(mismatch!=0||pureErrors!=0)throw new IllegalStateException("Actual manager trace differs from unchanged fixture or pure revision mutated state");
        System.out.printf(Locale.ROOT,"RESULT %s floor=%s stops=%d lastStop=%d firstZero=%d minMonth=%d minCore=%.17g tailCore=%.17g tailEstimate=%.17g tailDial=%.17g finalCore=%.17g finalEstimate=%.17g frozenMoved=%s estimateMoves=%s%n",
                name,field(result,"floorMonths"),stops,lastStop,firstZero,minMonth,core[minMonth],sumCore/tail,sumEstimate/tail,sumDial/tail,
                core[core.length-1],estimate[estimate.length-1],field(result,"frozenMoved"),field(result,"learning"));
    }
    static void valueVoid(Object object,String name,double value) throws Exception {
        invoke(object,name,new Class<?>[]{double.class},value);
    }
    static void sharedTrace(Class<?> check,Class<?> dmType,Path folder,String label) throws Exception {
        double target=(Double)field(check,"TARGET"),neutral=(Double)field(dmType,"NEUTRAL_RATE"),u=(Double)field(check,"NATURAL");
        for(int direction:new int[]{1,-1}){
            Object dm=call(check,"gated",new Class<?>[]{double.class,double.class},neutral,u);
            try(PrintWriter out=new PrintWriter(Files.newBufferedWriter(folder.resolve(label+"_SHARED_"+direction+".csv")))){
                out.println("run,month,phase,annual_inflation,actual_dial_before,real_margin_before,requested_real_lean,half_requested_real_lean,response_before,episode_first_before,estimate_before,response_after,episode_first_after,dial,estimate_after");
                int shock=(Integer)field(check,"PRICE_SHOCK_MONTHS"),quiet=(Integer)field(check,"QUIET_MONTHS");
                for(int m=0;m<shock+quiet;m++){
                    double annual=m<shock?target+direction*.01:target;
                    valueVoid(dm,"readLabour",u);
                    double before=value(dm,"getNeutralEstimate"),actualBefore=value(dm,"getPolicyRate"),margin=actualBefore-annual-value(dm,"neutralReal");
                    double requested=value(dm,"ruleRate",annual)-value(dm,"neutralRate")-(annual-target);
                    Object count=optional(dm,"responseRun",0),first=optional(dm,"responseFirstYear",Double.NaN);
                    double actual=value(dm,"ruleMonth",annual,0,annual);
                    Object[] row={label,m,m<shock?"shock":"quiet",annual,actualBefore,margin,requested,.5*requested,count,first,before,optional(dm,"responseRun",0),optional(dm,"responseFirstYear",Double.NaN),actual,value(dm,"getNeutralEstimate")};
                    for(int j=0;j<row.length;j++){if(j>0)out.print(',');out.print(row[j]);}out.println();
                }
            }
        }
    }
    static void run(Path root, Path parent, String label, Path managerClasses, String dependencies,boolean floorOnly) throws Exception {
        List<URL> urls=new ArrayList<>();
        urls.add(managerClasses.toUri().toURL());
        urls.add(root.resolve("control-classes").toUri().toURL());
        urls.add(parent.resolve("target/classes").toUri().toURL());
        urls.add(parent.resolve("src/main/resources").toUri().toURL());
        for(String path:dependencies.trim().split(";"))urls.add(Path.of(path).toUri().toURL());
        try(URLClassLoader loader=new URLClassLoader(urls.toArray(URL[]::new),ClassLoader.getPlatformClassLoader())) {
            Class<?> check=Class.forName("ham.citybuildersim.NeutralRateCheck",true,loader);
            Class<?> dm=Class.forName("ham.citybuildersim.DebtManager",true,loader);
            Class<?> bank=Class.forName("ham.citybuildersim.NeutralRateCheck$Bank",true,loader);
            for(String name:new String[]{"out","quiet"}){
                Field f=check.getDeclaredField(name);f.setAccessible(true);
                f.set(null,name.equals("out")?System.out:new PrintStream(java.io.OutputStream.nullOutputStream()));
            }
            System.out.println("MODEL "+label+" manager="+dm.getProtectionDomain().getCodeSource().getLocation()+" fixture="+check.getProtectionDomain().getCodeSource().getLocation());
            String[] sections=floorOnly?new String[]{"theFloor","theStockTrap"}:new String[]{"theEstimateAlone","theBareEconomy","theFloor","theLabourGate","theIndependentCounterexample","theStockTrap","theSharedPriceShock"};
            for(String method:sections){
                int before=(Integer)field(check,"fails"),asserted=(Integer)field(check,"asserted");
                call(check,method,new Class<?>[]{});
                System.out.printf("SECTION %s %s assertions=%d FAILED=%d%n",label,method,(Integer)field(check,"asserted")-asserted,(Integer)field(check,"fails")-before);
            }
            System.out.printf("TOTAL %s assertions=%s FAILED=%s%n",label,field(check,"asserted"),field(check,"fails"));
            Path csv=root.resolve("csv");
            double real=(Double)field(check,"TRUE_REAL"),fallen=(Double)field(check,"FALLEN_REAL"),past=(Double)field(check,"PAST_CEILING");
            int months=(Integer)field(check,"MONTHS"),at=(Integer)field(check,"FALL_AT"),duration=(Integer)field(check,"FALL_MONTHS");
            if(!floorOnly){
                trace(check,bank,csv,label+"_ORIGINAL_BARE_OWN","OWN",real,real,months,0,false);
                trace(check,bank,csv,label+"_ORIGINAL_BARE_FIXED","FIXED",real,real,months,0,false);
                trace(check,bank,csv,label+"_ORIGINAL_BARE_CEILING","OWN",past,past,months,0,false);
            }
            trace(check,bank,csv,label+"_ORIGINAL_FLOOR_OWN","OWN",real,fallen,at,duration,false);
            trace(check,bank,csv,label+"_ORIGINAL_FLOOR_LEARNS","LEARNS_AT_THE_FLOOR",real,fallen,at,duration,false);
            trace(check,bank,csv,label+"_STOCK_LEGACY","LEGACY_LABOUR",real,fallen,at,duration,true);
            trace(check,bank,csv,label+"_STOCK_OWN","OWN",real,fallen,at,duration,true);
            trace(check,bank,csv,label+"_STOCK_LEARNS","LEARNS_AT_THE_FLOOR",real,fallen,at,duration,true);
            if(!floorOnly)sharedTrace(check,dm,csv,label);
        }
    }
    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        Path root=Path.of(args[0]),parent=Path.of(args[1]);
        String dependencies=Files.readString(parent.resolve("target/classpath.txt"));
        boolean floorOnly=args.length>2&&args[2].equals("floor-only");
        run(root,parent,"CONTROL",root.resolve("control-classes"),dependencies,floorOnly);
        run(root,parent,"SCALED_CANDIDATE",root.resolve("candidate-classes"),dependencies,floorOnly);
    }
}
