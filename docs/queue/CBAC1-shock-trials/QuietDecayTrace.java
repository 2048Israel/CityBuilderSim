import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

/** Scratch-only comparison: actual source snapshots, unchanged fixture methods, no city/save. */
public final class QuietDecayTrace {
    static Object field(Object obj, String name) throws Exception {
        Class<?> type = obj instanceof Class<?> c ? c : obj.getClass();
        Field f = type.getDeclaredField(name); f.setAccessible(true);
        return f.get(obj instanceof Class<?> ? null : obj);
    }
    static Object call(Class<?> type, String name, Class<?>[] types, Object... args) throws Exception {
        Method m = type.getDeclaredMethod(name, types); m.setAccessible(true);
        return m.invoke(null, args);
    }
    static void trace(Class<?> check, Class<?> bankType, Path csv, String name,
                      String bank, double real, double fallen, int fallAt, int fallMonths, boolean stock) throws Exception {
        Object selected = Arrays.stream(bankType.getEnumConstants()).filter(x -> x.toString().equals(bank)).findFirst().orElseThrow();
        Object result = call(check, "economy", new Class<?>[]{bankType,double.class,double.class,int.class,int.class,boolean.class},
                selected,real,fallen,fallAt,fallMonths,stock);
        double[] core = (double[])field(result,"core"), dial = (double[])field(result,"dial"), estimate = (double[])field(result,"estimate");
        boolean[] stop = (boolean[])field(result,"atStop");
        int lastStop=-1,firstZero=-1,minMonth=0,stops=0; double sumCore=0,sumEstimate=0,sumDial=0;
        int tail=(Integer)field(check,"TAIL");
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(csv.resolve(name+".csv")))) {
            out.println("run,month,core,dial,estimate,at_stop");
            for (int i=0;i<core.length;i++) {
                out.printf(Locale.ROOT,"%s,%d,%.17g,%.17g,%.17g,%s%n",name,i,core[i],dial[i],estimate[i],stop[i]);
                if(stop[i]){lastStop=i;stops++;}
                if(firstZero<0 && dial[i]<=0)firstZero=i;
                if(core[i]<core[minMonth])minMonth=i;
                if(i>=core.length-tail){sumCore+=core[i];sumEstimate+=estimate[i];sumDial+=dial[i];}
            }
        }
        System.out.printf(Locale.ROOT,"RESULT %s floor=%s stops=%d lastStop=%d firstZero=%d minMonth=%d minCore=%.17g tailCore=%.17g tailEstimate=%.17g tailDial=%.17g finalCore=%.17g finalEstimate=%.17g frozenMoved=%s estimateMoves=%s%n",
                name,field(result,"floorMonths"),stops,lastStop,firstZero,minMonth,core[minMonth],sumCore/tail,sumEstimate/tail,sumDial/tail,
                core[core.length-1],estimate[estimate.length-1],field(result,"frozenMoved"),field(result,"learning"));
    }
    static void run(Path root, Path parent, String label, Path managerClasses, String dependencies) throws Exception {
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
            for(String method:new String[]{"theEstimateAlone","theBareEconomy","theFloor","theLabourGate","theIndependentCounterexample","theStockTrap","theSharedPriceShock"}){
                int before=(Integer)field(check,"fails"),asserted=(Integer)field(check,"asserted");
                call(check,method,new Class<?>[]{});
                System.out.printf("SECTION %s %s assertions=%d FAILED=%d%n",label,method,(Integer)field(check,"asserted")-asserted,(Integer)field(check,"fails")-before);
            }
            System.out.printf("TOTAL %s assertions=%s FAILED=%s%n",label,field(check,"asserted"),field(check,"fails"));
            Path csv=root.resolve("csv");
            double real=(Double)field(check,"TRUE_REAL"),fallen=(Double)field(check,"FALLEN_REAL"),past=(Double)field(check,"PAST_CEILING");
            int months=(Integer)field(check,"MONTHS"),at=(Integer)field(check,"FALL_AT"),duration=(Integer)field(check,"FALL_MONTHS");
            trace(check,bank,csv,label+"_ORIGINAL_BARE_OWN","OWN",real,real,months,0,false);
            trace(check,bank,csv,label+"_ORIGINAL_BARE_FIXED","FIXED",real,real,months,0,false);
            trace(check,bank,csv,label+"_ORIGINAL_BARE_CEILING","OWN",past,past,months,0,false);
            trace(check,bank,csv,label+"_ORIGINAL_FLOOR_OWN","OWN",real,fallen,at,duration,false);
            trace(check,bank,csv,label+"_ORIGINAL_FLOOR_LEARNS","LEARNS_AT_THE_FLOOR",real,fallen,at,duration,false);
            trace(check,bank,csv,label+"_STOCK_LEGACY","LEGACY_LABOUR",real,fallen,at,duration,true);
            trace(check,bank,csv,label+"_STOCK_OWN","OWN",real,fallen,at,duration,true);
            trace(check,bank,csv,label+"_STOCK_LEARNS","LEARNS_AT_THE_FLOOR",real,fallen,at,duration,true);
        }
    }
    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT);
        Path root=Path.of(args[0]),parent=Path.of(args[1]);
        String dependencies=Files.readString(parent.resolve("target/classpath.txt"));
        run(root,parent,"CONTROL",root.resolve("control-classes"),dependencies);
        run(root,parent,"QUIET_CANDIDATE",root.resolve("candidate-classes"),dependencies);
    }
}
