package app;

import view.DrawingCanvas;
import view.board.BoardTheme;
import view.canvas.AnswerCanvasPage;
import view.canvas.PhaseSession;
import view.canvas.SharedCanvas;
import view.graph.PhaseCard;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Real phase use cases and card lifecycle; no recognizer, storage or native window required. */
public final class HistoryPhaseRestoreSmoke {
    private HistoryPhaseRestoreSmoke() { }
    public static void main(String[] args) throws Exception {
        verify();
        if (args.length > 0 && args[0].equals("--board")) verifyBoardDrop();
        System.out.println("History ODE restoration regression passed");
    }
    public static void verify() throws Exception {
        DrawingCanvas canvas = new DrawingCanvas();
        SharedCanvas shared = new SharedCanvas(canvas);
        GraphModule graph = new GraphModule();
        CalculationModule calculation = new CalculationModule();
        AtomicInteger published = new AtomicInteger();
        List<PhaseSession> restored = new ArrayList<>();
        AnswerCanvasPage[] page = new AnswerCanvasPage[1];
        SwingUtilities.invokeAndWait(() -> {
            page[0] = new AnswerCanvasPage(shared, calculation.evaluate, calculation.viewModel,
                    (id, l, r) -> published.incrementAndGet(), graph.graphSessions(), graph.graphCheck::canGraph, BoardTheme.CANVAS);
            page[0].enablePhasePortrait(graph.phaseSessions(s -> published.incrementAndGet()), graph.phaseCheck::isDifferentialEquation);
            page[0].setPhaseRestoreSessions(() -> {
                PhaseSession session = graph.phaseSessions(s -> { }).get(); restored.add(session); return session;
            });
            shared.attachTo(page[0]); page[0].setSize(1000,700); layout(page[0]);
            check(!page[0].restoreHistoryPhase("y=x^2",new Point(100,100)), "Ordinary graph misclassified");
            check(page[0].restoreHistoryPhase("y'=x-y", new Point(100,100)), "Slope field not accepted");
            check(page[0].restoreHistoryPhase("y''=-y", new Point(450,100)), "Second-order ODE not accepted");
            check(page[0].restoreHistoryPhase("x'=y,\\quad y'=-x", new Point(100,350)), "Archived system title not accepted");
            check(page[0].restoreHistoryPhase("y'=x-y", new Point(450,350)), "Repeated ODE not accepted");
        });
        long deadline = System.nanoTime() + 15_000_000_000L;
        int[] count = {0};
        while (System.nanoTime()<deadline) {
            SwingUtilities.invokeAndWait(() -> count[0]=canvas.graphCount());
            if(count[0]==4) break;
            Thread.sleep(20);
        }
        SwingUtilities.invokeAndWait(() -> {
            check(canvas.graphCount()==4, "Not all four live cards restored: "+canvas.graphCount());
            check(canvas.getPictureCount()==0, "ODE flattened into a picture");
            check(cards(page[0])==4, "Missing visible PhaseCard");
            check(restored.size()==4 && restored.stream().allMatch(s->s.viewModel().getState().hasPortrait()), "Missing independent phase sessions");
            var a=restored.get(0); var b=restored.get(3);
            double x=a.viewModel().getState().getXMin(), bx=b.viewModel().getState().getXMin();
            a.explore().pan(1,0);
            check(a.viewModel().getState().getXMin()!=x && b.viewModel().getState().getXMin()==bx, "Pan did not affect only restored session");
            a.explore().zoom(0,0,1.2,1.2);
            a.explore().toggleSolution(0,0,0.01,0.01);
            check(!a.viewModel().getState().getSolutions().isEmpty(), "Cannot pin solution on restored ODE");
            check(published.get()==0, "Restore republished History");
            canvas.clear(); page[0].restoreSavedCanvasGraphs(canvas.exportCanvasState());
        });
    }
    /** Optional real-window integration check. Not run by the Maven regression wrapper. */
    private static void verifyBoardDrop() throws Exception {
        DrawingCanvas canvas = new DrawingCanvas();
        SharedCanvas shared = new SharedCanvas(canvas);
        GraphModule graph = new GraphModule();
        CalculationModule calculation = new CalculationModule();
        AtomicInteger published = new AtomicInteger();
        java.util.concurrent.atomic.AtomicReference<PhaseSession> restored = new java.util.concurrent.atomic.AtomicReference<>();
        JFrame[] frame = new JFrame[1];
        AnswerCanvasPage[] page = new AnswerCanvasPage[1];
        try {
            SwingUtilities.invokeAndWait(() -> {
                page[0] = new AnswerCanvasPage(shared, calculation.evaluate, calculation.viewModel,
                        (id,l,r)->published.incrementAndGet(), graph.graphSessions(), graph.graphCheck::canGraph, BoardTheme.CANVAS);
                page[0].enablePhasePortrait(graph.phaseSessions(s->published.incrementAndGet()), graph.phaseCheck::isDifferentialEquation);
                page[0].setPhaseRestoreSessions(() -> {
                    PhaseSession session=graph.phaseSessions(s->{ }).get(); restored.set(session); return session;
                });
                shared.attachTo(page[0]);
                view.board.BoardWindow board = new view.board.BoardWindow(page[0],canvas,
                        host -> new view.board.HistoryPanel(new interface_adapter.history.HistoryViewModel(),host),new JPanel());
                frame[0]=new JFrame(); frame[0].setContentPane(board); frame[0].setSize(1100,750); frame[0].setVisible(true);
                board.setHistoryOpen(true); layout(board);
                java.awt.image.BufferedImage png = new java.awt.image.BufferedImage(880,600,2);
                java.io.ByteArrayOutputStream data = new java.io.ByteArrayOutputStream();
                try { javax.imageio.ImageIO.write(png,"png",data); } catch(java.io.IOException e) {throw new AssertionError(e);}
                var entry = new history.domain.HistoryEntry("ode-1",history.domain.HistoryEntry.Kind.GRAPH,"Graph",
                        "x'=y,\\quad y'=-x","",data.toByteArray(),880,600,java.time.Instant.EPOCH);
                Point topLeft=new Point(100,100), cursor=new Point(170,140);
                SwingUtilities.convertPointToScreen(topLeft,canvas); SwingUtilities.convertPointToScreen(cursor,canvas);
                check(board.droppedAt(new interface_adapter.history.HistoryItem(entry),png,topLeft,cursor),"Actual History drop was rejected");
                var other = new history.domain.HistoryEntry("graph-1",history.domain.HistoryEntry.Kind.GRAPH,"Graph",
                        "y=x^2","",data.toByteArray(),880,600,java.time.Instant.EPOCH);
                Point legacy=new Point(480,350); SwingUtilities.convertPointToScreen(legacy,canvas);
                check(board.dropped(new interface_adapter.history.HistoryItem(other),png,legacy),"Legacy graph fallback was rejected");
            });
            long deadline=System.nanoTime()+10_000_000_000L; int[] count={0};
            while(System.nanoTime()<deadline){SwingUtilities.invokeAndWait(()->count[0]=canvas.graphCount());if(count[0]==1)break;Thread.sleep(20);}
            SwingUtilities.invokeAndWait(()->{
                check(canvas.graphCount()==1 && canvas.getPictureCount()==1,"ODE or legacy graph took wrong route");
                PhaseCard card=firstCard(page[0]); check(card!=null && card.isVisible(),"Actual board drop lacks PhaseCard");
                double width=restored.get().viewModel().getState().getXMax()-restored.get().viewModel().getState().getXMin();
                card.dispatchEvent(new java.awt.event.MouseWheelEvent(card,java.awt.event.MouseEvent.MOUSE_WHEEL,0,0,
                        card.getWidth()/2,card.getHeight()/2,0,false,java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL,1,-1));
                double after=restored.get().viewModel().getState().getXMax()-restored.get().viewModel().getState().getXMin();
                check(width!=after,"Restored board card did not handle wheel zoom");
                check(published.get()==0,"Actual board drop republished History");
                canvas.clear(); page[0].restoreSavedCanvasGraphs(canvas.exportCanvasState());
            });
        } finally {if(frame[0]!=null)SwingUtilities.invokeAndWait(frame[0]::dispose);}
    }
    private static PhaseCard firstCard(Container c) {
        for(Component child:c.getComponents()) {if(child instanceof PhaseCard card && card.isVisible())return card;
            if(child instanceof Container p){PhaseCard found=firstCard(p);if(found!=null)return found;}}
        return null;
    }
    private static void layout(Container c) {c.doLayout(); for(Component child:c.getComponents())if(child instanceof Container p)layout(p);}
    private static int cards(Container c) {int n=0;for(Component child:c.getComponents()){if(child instanceof PhaseCard && child.isVisible())n++;if(child instanceof Container p)n+=cards(p);}return n;}
    private static void check(boolean ok,String message) {if(!ok)throw new AssertionError(message);}
}
