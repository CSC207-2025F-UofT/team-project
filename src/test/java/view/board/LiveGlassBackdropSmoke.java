package view.board;

import view.DrawingCanvas;
import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;

/** Tests the live preview before mouse release, not just committed canvas content. */
public final class LiveGlassBackdropSmoke {
    private LiveGlassBackdropSmoke() { }
    public static void main(String[] args) throws Exception {
        verify(); System.out.println("Live glass backdrop regression passed");
    }
    public static void verify() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (double scale : new double[]{1, 1.25, 1.5, 2}) { test(scale); ink(scale); }
        });
    }
    private static void test(double scale) {
        DrawingCanvas canvas = new DrawingCanvas();
        canvas.setSize(640, 400);
        canvas.setGridVisible(false);
        canvas.setBackground(Color.WHITE);
        canvas.setTool(DrawingCanvas.Tool.RECTANGLE);
        BufferedImage asset = new BufferedImage(120, 80, BufferedImage.TYPE_INT_ARGB);
        Graphics2D a = asset.createGraphics(); a.setColor(Color.RED); a.fillRect(0,0,120,80); a.dispose();
        canvas.addHistoryAsset(asset, "", "", new Point(100, 100));
        AtomicInteger repaint = new AtomicInteger(), captures = new AtomicInteger();
        CanvasGlassBackdrop scene = new CanvasGlassBackdrop(canvas, canvas, repaint::incrementAndGet);
        GlassBackdropCache cache = new GlassBackdropCache(() -> { });
        Point origin = new Point(70, 70);
        java.util.function.BiFunction<Rectangle, Double, BufferedImage> capture = (r, s) -> {
            captures.incrementAndGet();
            BufferedImage img = new BufferedImage((int)Math.ceil(r.width*s), (int)Math.ceil(r.height*s), 2);
            Graphics2D g = img.createGraphics(); g.scale(s,s); g.translate(-r.x,-r.y); scene.paint(g); g.dispose();
            return img;
        };
        java.util.function.Supplier<GlassBackdropCache.Sample> sample = () -> cache.region(340, 120, false,
                origin, scene.version(), true, scale, scene.version(), capture);
        GlassBackdropCache.Sample first = sample.get();
        check(redAt(first, 128, 117, origin), "Initial picture missing");
        mouse(canvas, MouseEvent.MOUSE_PRESSED, 128,117);
        mouse(canvas, MouseEvent.MOUSE_DRAGGED, 248,117);
        GlassBackdropCache.Sample moving = sample.get();
        check(first.image() != moving.image(), "Live edit reused stale image during animation");
        check(!redAt(moving, 128,117,origin) && redAt(moving,248,117,origin), "Picture preview is not synchronized");
        int count = captures.get();
        check(sample.get().image() == moving.image() && captures.get() == count, "Static scene re-rendered");
        mouse(canvas, MouseEvent.MOUSE_RELEASED,248,117);
        check(redAt(sample.get(),248,117,origin), "Committed scene lost the moved picture");
        canvas.undo();
        check(redAt(sample.get(),128,117,origin), "Undo did not restore backdrop");
        check(repaint.get()>0, "No repaint notification");
        cache.clear();
    }
    private static void ink(double scale) {
        DrawingCanvas canvas = new DrawingCanvas(); canvas.setSize(640,400); canvas.setGridVisible(false);
        canvas.setBackground(Color.WHITE); canvas.setInkColor(Color.RED); canvas.setPenWidth(6f);
        mouse(canvas,MouseEvent.MOUSE_PRESSED,100,100); mouse(canvas,MouseEvent.MOUSE_DRAGGED,150,130);
        mouse(canvas,MouseEvent.MOUSE_RELEASED,150,130);
        canvas.setTool(DrawingCanvas.Tool.RECTANGLE);
        mouse(canvas,MouseEvent.MOUSE_PRESSED,80,80); mouse(canvas,MouseEvent.MOUSE_DRAGGED,170,150);
        mouse(canvas,MouseEvent.MOUSE_RELEASED,170,150);
        check(canvas.selectedInkSnapshot().size()==1,"Ink was not picked");
        CanvasGlassBackdrop scene = new CanvasGlassBackdrop(canvas,canvas,()->{});
        GlassBackdropCache cache=new GlassBackdropCache(()->{}); Point origin=new Point(70,70);
        java.util.function.BiFunction<Rectangle,Double,BufferedImage> capture=(r,s)->{
            BufferedImage img=new BufferedImage((int)Math.ceil(r.width*s),(int)Math.ceil(r.height*s),2);
            Graphics2D g=img.createGraphics(); g.scale(s,s);g.translate(-r.x,-r.y);scene.paint(g);g.dispose();return img;
        };
        java.util.function.Supplier<GlassBackdropCache.Sample> sample=()->cache.region(340,120,false,origin,scene.version(),true,scale,scene.version(),capture);
        check(redAt(sample.get(),125,115,origin),"Selected ink missing before drag");
        mouse(canvas,MouseEvent.MOUSE_PRESSED,125,115);mouse(canvas,MouseEvent.MOUSE_DRAGGED,245,115);
        var during=sample.get();
        check((pixelAt(during,125,115,origin)&0xffffff)>0xf0f0f0
                && ((pixelAt(during,245,115,origin)>>8)&255)<100,
                "Selected ink preview left a stale ghost or failed to move");
        mouse(canvas,MouseEvent.MOUSE_RELEASED,245,115);
        check(redAt(sample.get(),245,115,origin),"Ink final position stale");
        canvas.undo();check(redAt(sample.get(),125,115,origin),"Ink undo stale");cache.clear();
    }
    private static boolean redAt(GlassBackdropCache.Sample s, int x, int y, Point origin) {
        int rgb = pixelAt(s,x,y,origin);
        return ((rgb>>16)&255)>200 && ((rgb>>8)&255)<40;
    }
    private static int pixelAt(GlassBackdropCache.Sample s, int x, int y, Point origin) {
        int ix = (int)Math.round((x-origin.x-s.offsetX())*s.scale());
        int iy = (int)Math.round((y-origin.y-s.offsetY())*s.scale());
        return s.image().getRGB(ix, iy);
    }
    private static void mouse(DrawingCanvas c,int id,int x,int y) {
        c.dispatchEvent(new MouseEvent(c,id,0, id==MouseEvent.MOUSE_DRAGGED?MouseEvent.BUTTON1_DOWN_MASK:0,
                x,y,1,false,id==MouseEvent.MOUSE_DRAGGED?MouseEvent.NOBUTTON:MouseEvent.BUTTON1));
    }
    private static void check(boolean ok,String why) {if(!ok)throw new AssertionError(why);}
}
