package ham.citybuildersim.ui;

import ham.citybuildersim.BuildingVisual;
import ham.citybuildersim.CityMap;
import ham.citybuildersim.DistrictPicture;
import ham.citybuildersim.Game;
import ham.citybuildersim.LandGrid;
import ham.citybuildersim.World;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;

/**
 * The menu's night photograph of an Earth city (GLB1-A).
 *
 * WHY: the mock-up lit a screenshot by its colours. A save can find any
 * page open, the camera far away and even the centre's plans undrawn.
 * Keep just the map's current far pictures or the same shares the far
 * view uses without a picture. All terrain reads and drawing can then
 * run away from the screen, even after the city has closed.
 */
final class NightMap {
    /** Size of the photograph on disk, also the menu reader's bound. */
    static final int WIDTH = 1440, HEIGHT = 810;

    /** Two districts each way from the founding district keep individual blocks visible even in a metropolis. */
    private static final int FIELD = 5 * World.DISTRICT;

    private record Area(int x, int y, DistrictPicture picture, double[] shares, int step) { }

    private final World.Key key;
    private final long west, north;
    private final int siteX, siteY;
    /** An owned district, an owned tile or the flags of a partially owned tile. */
    private record Patch(int x, int y, int size, boolean[] flags) { }
    private final List<Patch> owned = new ArrayList<>();
    private final List<Area> areas;

    /** Between frames. Never ask for a map, a plan or a picture to be made for a save. */
    static NightMap capture(Game g) {
        if (g == null || !g.hasCityMap() || !g.getFounding().isOnEarth()) return null;
        CityMap map = g.getCityMap();
        return map.land() == null ? null : new NightMap(map);
    }

    private NightMap(CityMap map) {
        key = map.worldKey();
        long x = map.land().siteX(), y = map.land().siteY();
        west = (x / World.DISTRICT - 2) * World.DISTRICT;
        north = (y / World.DISTRICT - 2) * World.DISTRICT;
        siteX = (int) (x - west);
        siteY = (int) (y - north);
        LandGrid grid = map.land().grid();

        List<Area> near = new ArrayList<>();
        for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) {
            CityMap.District d = map.district(dx, dy);
            if (d == null) continue;
            DistrictPicture picture = map.pictureIfCurrent(d);
            if (picture == null && d.usedCells() == 0) continue;
            long[] origin = map.originOf(d);
            // A village may be smaller than a handful of picture pixels.
            // Keep its shares too in case none of the samples caught a building.
            int step = Math.clamp((int) (Math.sqrt(d.usedCells()) / 10), 1, DistrictPicture.PLOTS_A_PIXEL);
            double[] shares = picture == null || (step < DistrictPicture.PLOTS_A_PIXEL && d.usedCells() > 0)
                    ? DistrictPicture.shares(d, map.types()) : null;
            int left = (int) (origin[0] - west), top = (int) (origin[1] - north);
            holdings(grid, left, top, World.DISTRICT);
            near.add(new Area(left, top, picture, shares, step));
        }
        areas = List.copyOf(near);
    }

    // The quadtree answers only for the district being drawn. At most 25 districts of
    // 8 by 8 tiles, even when the purchase log spans thousands of distant districts.
    private void holdings(LandGrid grid, int x, int y, int size) {
        int level = Integer.numberOfTrailingZeros(size);
        long bx = (west + x) >> level, by = (north + y) >> level;
        int cover = grid.cover(level, bx, by);
        if (cover == LandGrid.NONE) return;
        if (cover == LandGrid.ALL) {
            owned.add(new Patch(x, y, size, null));
        } else if (size == World.TILE) {
            boolean[] flags = new boolean[size * size];
            grid.tileFlags(bx, by, flags);
            owned.add(new Patch(x, y, size, flags));
        } else {
            for (int dy = 0; dy < size; dy += World.TILE)
                for (int dx = 0; dx < size; dx += World.TILE)
                    holdings(grid, x + dx, y + dy, World.TILE);
        }
    }

    /** The worker. All scratch belongs to this one exposure. */
    BufferedImage paint() {
        byte[] plots = new byte[FIELD * FIELD];
        for (Patch patch : owned) {
            for (int y = 0; y < patch.size; y++) {
                int at = (patch.y + y) * FIELD + patch.x;
                if (patch.flags == null) Arrays.fill(plots, at, at + patch.size, (byte) -1);
                else for (int x = 0; x < patch.size; x++)
                    if (patch.flags[y * patch.size + x]) plots[at + x] = -1;
            }
        }
        for (Area a : areas) blocks(plots, a);

        // Centre the built plots in the space beside the menu. A new
        // settlement gets a closer view, an empty site its surrounding coast.
        int count = 0;
        for (byte plot : plots) if (plot > 0) count++;
        int unit = count == 0 ? 22 : Math.clamp(Math.round(Math.sqrt(count) / 12), 2, 46);
        // A wide river or harbour may cross the founding district. Centre on one shore,
        // measuring density inside the photograph's field of view even for a tiny village.
        int tile = Math.min(World.TILE, Integer.highestOneBit(unit * 2)), side = FIELD / tile;
        int[] neighbourhood = new int[side * side];
        for (int i = 0; i < plots.length; i++) {
            if (plots[i] <= 0) continue;
            int x = i % FIELD / tile, y = i / FIELD / tile;
            for (int row = Math.max(y - 1, 0); row <= Math.min(side - 1, y + 1); row++) {
                for (int col = Math.max(x - 1, 0); col <= Math.min(side - 1, x + 1); col++) neighbourhood[row * side + col]++;
            }
        }
        // Two separate villages can average to open sea. Frame the busiest neighbourhood.
        int centre = 0;
        for (int i = 1; i < neighbourhood.length; i++) if (neighbourhood[i] > neighbourhood[centre]) centre = i;
        int cx = centre % side * tile + tile / 2, cy = centre / side * tile + tile / 2;
        long sx = 0, sy = 0;
        int near = 0;
        for (int y = Math.max(0, cy - tile * 3 / 2); y < Math.min(FIELD, cy + tile * 3 / 2); y++) {
            for (int x = Math.max(0, cx - tile * 3 / 2); x < Math.min(FIELD, cx + tile * 3 / 2); x++) {
                if (plots[y * FIELD + x] > 0) { sx += x; sy += y; near++; }
            }
        }
        cx = near == 0 ? siteX : (int) (sx / near);
        cy = near == 0 ? siteY : (int) (sy / near);
        int w = unit * 16, h = unit * 9;
        int left = Math.clamp(cx - w * 65 / 100, 0, FIELD - w);
        int top = Math.clamp(cy - h / 2, 0, FIELD - h);
        ground(plots, left, top, w, h);
        return expose(plots, left, top, w, h);
    }

    /** One code per picture pixel, clipped to the actual holdings even for a district drawn from shares. */
    private void blocks(byte[] plots, Area a) {
        DistrictPicture p = a.picture;
        if (p != null && a.shares != null) {
            int[] counts = p.counts();
            if (counts[DistrictPicture.GROUND] == DistrictPicture.PIXELS) p = null;
        }
        int step = p == null ? a.step : DistrictPicture.PLOTS_A_PIXEL;
        SplittableRandom draw = new SplittableRandom(key.seed() ^ ((west + a.x) << 32) ^ (north + a.y));
        for (int y = 0; y < World.DISTRICT; y += step) {
            for (int x = 0; x < World.DISTRICT; x += step) {
                int code = p != null ? p.codeAtPlot(x, y) : DistrictPicture.pick(a.shares, draw.nextDouble());
                if (code == DistrictPicture.GROUND) continue;
                int end = Math.min(x + step, World.DISTRICT);
                for (int j = y; j < Math.min(y + step, World.DISTRICT); j++) {
                    int row = (a.y + j) * FIELD + a.x;
                    for (int i = x; i < end; i++) if (plots[row + i] < 0) plots[row + i] = (byte) code;
                }
            }
        }
    }

    /** The shore cuts through a block plot by plot. Negative entries now name the ground, positive ones the city. */
    private void ground(byte[] plots, int left, int top, int w, int h) {
        World world = World.of(key);
        int side = World.TILE;
        byte[] cover = new byte[side * side], relief = new byte[side * side];
        for (int y = top / side * side; y < top + h; y += side) {
            for (int x = left / side * side; x < left + w; x += side) {
                long tx = (west + x) / side, ty = (north + y) / side;
                world.tileTerrain(tx, ty, cover);
                world.tileRelief(tx, ty, relief);
                for (int i = 0; i < cover.length; i++) {
                    int at = (y + i / side) * FIELD + x + i % side;
                    if (plots[at] <= 0 || !World.buildable(cover[i], relief[i])) {
                        plots[at] = (byte) ~(cover[i] | relief[i] << 4);
                    }
                }
            }
        }
    }

    private static int terrain(int ground) {
        int colour = switch (ground & 15) {
            case World.SALT -> 0x0c1b36;
            case World.SHALLOW -> 0x10294d;
            case World.FRESH -> 0x142d54;
            case World.SAND -> 0x424151;
            case World.DESERT -> 0x383542;
            case World.ICE -> 0x47566b;
            case World.FOREST -> 0x1b2933;
            default -> 0x293245;
        };
        return colour + (ground >> 4) * 0x050505;
    }

    /** Roof colour, window colour and chance of a light in a square of two pixels. */
    private enum Light {
        HOME(0x453530, 0xffc46b, .105), OFFICE(0x333c50, 0xfff0c8, .17),
        SHOP(0x422735, 0xff8fb4, .12), WORKS(0x2b294b, 0xc9b6ff, .042),
        PORT(0x153542, 0x7df0e2, .038), STREET(0x343746, 0xffd79a, .033),
        FIELD(0x242f32, 0xf4cf93, .004);

        final int roof, lamp;
        final double chance;

        Light(int roof, int lamp, double chance) {
            this.roof = roof;
            this.lamp = lamp;
            this.chance = chance;
        }

        static Light of(int code) {
            return switch (code) {
                case DistrictPicture.FIRST_CLASS + BuildingVisual.HOME, DistrictPicture.FLATS -> HOME;
                case DistrictPicture.FIRST_CLASS + BuildingVisual.SHOP -> SHOP;
                case DistrictPicture.FIRST_CLASS + BuildingVisual.OFFICE,
                     DistrictPicture.FIRST_CLASS + BuildingVisual.HEALTH,
                     DistrictPicture.FIRST_CLASS + BuildingVisual.SCHOOL -> OFFICE;
                case DistrictPicture.FIRST_CLASS + BuildingVisual.TRANSPORT,
                     DistrictPicture.TERMINAL, DistrictPicture.TANKS -> PORT;
                case DistrictPicture.FIRST_CLASS + BuildingVisual.FARM, DistrictPicture.STAND -> FIELD;
                case DistrictPicture.PAVED, DistrictPicture.HIGHWAY, DistrictPicture.RAIL -> STREET;
                default -> WORKS;
            };
        }
    }

    private BufferedImage expose(byte[] plots, int left, int top, int w, int h) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        int[] rgb = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        int block = DistrictPicture.PLOTS_A_PIXEL;
        for (int y = 0; y < HEIGHT; y++) {
            int py = top + y * h / HEIGHT;
            boolean row = py % block == 0 && (y - 1) * h / HEIGHT < py - top;
            for (int x = 0; x < WIDTH; x++) {
                int px = left + x * w / WIDTH;
                int code = plots[py * FIELD + px];
                boolean gap = row || px % block == 0 && (x - 1) * w / WIDTH < px - left;
                rgb[y * WIDTH + x] = code < 0 ? terrain(~code) : gap ? 0x1a2230 : Light.of(code).roof;
            }
        }
        // Bloom after painting the roofs, so the light can spill over a quay.
        SplittableRandom draw = new SplittableRandom(key.seed());
        for (int j = 2; j < HEIGHT - 3; j += 2) {
            for (int i = 2; i < WIDTH - 3; i += 2) {
                int x = i + draw.nextInt(2), y = j + draw.nextInt(2);
                int code = plots[(top + y * h / HEIGHT) * FIELD + left + x * w / WIDTH];
                if (code <= 0) continue;
                Light light = Light.of(code);
                if (draw.nextDouble() < light.chance) glow(rgb, y * WIDTH + x, light.lamp, draw.nextInt(150, 256));
            }
        }
        return image;
    }

    private static void glow(int[] rgb, int centre, int colour, int strength) {
        for (int y = -2; y <= 2; y++) {
            for (int x = -2; x <= 2; x++) {
                int at = centre + y * WIDTH + x;
                int weight = strength / (1 + 3 * (x * x + y * y));
                int under = rgb[at];
                int r = ((under >> 16) * (256 - weight) + (colour >> 16) * weight) >> 8;
                int g = ((under >> 8 & 255) * (256 - weight) + (colour >> 8 & 255) * weight) >> 8;
                int b = ((under & 255) * (256 - weight) + (colour & 255) * weight) >> 8;
                rgb[at] = r << 16 | g << 8 | b;
            }
        }
    }
}
