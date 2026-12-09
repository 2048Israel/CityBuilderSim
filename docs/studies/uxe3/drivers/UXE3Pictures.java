package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Native-window snapshots through PagePictures, with actual figure-cell measurements. */
public final class UXE3Pictures {
    static final int[][] SIZES={{1536,864},{1536,960}};
    static void cells(FrameBench b) throws Exception {
        System.out.println("WINGS "+EdgeBench.wings(b).stream().map(java.util.Arrays::toString).toList());
        b.read(() -> {
            FrameBench.walk(b.ui.frame.console.wings,n -> {
                if(!(n instanceof BottomConsole.Lines block)||!PagePictures.shown(n))return;
                VBox cell=(VBox)n.getParent();
                List<String> words=new ArrayList<>();
                FrameBench.walk(block,k -> {if(k instanceof Label l)words.add(l.getText()+" pref="+l.prefWidth(-1));});
                System.out.println("CELL "+words+" blockPref="+block.prefWidth(-1)+" cellPref="+cell.prefWidth(-1)+" min="+cell.minWidth(-1)
                    +" insets="+cell.getInsets()+" bounds="+cell.localToScene(cell.getLayoutBounds()));
            });
            return null;
        });
    }
    public static void main(String[] args) throws Exception {
        System.out.println("UXE3 pictures PID "+ProcessHandle.current().pid());
        System.setProperty("prism.order","sw");
        String cannot=FrameBench.startJavaFx();if(cannot!=null)throw new IllegalStateException(cannot);
        try {
            for(boolean big:List.of(false,true)) {
                var city=UXE3PictureCity.make(big);FrameBench frame=city.bench().frame;
                try {
                    for(int[] size:SIZES) {
                        frame.size(size[0],size[1]);frame.open("ground",null,null);
                        if(EdgeBench.consoleFolded(frame))EdgeBench.consoleFold(frame);
                        EdgeBench.quickOn(frame,false);
                        cells(frame);
                        System.out.println("FAULTS "+EdgeBench.wingFaults(frame));
                        FollowBench.fx(() -> {
                            Field field=FrameBench.class.getDeclaredField("stage");field.setAccessible(true);
                            PagePictures.g=city.game();PagePictures.ui=frame.ui;PagePictures.stage=(Stage)field.get(frame);
                            return null;
                        });
                        PagePictures.shoot(args[1]+"-map-"+(big?"millions":"young")+"-"+size[0]+"x"+size[1],Path.of(args[0]).toFile());
                    }
                } finally {frame.shut();}
            }
            System.exit(0);
        } catch(Throwable t){t.printStackTrace();System.exit(1);}
    }
}
