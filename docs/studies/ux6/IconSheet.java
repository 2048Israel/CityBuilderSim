import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingCatalog;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.ui.BuildingLook;
import ham.citybuildersim.ui.Palette;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The sheet of every building's icon, at 20 and 40 px in its own colour, as a page a browser draws (UX6).
 *
 *     java -cp "target/classes;$(cat target/classpath.txt)" docs/studies/ux6/IconSheet.java docs/studies/ux6/icons.html
 *
 * It reads BuildingLook, so a building added later is on it the next time it is run.
 */
public class IconSheet {

    static PrintStream out;

    public static void main(String[] args) throws Exception {
        List<BuildingsTemplate> all = new BuildingCatalog().load();
        Map<BuildingLook.Family, Map<String, List<BuildingsTemplate>>> by = new LinkedHashMap<>();
        for (BuildingLook.Family f : new BuildingLook.Family[] {BuildingLook.Family.CITY, BuildingLook.Family.MARKET, BuildingLook.Family.FOOD,
            BuildingLook.Family.METALS, BuildingLook.Family.MAKING, BuildingLook.Family.MATERIALS, BuildingLook.Family.ENERGY}) by.put(f, new LinkedHashMap<>());
        // the table's order first, which is the shades'; then whatever the table has no line for
        Map<Integer, BuildingsTemplate> left = new LinkedHashMap<>();
        for (BuildingsTemplate t : all) left.put(t.getId(), t);
        for (Map.Entry<Integer, String> e : BuildingLook.listed().entrySet()) {
            BuildingsTemplate t = left.remove(e.getKey());
            by.get(BuildingLook.family(t)).computeIfAbsent(e.getValue(), k -> new ArrayList<>()).add(t);
        }
        for (BuildingsTemplate t : left.values()) by.get(BuildingLook.family(t)).computeIfAbsent(BuildCard.group(t), k -> new ArrayList<>()).add(t);

        out = new PrintStream(Files.newOutputStream(Path.of(args[0])), false, StandardCharsets.UTF_8);
        out.print("<!doctype html><meta charset=utf-8><title>UX6: every building's icon</title><style>"
                + "body{margin:14px;background:" + Palette.PANEL + ";color:#a9b8c9;font:11px 'Segoe UI',sans-serif;width:1508px}"
                + "h2{font-size:14px;color:#e6edf3;margin:12px 0 6px;display:flex;align-items:center;gap:8px}h2 i{width:26px;height:12px;border-radius:2px}"
                + ".w{display:flex;flex-wrap:wrap;gap:8px}.g{background:" + Palette.RAISED + ";border-radius:6px;padding:6px 8px}"
                + ".g>b{display:block;color:#c9d4df;font-size:11px;margin-bottom:4px}.k{display:flex;flex-wrap:wrap;gap:4px}"
                + ".t{width:92px;text-align:center;line-height:12px;font-size:10px}.t svg{margin:2px 4px 4px;vertical-align:bottom}"
                + ".p{background:" + Palette.PANEL + ";border-radius:4px;padding:2px 0}</style>");
        int kinds = 0;
        for (var family : by.entrySet()) {
            if (family.getValue().isEmpty()) continue;
            out.print("<h2>" + html(family.getKey().label()));
            for (String c : family.getKey().steps()) out.print("<i style='background:" + c + "'></i>");
            out.print("</h2><div class=w>");
            for (var group : family.getValue().entrySet()) {
                out.print("<div class=g><b>" + html(group.getKey()) + "</b><div class=k>");
                for (BuildingsTemplate t : group.getValue()) {
                    out.print("<div class=t><div class=p>" + svg(t, 20) + svg(t, 40) + "</div>" + html(t.getName()) + "</div>");
                    kinds++;
                }
                out.print("</div></div>");
            }
            out.print("</div>");
        }
        out.close();
        System.out.println(kinds + " kinds");
    }

    static String svg(BuildingsTemplate t, int px) {
        BuildingLook.Look look = BuildingLook.of(t);
        return "<svg width=" + px + " height=" + px + " viewBox='0 0 24 24' fill=none stroke='" + look.colour()
                + "' stroke-width=2 stroke-linecap=round stroke-linejoin=round><path d='" + look.icon() + "'/></svg>";
    }

    static String html(String s) { return s.replace("&", "&amp;").replace("<", "&lt;"); }
}
