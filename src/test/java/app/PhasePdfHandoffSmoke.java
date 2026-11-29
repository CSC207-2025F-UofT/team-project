package app;

import entity.graph.GraphDefinition;
import history.data_access.FileHistoryRepository;
import history.domain.HistoryEntry;
import history.use_case.HistoryInteractor;
import interface_adapter.graph.GraphDefinitionCodec;
import interface_adapter.history.HistoryItem;
import interface_adapter.phase.PhaseDefinitionMapper;
import pdf_editor.adapter.MathLabCollector;
import pdf_editor.adapter.PdfEditorController;
import pdf_editor.adapter.PngImages;
import pdf_editor.data_access.FilePdfDocumentRepository;
import pdf_editor.domain.SavedPdfDocument;
import pdf_editor.rendering.PdfWrapTextLayout;
import pdf_editor.use_case.AutoLayoutInteractor;
import pdf_editor.use_case.DocumentEditor;
import pdf_editor.use_case.MaterialStore;
import pdf_editor.use_case.PdfExportInteractor;
import view.DrawingCanvas;
import view.SwingUiThread;
import view.board.BoardTheme;
import view.board.BoardWindow;
import view.board.HistoryPanel;
import view.board.PdfPanel;
import view.canvas.AnswerCanvasPage;
import view.canvas.GraphDropHandler;
import view.canvas.PhaseSession;
import view.canvas.SharedCanvas;
import view.graph.GraphCard;
import view.graph.PhaseCard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

/** Actual phase and graph sessions, PDF placement and repository roundtrip. No model or PDFBox required. */
public final class PhasePdfHandoffSmoke {
    private PhasePdfHandoffSmoke() { }
    private static final BufferedImage PNG = new BufferedImage(160, 110, BufferedImage.TYPE_INT_ARGB);
    private static final Point DROP = new Point(100, 100);
    private static final class Fixture {
        final GraphModule graph = new GraphModule();
        final MaterialStore library = new MaterialStore();
        final DocumentEditor editor = new DocumentEditor();
        final PdfEditorController controller = new PdfEditorController(library, editor,
                new AutoLayoutInteractor(editor), new PdfExportInteractor((d,p)->{}, (d,dpi)->List.of()),
                PdfWrapTextLayout::reflow);
        final List<PhaseSession> sessions = new ArrayList<>();
        final PdfPanel panel = new PdfPanel(controller);
        Fixture(HistoryInteractor history) {
            var collector = new MathLabCollector(library, history, SwingUiThread.INSTANCE);
            collector.setPhaseCheck(graph.phaseCheck::isDifferentialEquation);
            panel.setGraphSessions(graph.restoredGraphSessions());
            // Quiet phase sessions are intentionally used for all copies, even fresh PDF placements.
            panel.setPhaseSessions(() -> {
                var session = graph.phaseSessions(state -> { }).get();
                sessions.add(session); return session;
            }, graph.phaseCheck::isDifferentialEquation);
            panel.setSize(850, 750); layout(panel);
        }
    }
    public static void main(String[] args) throws Exception {
        verify();
        if (args.length > 0 && args[0].equals("--board")) verifyBoard();
        System.out.println("Phase PDF handoff regression passed");
    }
    public static void verify() throws Exception {
        Path temp = Files.createTempDirectory("phase-pdf-test-");
        try {
            var history = new HistoryInteractor(new FileHistoryRepository(temp.resolve("history")));
            byte[] png = PngImages.encode(PNG).png();
            String[] equations = {"y'=x-y", "y''=-y", "x'=y,\\quad y'=-x"};
            for (String equation : equations) history.recordGraph(equation, png, 160, 110);
            Fixture[] ref = new Fixture[1];
            edt(() -> ref[0] = new Fixture(history));
            Fixture f = ref[0];
            for (String equation : equations) {
                HistoryEntry row = history.list().stream().filter(e -> e.formula().equals(equation)).findFirst().orElseThrow();
                edt(() -> {
                    check(f.panel.dropHistoryItem(new HistoryItem(row), DROP), "History drop rejected");
                    check(f.controller.selected().material().isInteractiveGraph(), "ODE flattened on import");
                });
                await(() -> firstVisible(f.panel, PhaseCard.class) != null, "No live phase card for " + equation);
            }
            check(history.list().size() == 3, "History import duplicated records");
            check(f.sessions.size() == 3, "One session per PDF placement");
            edt(() -> {
                var last = f.sessions.get(2);
                double firstX = f.sessions.get(0).viewModel().getState().getXMin();
                double width = last.viewModel().getState().getXMax()-last.viewModel().getState().getXMin();
                PhaseCard card = firstVisible(f.panel, PhaseCard.class);
                wheel(card);
                double after = last.viewModel().getState().getXMax()-last.viewModel().getState().getXMin();
                check(after != width, "PDF PhaseCard does not respond to wheel");
                check(f.sessions.get(0).viewModel().getState().getXMin() == firstX, "Sessions share state");
                clickPlot(card);
                check(!last.viewModel().getState().getSolutions().isEmpty(), "PDF PhaseCard cannot pin solution");
                f.panel.editor().pageView().captureGraphViews();
                var d = f.controller.selected().material().graphDefinition();
                check(d.x()!=null && Math.abs(d.x().max()-d.x().min()-after)<1e-8, "Current phase range not captured");
            });
            AtomicBoolean exported = new AtomicBoolean();
            AtomicReference<String> failed = new AtomicReference<>();
            edt(() -> f.panel.editor().pageView().prepareGraphSnapshots(() -> exported.set(true), failed::set));
            await(() -> exported.get() || failed.get()!=null, "Snapshot did not complete");
            check(failed.get()==null, "Snapshot failed: " + failed.get());
            var snapshots = f.controller.documentSnapshot();
            check(snapshots.placements(0).stream().allMatch(p -> p.material().imageWidth() > 160), "Export snapshot stayed thumbnail resolution");
            var repository = new FilePdfDocumentRepository(temp.resolve("pdf"));
            var saved = new SavedPdfDocument(UUID.randomUUID(), "phase", Instant.EPOCH, snapshots, 0, 3.0);
            repository.save(saved, null);
            var opened = repository.open(saved.id());
            check(opened.zoom()==3.0 && opened.document().placements(0).size()==3, "PDF save lost metadata");
            edt(() -> {
                f.panel.editor().pageView().resetInteractiveGraphs();
                f.controller.loadDocument(opened.document(), opened.page());
                f.panel.editor().pageView().setZoom(opened.zoom());
                f.controller.select(f.controller.placements().get(2).id());
                f.panel.editor().pageView().refreshInteractiveGraphs();
            });
            await(() -> firstVisible(f.panel, PhaseCard.class) != null, "Reopen lost interactive phase card");
            edt(() -> {
                var ordinary = new HistoryEntry("legacy", HistoryEntry.Kind.GRAPH,"Graph","y=x^2","",png,160,110,Instant.EPOCH);
                f.panel.dropHistoryItem(new HistoryItem(ordinary), DROP);
                check(!f.controller.selected().material().isInteractiveGraph(), "Old ordinary PNG changed kind");
                var nativeGraph = GraphDefinition.of("y=x^2").withCamera(new GraphDefinition.Camera(0,0));
                var nativeEntry = new HistoryEntry("native",HistoryEntry.Kind.GRAPH,"Graph","y=x^2","",png,160,110,
                        Instant.EPOCH,GraphDefinitionCodec.encode(nativeGraph));
                f.panel.dropHistoryItem(new HistoryItem(nativeEntry),DROP);
                check(nativeGraph.equals(f.controller.selected().material().graphDefinition()), "Native graph definition changed");
            });
            await(() -> firstVisible(f.panel, GraphCard.class)!=null,"Native GraphCard regression");
            edt(() -> f.panel.editor().pageView().resetInteractiveGraphs());
        } finally { clean(temp); }
    }
    private static void verifyBoard() throws Exception {
        Path temp = Files.createTempDirectory("phase-board-test-");
        JFrame[] frame = new JFrame[1];
        try {
            var history = new HistoryInteractor(new FileHistoryRepository(temp.resolve("history")));
            history.recordGraph("y'=x-y", PngImages.encode(PNG).png(),160,110);
            Fixture[] fr = new Fixture[1]; BoardWindow[] br = new BoardWindow[1]; AnswerCanvasPage[] pr = new AnswerCanvasPage[1];
            DrawingCanvas canvas = new DrawingCanvas(); SharedCanvas shared = new SharedCanvas(canvas);
            AtomicBoolean preview = new AtomicBoolean();
            edt(() -> {
                Fixture f = fr[0] = new Fixture(history);
                CalculationModule calculation = new CalculationModule();
                AnswerCanvasPage page = pr[0] = new AnswerCanvasPage(shared, calculation.evaluate, calculation.viewModel,
                        (id,l,r)->{}, f.graph.graphSessions(),f.graph.graphCheck::canGraph,BoardTheme.CANVAS);
                page.enablePhasePortrait(f.graph.phaseSessions(s->{}), f.graph.phaseCheck::isDifferentialEquation);
                page.setPhaseRestoreSessions(f.graph.phaseSessions(s->{}));
                shared.attachTo(page);
                BoardWindow board = br[0] = new BoardWindow(page,canvas,
                        host -> new HistoryPanel(new interface_adapter.history.HistoryViewModel(),host),f.panel);
                page.setGraphDropHandler(new GraphDropHandler() {
                    @Override public boolean accepts(Point p) { return board.acceptsInteractiveGraphDrop(p); }
                    @Override public boolean shouldAttemptDropOnRelease(Point p) { return accepts(p); }
                    @Override public boolean drop(GraphDefinition d, BufferedImage image, Point p) { return board.dropInteractiveGraph(d,image,p); }
                    @Override public void preview(Point p, double aspect, BufferedImage image) {
                        preview.set(true); board.previewInteractiveGraphDrop(p,aspect,image);
                    }
                    @Override public void clearPreview() { preview.set(false);board.cancelInteractiveGraphPreview(); }
                });
                frame[0]=new JFrame(); frame[0].setContentPane(board);frame[0].setSize(1320,850);frame[0].setLocation(20,20);frame[0].setVisible(true);
                board.setPdfOpen(true); layout(board);
                check(page.restoreHistoryPhase("y'=x-y",new Point(40,140)),"Canvas phase restore rejected");
            });
            await(() -> firstVisible(pr[0],PhaseCard.class)!=null,"Canvas PhaseCard missing");
            Point[] points = new Point[3]; Rectangle[] original = new Rectangle[1];
            edt(() -> {
                PhaseCard card = firstVisible(pr[0],PhaseCard.class); original[0] = card.getBounds();
                Point header = new Point(25,12);SwingUtilities.convertPointToScreen(header,card);points[0]=header;
                Point target = new Point(fr[0].panel.getWidth()/2,fr[0].panel.getHeight()/2);SwingUtilities.convertPointToScreen(target,fr[0].panel);points[1]=target;
                points[2]=new Point(header.x+20,header.y+10);
                check(br[0].acceptsInteractiveGraphDrop(target),"Target not inside PDF");
            });
            Robot robot = new Robot();robot.setAutoDelay(15);
            // First gesture crosses and returns before release: no PDF insertion.
            drag(robot,points[0],points[1],false);
            await(preview::get,"Missing cross-divider ghost");
            drag(robot,points[1],points[0],true);
            await(() -> !preview.get(),"Preview left after cancellation");
            check(fr[0].controller.placements().isEmpty(),"Cancelled drop inserted material");
            edt(() -> {
                var card = firstVisible(pr[0],PhaseCard.class); original[0] = card.getBounds();
                Point header = new Point(25,12);SwingUtilities.convertPointToScreen(header,card);points[0]=header;
            });
            drag(robot,points[0],points[1],false);
            await(preview::get,"Missing ghost for second gesture");
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            await(() -> fr[0].controller.placements().size()==1 && firstVisible(fr[0].panel,PhaseCard.class)!=null,
                    "Canvas → PDF did not create live phase card");
            edt(() -> {
                check(canvas.graphCount()==1,"Canvas source removed");
                check(firstVisible(pr[0],PhaseCard.class).getBounds().equals(original[0]),"Canvas source position changed on copy");
                check(!preview.get(),"Preview not cleared after drop");
                check(PhaseDefinitionMapper.isPhase(fr[0].controller.selected().material().graphDefinition(),fr[0].graph.phaseCheck::isDifferentialEquation),"Dropped wrong kind");
                wheel(firstVisible(fr[0].panel,PhaseCard.class));
            });
            check(history.list().size()==1,"Cross-divider copy duplicated History");
            // The board's actual History→PDF path must also restore a live phase card.
            edt(() -> {
                try {
                    var row = history.list().get(0);Point top = new Point(points[1].x-10,points[1].y-10);
                    check(br[0].droppedAt(new HistoryItem(row),PNG,top,points[1]),"Board History→PDF drop rejected");
                } catch(Exception ex){throw new AssertionError(ex);}
            });
            await(() -> fr[0].controller.placements().size()==2 && firstVisible(fr[0].panel,PhaseCard.class)!=null,"Board History→PDF failed");
            check(history.list().size()==1,"Board History copy republished record");
            edt(() -> {canvas.clear();pr[0].restoreSavedCanvasGraphs(canvas.exportCanvasState());fr[0].panel.editor().pageView().resetInteractiveGraphs();});
        } finally { if(frame[0]!=null) edt(frame[0]::dispose);clean(temp); }
    }
    private static void drag(Robot r,Point from,Point to,boolean returning) {
        if(!returning){r.mouseMove(from.x,from.y);r.mousePress(InputEvent.BUTTON1_DOWN_MASK);}
        for(int i=1;i<=12;i++)r.mouseMove(from.x+(to.x-from.x)*i/12,from.y+(to.y-from.y)*i/12);
        if(returning)r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }
    private static void wheel(PhaseCard card) {
        Rectangle p=card.plotBounds();int x=p.x+p.width/2,y=p.y+p.height/2;
        card.dispatchEvent(new MouseWheelEvent(card,MouseEvent.MOUSE_WHEEL,0,0,x,y,0,false,MouseWheelEvent.WHEEL_UNIT_SCROLL,1,-1));
    }
    private static void clickPlot(PhaseCard card) {
        Rectangle p=card.plotBounds();int x=p.x+p.width/3,y=p.y+p.height/3;
        card.dispatchEvent(new MouseEvent(card,MouseEvent.MOUSE_PRESSED,0,InputEvent.BUTTON1_DOWN_MASK,x,y,1,false,MouseEvent.BUTTON1));
        card.dispatchEvent(new MouseEvent(card,MouseEvent.MOUSE_RELEASED,0,0,x,y,1,false,MouseEvent.BUTTON1));
    }
    private static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container p)layout(p);}
    private static <T extends Component> T firstVisible(Container c,Class<T> type) {
        for(Component child:c.getComponents()) {
            if(type.isInstance(child)&&child.isVisible())return type.cast(child);
            if(child instanceof Container p){T found=firstVisible(p,type);if(found!=null)return found;}
        }return null;
    }
    private static void edt(Runnable r) throws Exception {SwingUtilities.invokeAndWait(r);}
    private static void await(BooleanSupplier condition,String message) throws Exception {
        long deadline=System.nanoTime()+15_000_000_000L;AtomicBoolean result=new AtomicBoolean();
        while(System.nanoTime()<deadline){edt(()->result.set(condition.getAsBoolean()));if(result.get())return;Thread.sleep(25);}
        throw new AssertionError(message);
    }
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static void clean(Path dir)throws Exception {try(var files=Files.walk(dir)){for(Path p:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
}
