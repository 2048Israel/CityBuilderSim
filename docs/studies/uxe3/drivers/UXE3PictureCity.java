package ham.citybuildersim;

import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.PanelBench;
import java.util.List;

/** The regression's same debt-bearing cities, shared unchanged by both picture classpaths. */
public final class UXE3PictureCity {
    public record City(Game game, PanelBench bench) { }
    public static City make(boolean big) throws Exception {
        DrawnEdgeCheck.fresh();
        if (big) DrawnEdgeCheck.millions();
        for (double[] size : DrawnEdgeCheck.WINDOWS) {
            DrawnEdgeCheck.b.frame.size(size[0], size[1]);
            DrawnEdgeCheck.charts("picture fixture");
            DrawnEdgeCheck.toast("picture fixture");
        }
        Game g=DrawnEdgeCheck.g;
        FollowBench.fx(() -> {
            for(int i=0;i<2;i++)g.getDebtManager().addLongTermBond(1000,120,g.getMonth()-12,.05);
            return null;
        });
        System.out.println("CITY big="+big+" month="+g.getMonth()+" people="+g.getCohorts().total()+" face="+g.getCityDebt());
        return new City(g,DrawnEdgeCheck.b);
    }
}