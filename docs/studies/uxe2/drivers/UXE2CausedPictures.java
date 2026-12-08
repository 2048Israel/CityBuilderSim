package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

/** Scratch real-window picture driver; no production instrumentation or simulation after the seeds. */
public final class UXE2CausedPictures {
    private UXE2CausedPictures() { }
    static final int[][] SIZES={{1536,864},{1920,1080}};

    static <T extends Node> T find(Node root,Class<T> type) {
        Node[] result={null};
        FrameBench.walk(root,n -> {if(result[0]==null&&type.isInstance(n)&&PagePictures.shown(n))result[0]=n;});
        if(result[0]==null)throw new IllegalStateException("page has no shown "+type.getSimpleName());
        return type.cast(result[0]);
    }
    static void scrollTo(Node node) {
        ScrollPane scroller=null;
        for(Node n=node;n!=null&&scroller==null;n=n.getParent())if(n instanceof ScrollPane s)scroller=s;
        if(scroller==null||scroller.getContent()==null)throw new IllegalStateException("chart has no page scroller");
        Node content=scroller.getContent();
        double top=content.sceneToLocal(node.localToScene(node.getBoundsInLocal())).getMinY();
        double run=content.getLayoutBounds().getHeight()-scroller.getViewportBounds().getHeight();
        if(run>0)scroller.setVvalue(Math.max(0,Math.min(1,(top-24)/run)));
    }
    static void expose(FrameBench frame,Class<? extends Node> type) throws Exception {
        frame.act(() -> scrollTo(find(frame.ui.frame.sheet.getScene().getRoot(),type)));
        frame.read(() -> {
            Node chart=find(frame.ui.frame.sheet.getScene().getRoot(),type);
            Bounds box=chart.localToScene(chart.getLayoutBounds());
            System.out.println("VISIBLE "+type.getSimpleName()+" bounds="+box);
            return null;
        });
    }
    static void picture(FrameBench frame,Game game,Path directory,String name) throws Exception {
        Files.createDirectories(directory);
        Game priorGame=PagePictures.g;UserInterface priorUi=PagePictures.ui;Stage priorStage=PagePictures.stage;
        try {
            FollowBench.fx(() -> {
                Field field=FrameBench.class.getDeclaredField("stage");field.setAccessible(true);
                PagePictures.g=game;PagePictures.ui=frame.ui;PagePictures.stage=(Stage)field.get(frame);
                return null;
            });
            PagePictures.shoot(name,directory.toFile());
        } finally {
            FollowBench.fx(() -> {PagePictures.g=priorGame;PagePictures.ui=priorUi;PagePictures.stage=priorStage;return null;});
        }
    }

    static void pages(Path out,String label,boolean big) throws Exception {
        UXE2PictureCity.Fixture fixture=UXE2PictureCity.pages(big);
        Game game=fixture.game();PanelBench bench=new PanelBench(game);
        try {
            for(int[] size:SIZES) {
                bench.frame.size(size[0],size[1]);
                String prefix=label+"-"+(big?"inflated":"young")+"-"+size[0]+"x"+size[1];
                String research=bench.pages("policy").stream().filter(p -> p.startsWith("policy-research")).findFirst().orElseThrow();
                bench.open(research);
                expose(bench.frame,ResearchScreen.Timeline.class);
                picture(bench.frame,game,out,prefix+"-research");
                bench.frame.act(() -> {
                    bench.frame.ui.financesScreen.open.add("ticket:price");
                    bench.frame.ui.financesScreen.openLine(fixture.line());
                });
                expose(bench.frame,FinancesScreen.PathChart.class);
                picture(bench.frame,game,out,prefix+"-line-price");
            }
        } finally {bench.frame.shut();}
    }

    static void islands(Path out,String label,boolean big) throws Exception {
        Game game=UXE2PictureCity.island(big);MapBench bench=new MapBench(game);
        try {
            LandMap.Chip chip=LandMap.unlinkedChips(game.getLandManager().getLandmasses(),game.getWorld(),game.getLandManager().getCityLand()).get(0);
            for(int[] size:SIZES) {
                bench.frame.size(size[0],size[1]);
                bench.frame.act(() -> {
                    bench.frame.ui.frame.showGround();
                    if(!bench.frame.ui.frame.console.folded)bench.frame.ui.frame.console.fold();
                });
                bench.lookAt(chip.x(),chip.y(),8);
                double[] dimensions=bench.frame.read(() -> {
                    MapFrame frame=bench.frame.ui.landScreen.mapView().planeFrame();
                    if(frame==null)throw new IllegalStateException("fixture: island camera is not on the plane");
                    return new double[]{frame.width(),frame.height()};
                });
                double w=dimensions[0],h=dimensions[1],screenX=.75*w;
                for(boolean bottom:List.of(false,true)) {
                    double screenY=bottom?h-2:2;
                    bench.lookAt(chip.x()+(w/2-screenX)/8,chip.y()+(h/2-screenY)/8,8);
                    bench.frame.read(() -> {
                        MapFrame f=bench.frame.ui.landScreen.mapView().planeFrame();
                        System.out.println("ISLAND_POSE canvas="+w+"x"+h+" actual-chip="+f.screenX(chip.x())+","+f.screenY(chip.y()));
                        return null;
                    });
                    picture(bench.frame,game,out,label+"-"+(big?"inflated":"young")+"-"+size[0]+"x"+size[1]+"-island-"+(bottom?"bottom":"top"));
                }
            }
        } finally {bench.frame.shut();}
    }

    public static void main(String[] args) throws Exception {
        System.out.println("UXE2 caused pictures PID "+ProcessHandle.current().pid());
        if(args.length<2)throw new IllegalArgumentException("OUT LABEL [pages|islands|all]");
        Path out=Path.of(args[0]);String label=args[1],mode=args.length>2?args[2]:"all";
        System.setProperty("prism.order","sw");
        String cannot=FrameBench.startJavaFx();if(cannot!=null)throw new IllegalStateException(cannot);
        try {
            for(boolean big:List.of(false,true)) {
                if(!mode.equals("islands"))pages(out,label,big);
                if(!mode.equals("pages"))islands(out,label,big);
            }
            System.out.println("PICTURES DONE "+out.toAbsolutePath());
        } finally {Platform.exit();}
    }
}
