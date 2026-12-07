package ham.citybuildersim;

import java.nio.file.Path;

/**
 * Scratch, not in the build (batch CL7): seed 1's industry ring measured on a kept playtest city (-Dplaytest.keep),
 * every district planned through the map's own chain as the playtest's watch plans it (LongPlaytest.layoutSnapshot),
 * then: the watch's ring (LongPlaytest.layoutRingOf, the packed boxes left out); the same with the packed boxes
 * counted; the packed boxes by band; and each district's cells, boxes and those left out by band. The variants are
 * DistrictPlan's switches: -Dcl7.a=false turns HOMES ON AN ESTATE'S LEFTOVER off (main's plan), -Dcl7.b=true places the left-out again on ground bought. It reads the copy and
 * never writes it.
 *
 *   java -cp "<scratch>;<classes>;<jars>" ham.citybuildersim.CL7Probe <keep root> [slot]
 */
public class CL7Probe {
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        int slot = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        DistrictPlan.homesOnEstates = Boolean.parseBoolean(System.getProperty("cl7.a", "true"));
        DistrictPlan.leftOutOnBought = Boolean.parseBoolean(System.getProperty("cl7.b", "false"));
        java.io.PrintStream real = System.out;
        System.setOut(new java.io.PrintStream(java.io.OutputStream.nullOutputStream()));
        Game g;
        try {
            g = new Game(new GameFiles(root.resolve("data"), root.resolve("no-legacy")));
            g.run();
            g.loadGame(slot);
        } finally {
            System.setOut(real);
        }
        CityMap m = g.getCityMap();
        long t0 = System.nanoTime();
        LongPlaytest.layoutSnapshot(m);
        double ms = (System.nanoTime() - t0) / 1e6;
        double[] r = LongPlaytest.layoutRingOf(m);
        System.out.printf("month %d, %d districts, homesOnEstates %s, leftOutOnBought %s, planned in %.0f ms%n", g.getMonth(), m.districts().size(), DistrictPlan.homesOnEstates, DistrictPlan.leftOutOnBought, ms);
        System.out.printf("the watch's ring: homes %.2f km (%.0f), industry %.2f km (%.0f), outer %.2f km (%.0f) -> %s%n",
                r[0], r[1], r[2], r[3], r[4], r[5], r[3] > 0 && r[1] > 0 && r[2] > r[0] ? "RED" : "green");
        BuildingVisual.Type[] types = m.types();
        double[][] dist = new double[2][3];
        long[][] n = new long[2][3];
        StringBuilder per = new StringBuilder();
        for (CityMap.District d : m.districts()) {
            CityMap.Drawn dr = m.drawnOf(d);
            if (dr == null) continue;
            DistrictPlan.Input in = m.planInputHere(d);
            long[][] dn = new long[2][3];
            double[] dd = new double[3];
            for (int k = 0; k < CityMap.TILES; k++) {
                int[] bx = dr.boxes[k];
                if (bx == null) continue;
                long tx = (long) (k % CityMap.TILES_A_SIDE) * World.TILE, ty = (long) (k / CityMap.TILES_A_SIDE) * World.TILE;
                for (int b : bx) {
                    int p = (b & CityMap.PACKED_BIT) != 0 ? 1 : 0;
                    int type = b >>> CityMap.BOX_TYPE_SHIFT;
                    BuildingVisual.Type t = type < types.length ? types[type] : null;
                    if (t == null) continue;
                    int bw = ((b >> 10) & 31) + 1, bh = ((b >> 15) & 31) + 1;
                    int band = LongPlaytest.layoutBand(t);
                    double km = Math.hypot(tx + (b & 31) + bw / 2.0 - in.hubX, ty + ((b >> 5) & 31) + bh / 2.0 - in.hubY) * World.PLOT_M / 1000;
                    dist[p][band] += km;
                    n[p][band]++;
                    dn[p][band]++;
                    if (p == 0) dd[band] += km;
                }
            }
            DistrictPlan pl = DistrictPlan.make(m.planInput(d));
            long[] over = new long[3];
            for (int t = 0; t < pl.overflow.length; t++) if (pl.overflow[t] > 0 && types[t] != null) over[LongPlaytest.layoutBand(types[t])] += pl.overflow[t];
            per.append(String.format("  (%d,%d): cells %d (homes %d); placed h/i/o %d/%d/%d at %.2f/%.2f/%.2f km; packed h/i/o %d/%d/%d; left out h/i/o %d/%d/%d%n",
                    d.dx, d.dy, pl.cellsOpen, pl.homesCells, dn[0][0], dn[0][1], dn[0][2],
                    dn[0][0] > 0 ? dd[0] / dn[0][0] : 0, dn[0][1] > 0 ? dd[1] / dn[0][1] : 0, dn[0][2] > 0 ? dd[2] / dn[0][2] : 0,
                    dn[1][0], dn[1][1], dn[1][2], over[0], over[1], over[2]));
        }
        System.out.printf("packed at the edge by band: homes %d at %.2f km, industry %d at %.2f km, outer %d at %.2f km%n",
                n[1][0], n[1][0] > 0 ? dist[1][0] / n[1][0] : 0, n[1][1], n[1][1] > 0 ? dist[1][1] / n[1][1] : 0, n[1][2], n[1][2] > 0 ? dist[1][2] / n[1][2] : 0);
        double[] all = new double[3];
        for (int b = 0; b < 3; b++) all[b] = (n[0][b] + n[1][b]) > 0 ? (dist[0][b] + dist[1][b]) / (n[0][b] + n[1][b]) : 0;
        System.out.printf("the ring with the packed counted: homes %.2f km (%d), industry %.2f km (%d), outer %.2f km (%d)%n",
                all[0], n[0][0] + n[1][0], all[1], n[0][1] + n[1][1], all[2], n[0][2] + n[1][2]);
        int[] pk = m.packedCounts();
        System.out.printf("packedCounts: %,d (%,d drawn smaller, %,d with no ground)%n", pk[0], pk[1], pk[2]);
        System.out.print(per);
        System.exit(0);
    }
}
