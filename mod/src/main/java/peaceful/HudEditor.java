package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.EnumMap;

public class HudEditor extends Screen {
    private final EnumMap<Module, int[]> boxes = new EnumMap<>(Module.class);
    private final ArrayDeque<Runnable> undo = new ArrayDeque<>();
    private Module held;
    private Movable moved;
    private double grabX, grabY;

    private final Module preview;
    private int[] resizing;
    private int initial;
    private boolean right,bottom;
    HudEditor(){this(null);}
    HudEditor(Module preview){super(Text.literal("Editar HUD"));this.preview=preview;}

    // Put the grip on the corner with room to grow, even for right-aligned counters.
    private int gripX(int[] b){return b[0]+(b[0]*2+b[2]<=width?b[2]:0);}
    private int gripY(int[] b){return b[1]+(b[1]*2+b[3]<=height?b[3]:0);}
    private int[] box(Movable v){return new int[]{left(v),top(v),v.width(),v.height()};}
    private boolean near(int[] b,double x,double y){
        return Math.hypot(x-gripX(b),y-gripY(b))<=6;
    }
    private void grip(DrawContext ctx,int[] b,boolean selected,int scale){
        boolean active=selected&&resizing!=null;
        int x=active?b[0]+(right?b[2]:0):gripX(b);
        int y=active?b[1]+(bottom?b[3]:0):gripY(b);
        int r=active?5:4;
        Ui.round(ctx,x-r-1,y-r-1,2*r+2,2*r+2,r+1,0xEE10141C);
        Ui.round(ctx,x-r,y-r,r*2,r*2,r,active?0xFF64EBFF:0xFFFFFFFF);
        if(active){
            int tx=Math.max(19,Math.min(width-19,x+(right?27:-27)));
            int ty=Math.max(2,Math.min(height-16,y-7));
            if(Math.abs(tx-x)<25)ty=bottom?Math.min(height-16,y+9):Math.max(2,y-23);
            Ui.round(ctx,tx-18,ty,36,14,5,0xEC10141C);
            ctx.drawCenteredTextWithShadow(textRenderer,Ui.text(scale+"%"),tx,ty+3,0xFFFFFFFF);
        }
    }
    private void startResize(int[] b,int scale,double x,double y){
        resizing=b;initial=scale;grabX=x;grabY=y;
        right=gripX(b)>b[0];bottom=gripY(b)>b[1];
    }
    private void resize(double x,double y){
        int[] b=resizing;
        double w=b[2],h=b[3];
        double change=((right?1:-1)*(x-grabX)*w+(bottom?1:-1)*(y-grabY)*h)/Math.max(1,w*w+h*h);
        int scale=MathHelper.clamp((int)Math.round(initial*(1+change)),50,200);
        int nw=(int)Math.round(w*scale/initial),nh=(int)Math.round(h*scale/initial);
        int ax=b[0]+(right?0:b[2]-nw),ay=b[1]+(bottom?0:b[3]-nh);
        if(held!=null){
            held.scale=scale;
            held.px=(float)MathHelper.clamp((ax-4.)/Math.max(1,width-8-nw),0,1);
            held.py=(float)MathHelper.clamp((ay-4.)/Math.max(1,height-8-nh),0,1);
        }else if(moved!=null){
            moved.scale=scale;
            moved.moveTo(ax,ay,width,height);
        }
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.t("Restaurar")), b -> {
            var previous=new ArrayDeque<Runnable>();
            for (Module m : Module.values()) { remember(m); previous.add(undo.pop()); m.resetPosition(); }
            for (Movable v : Movable.values()) { remember(v);previous.add(undo.pop()); }
            undo.push(()->previous.forEach(Runnable::run));
            Movable.resetAll();
        }).dimensions(width / 2 - 84, height - 30, 80, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.t("Concluir")), b -> close())
                .dimensions(width / 2 + 4, height - 30, 80, 20).build());
    }

    private void remember(Module m) {
        float px = m.px, py = m.py;
        int scale = m.scale;
        undo.push(() -> { m.px = px; m.py = py; m.scale = scale; });
    }

    private void remember(Movable m) {
        float dx = m.dx, dy = m.dy; int scale=m.scale;
        undo.push(() -> { m.dx = dx; m.dy = dy; m.scale=scale; });
    }

    private int left(Movable m) { return m.homeX(width) + Math.round(m.dx * width); }
    private int top(Movable m) { return m.homeY(height) + Math.round(m.dy * height); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
        if (held != null) {
            if (held.px == .5f) ctx.fill(width / 2, 0, width / 2 + 1, height, 0x80FFFFFF);
            if (held.py == .5f) ctx.fill(0, height / 2, width, height / 2 + 1, 0x80FFFFFF);
        }
        for (Movable v : Movable.values()) { // placar, bossbar e efeitos do jogo
            Ui.round(ctx, left(v), top(v), v.width(), v.height(), 7, 0x30FFFFFF);
            Ui.outline(ctx, left(v), top(v), v.width(), v.height(), 7, v == moved ? 0xFFFFFFFF : 0x60FFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, Ui.text(v.title), left(v) + v.width() / 2, top(v) + (v.height() - 8) / 2, 0xFFF4F6F5);
        }
        boxes.clear();
        for (Module m : Module.values()) {
            if ((!m.on && m!=preview) || !m.isHud()) continue;
            int[] b = Hud.draw(ctx, m, true);
            if (b == null) continue;
            boxes.put(m, b);
            Ui.outline(ctx, b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, 8, m == held ? 0xFFFFFFFF : 0x60FFFFFF);
        }
        for(Movable v:Movable.values())grip(ctx,box(v),v==moved,v.scale);
        for(var e:boxes.entrySet())grip(ctx,e.getValue(),e.getKey()==held,e.getKey().scale);
        ctx.drawCenteredTextWithShadow(textRenderer, Ui.text("Arraste a bolinha para redimensionar • Ctrl+Z desfaz"), width / 2, height - 44, 0xFFF4F6F5);
    }

    private Module at(double mx, double my) {
        for (var e : boxes.entrySet()) {
            int[] b = e.getValue();
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) return e.getKey();
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        resizing=null;
        if(button==0){
            Module picked=null;
            for(var e:boxes.entrySet())if(near(e.getValue(),mx,my))picked=e.getKey();
            if(picked!=null){
                held=picked;moved=null;remember(held);
                startResize(boxes.get(held),held.scale,mx,my);return true;
            }
            for(Movable v:Movable.values())if(near(box(v),mx,my)){
                held=null;moved=v;remember(v);
                startResize(box(v),v.scale,mx,my);return true;
            }
        }
        held = button == 0 ? at(mx, my) : null;
        moved = null;
        if (held == null && button == 0)
            for (Movable v : Movable.values())
                if (mx >= left(v) && mx < left(v) + v.width() && my >= top(v) && my < top(v) + v.height()) {
                    remember(v);
                    moved = v;
                    grabX = mx - left(v);
                    grabY = my - top(v);
                    return true;
                }
        if (held == null) return super.mouseClicked(mx, my, button);
        remember(held);
        grabX = mx - boxes.get(held)[0];
        grabY = my - boxes.get(held)[1];
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if(resizing!=null){resize(mx,my);return true;}
        if (moved != null) { moved.moveTo(mx - grabX, my - grabY, width, height); return true; }
        if (held == null) return false;
        int[] b = boxes.get(held);
        if(b==null)return false;
        double ax=mx-grabX, ay=my-grabY;
        for(var entry:boxes.entrySet()) if(entry.getKey()!=held){
            int[] r=entry.getValue();
            if(Math.abs(ax-r[0])<3)ax=r[0];
            else if(Math.abs(ax+b[2]-r[0]-r[2])<3)ax=r[0]+r[2]-b[2];
            if(Math.abs(ay-r[1])<3)ay=r[1];
            else if(Math.abs(ay+b[3]-r[1]-r[3])<3)ay=r[1]+r[3]-b[3];
        }
        held.px = snap((ax - 4) / Math.max(1, width - 8 - b[2]));
        held.py = snap((ay - 4) / Math.max(1, height - 8 - b[3]));
        return true;
    }

    /** Ímã nas bordas e no centro. */
    private static float snap(double v) {
        float f = (float) MathHelper.clamp(v, 0, 1);
        return f < .02f ? 0 : f > .98f ? 1 : Math.abs(f - .5f) < .02f ? .5f : f;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        resizing=null;
        held = null;
        moved = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Module m = at(mx, my);
        if (m != null) { remember(m); m.scale = MathHelper.clamp(m.scale + (int) Math.signum(vertical) * 10, 50, 200); }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_Z && hasControlDown() && !undo.isEmpty()) { resizing=null; held=null; moved=null; undo.pop().run(); return true; }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void close() { Peaceful.save(); client.setScreen(new ClickGui()); }

    @Override
    public boolean shouldPause() { return false; }
}
