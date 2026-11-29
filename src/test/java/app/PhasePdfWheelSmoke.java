package app;

import history.domain.HistoryEntry;
import interface_adapter.history.HistoryItem;
import interface_adapter.phase.PhaseDefinitionMapper;
import pdf_editor.adapter.PdfEditorController;
import pdf_editor.adapter.PngImages;
import pdf_editor.domain.PdfMaterial;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.use_case.AutoLayoutInteractor;
import pdf_editor.use_case.DocumentEditor;
import pdf_editor.use_case.MaterialStore;
import pdf_editor.use_case.PdfExportInteractor;
import view.board.PdfPanel;
import view.canvas.PhaseSession;
import view.graph.PhaseCard;

import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

/** Real PhaseCard wheel events, without a native window or timing-based pass criteria. */
public final class PhasePdfWheelSmoke {
    private PhasePdfWheelSmoke() { }
    private static final class Fixture {
        final GraphModule graph = new GraphModule();
        final MaterialStore materials = new MaterialStore();
        final DocumentEditor editor = new DocumentEditor();
        final PdfEditorController controller = new PdfEditorController(materials, editor,
                new AutoLayoutInteractor(editor), new PdfExportInteractor((d,p)->{}, (d,dpi)->List.of()),
                PdfWrapTextLayout::reflow);
        final PdfPanel panel = new PdfPanel(controller);
        PhaseSession session;
        Fixture() {
            panel.setGraphSessions(graph.restoredGraphSessions());
            panel.setPhaseSessions(() -> session = graph.phaseSessions(s -> {}).get(), graph.phaseCheck::isDifferentialEquation);
            panel.setSize(850,750); layout(panel);
            var png = PngImages.encode(new BufferedImage(360,240,BufferedImage.TYPE_INT_ARGB));
            var row = new HistoryEntry("ode-wheel", HistoryEntry.Kind.GRAPH, "ODE", "x'=y,\\quad y'=-x", "",
                    png.png(),360,240,Instant.EPOCH);
            // Use a native definition (this test does not need a History repository).
            var definition = new entity.graph.GraphDefinition(List.of("x'=y, y'=-x"),null,null,null);
            var nativeRow = new HistoryEntry(row.id(),row.kind(),row.title(),row.formula(),row.result(),png.png(),360,240,
                    Instant.EPOCH,interface_adapter.graph.GraphDefinitionCodec.encode(definition));
            check(panel.dropHistoryItem(new HistoryItem(nativeRow),new Point(100,100)),"ODE drop failed");
        }
        PdfMaterial material() { return controller.selected().material(); }
    }
    public static void main(String[] args) throws Exception {
        verify(args.length>0 && args[0].equals("--baseline"));
        System.out.println("Phase PDF wheel smoke completed");
    }
    public static void verify() throws Exception { verify(false); }
    private static void verify(boolean baseline) throws Exception {
        Fixture[] holder = new Fixture[1];
        edt(() -> holder[0] = new Fixture());
        Fixture f=holder[0];
        try {
            await(() -> visible(f.panel)!=null,"No live ODE");
            for (double zoom : new double[]{1,2,3}) {
                AtomicReference<byte[]> old = new AtomicReference<>();
                edt(() -> {
                    f.panel.editor().pageView().setZoom(zoom);
                    f.panel.editor().pageView().refreshInteractiveGraphs();
                    PhaseCard card=visible(f.panel);
                    var before=PhaseDefinitionMapper.from(f.session.viewModel().getState());
                    old.set(f.material().imagePng());
                    long start=System.nanoTime();
                    for(int i=0;i<18;i++) {
                        int mods = i%3==0 ? 0 : i%3==1 ? InputEvent.SHIFT_DOWN_MASK : InputEvent.ALT_DOWN_MASK;
                        var previous=PhaseDefinitionMapper.from(f.session.viewModel().getState());
                        wheel(card,mods,i%2==0 ? -.15 : .07);
                        var after=PhaseDefinitionMapper.from(f.session.viewModel().getState());
                        check(!after.equals(previous),"A precise wheel event was discarded");
                        if(mods==InputEvent.SHIFT_DOWN_MASK) check(previous.y().equals(after.y()),"X-only wheel changed y");
                        if(mods==InputEvent.ALT_DOWN_MASK) check(previous.x().equals(after.x()),"Y-only wheel changed x");
                        if(!baseline) check(Arrays.equals(old.get(),f.material().imagePng()),"PNG encoded synchronously in a wheel event");
                    }
                    System.out.printf("PDF zoom %.0f%%: 18 precise wheel events %.1f ms%n",zoom*100,(System.nanoTime()-start)/1e6);
                    check(!PhaseDefinitionMapper.from(f.session.viewModel().getState()).equals(before),"Range did not change");
                    if(!baseline) {
                        // Autosave may capture range mid-gesture; never require a PNG encoding to do so.
                        f.panel.editor().pageView().captureGraphViews();
                        check(f.material().graphDefinition().equals(PhaseDefinitionMapper.from(f.session.viewModel().getState())),"Autosave lost viewport");
                        check(Arrays.equals(old.get(),f.material().imagePng()),"Capture blocked on a snapshot");
                    }
                });
                if(!baseline) await(() -> !Arrays.equals(old.get(),f.material().imagePng()) &&
                        f.material().graphDefinition().equals(PhaseDefinitionMapper.from(f.session.viewModel().getState())),"Idle fallback did not catch up");
            }
            if(!baseline) {
                AtomicReference<byte[]> exported = new AtomicReference<>();
                AtomicBoolean done = new AtomicBoolean();
                edt(() -> {
                    wheel(visible(f.panel),0,-.4);
                    f.panel.editor().pageView().prepareGraphSnapshots(() -> {
                        exported.set(f.material().imagePng());done.set(true);
                    }, error -> {throw new AssertionError(error);});
                    check(done.get(),"Phase export did not finish");
                    check(f.material().graphDefinition().equals(PhaseDefinitionMapper.from(f.session.viewModel().getState())),"Export stale range");
                });
                Thread.sleep(500);
                edt(() -> {
                    check(Arrays.equals(exported.get(),f.material().imagePng()),"Idle snapshot replaced high-resolution export");
                    wheel(visible(f.panel),0,.5);
                    // Deselect before the timer fires: the static view must not jump back.
                    String id = f.controller.selected().id();
                    f.controller.select(null);
                    f.panel.editor().pageView().refreshInteractiveGraphs();
                    var hidden = f.controller.placements().get(0).material();
                    check(hidden.graphDefinition().equals(PhaseDefinitionMapper.from(f.session.viewModel().getState())),"Deselect lost latest range");
                    check(!Arrays.equals(exported.get(),hidden.imagePng()),"Deselect showed old static image");
                    f.controller.select(id);
                    f.panel.editor().pageView().refreshInteractiveGraphs();
                    byte[] beforeClose = f.material().imagePng();
                    wheel(visible(f.panel),0,-.22);
                    // Same operation invoked by final recovery close; bypass timer delay.
                    f.panel.editor().pageView().flushPendingGraphFallbacks();
                    check(!Arrays.equals(beforeClose,f.material().imagePng()),"Close lost last snapshot");
                    check(f.material().graphDefinition().equals(PhaseDefinitionMapper.from(f.session.viewModel().getState())),"Close lost last range");
                });
            }
        } finally { edt(() -> f.panel.editor().pageView().resetInteractiveGraphs()); }
    }
    private static void wheel(PhaseCard card,int mods,double delta) {
        Rectangle r=card.plotBounds();int x=r.x+r.width/2,y=r.y+r.height/2;
        card.dispatchEvent(new MouseWheelEvent(card,MouseEvent.MOUSE_WHEEL,System.currentTimeMillis(),mods,x,y,0,0,0,false,
                MouseWheelEvent.WHEEL_UNIT_SCROLL,1,delta<0?-1:1,delta));
    }
    private static PhaseCard visible(Container c) {
        for(Component child:c.getComponents()) {
            if(child instanceof PhaseCard p && p.isVisible()) return p;
            if(child instanceof Container p){PhaseCard found=visible(p);if(found!=null)return found;}
        }return null;
    }
    private static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container p)layout(p);}
    private static void edt(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
    private static void await(BooleanSupplier condition,String message)throws Exception {
        long deadline=System.nanoTime()+15_000_000_000L;AtomicBoolean ok=new AtomicBoolean();
        while(System.nanoTime()<deadline){edt(()->ok.set(condition.getAsBoolean()));if(ok.get())return;Thread.sleep(25);}
        throw new AssertionError(message);
    }
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
}
