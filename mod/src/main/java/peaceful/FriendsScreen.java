package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

final class FriendsScreen extends Screen {
    private record Row(String nick, boolean pending, boolean online, String server) {}
    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private String input = "", message = "", confirm = "";
    private boolean busy;
    private int offset, ticks, x, y, w, visible;
    private long opened;
    FriendsScreen(Screen parent) { super(Text.literal("Amigos")); this.parent = parent; }

    protected void init() {
        w = Math.min(316, width - 12);
        visible = Math.min(6, Math.max(1,(height - 122)/32));
        x = (width-w)/2;
        opened = System.currentTimeMillis();
        Online.friendsActive = true;
        refresh(null, "");
    }

    private void refresh(CompletableFuture<Void> change, String success) {
        if (busy) return;
        busy = true;
        ticks = 0;
        var mc = client;
        var result = change == null ? Friends.list(mc) : change.thenCompose(v -> Friends.list(mc));
        result.whenComplete((data, error) -> mc.execute(() -> {
            busy = false;
            if (mc.currentScreen != this) return;
            if (error != null) {
                Throwable cause = error;
                while (cause.getCause()!=null) cause = cause.getCause();
                message = "Online não configurado".equals(cause.getMessage())
                    ? "Configure config/peaceful-online.txt"
                    : "Falha ao atualizar. Tente novamente.";
                rows.clear();
                confirm = "";
                return;
            }
            rows.clear();
            for (var nick : data.pending()) rows.add(new Row(nick,true,false,null));
            for (var f : data.friends()) rows.add(new Row(f.nick(),false,f.online(),f.server()));
            offset = Math.min(offset, Math.max(0,rows.size()-visible));
            message = success;
        }));
    }

    public void tick() {
        if (++ticks >= 600 && !busy && confirm.isEmpty()) refresh(null, "");
    }
    private void add() {
        if (busy) return;
        if (input.isEmpty()) { message = "Digite um nick."; return; }
        if (input.equalsIgnoreCase(client.getSession().getUsername())) { message = "Use o nick de outro jogador."; return; }
        refresh(Friends.requestOrAccept(client,input),"Pedido processado se o nick estiver cadastrado.");
        input = "";
    }
    private void label(DrawContext ctx, String s, int a, int b, int max, int color) {
        while (!s.isEmpty() && textRenderer.getWidth(Ui.text(s)) > max) s = s.substring(0,s.length()-1);
        ctx.drawText(textRenderer,Ui.text(s),a,b,color,false);
    }
    private boolean hit(double mx,double my,int a,int b,int length) {
        return mx>=a && mx<a+length && my>=b && my<b+18;
    }
    private void button(DrawContext ctx,String s,int a,int b,int length,int mx,int my,boolean white) {
        Ui.round(ctx,a,b,length,18,9,white ? 0xFFF4F4F4 : hit(mx,my,a,b,length) ? 0x55FFFFFF : 0x20FFFFFF);
        label(ctx,s,a+Math.max(3,(length-textRenderer.getWidth(Ui.text(s)))/2),b+5,length-6,white?0xFF101010:0xFFF4F4F4);
    }
    private int bottom() { return y+72+visible*32; }
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.drawTexture(MainMenu.FUNDO, 0, 0, width, height, 0, 0, 960, 540, 960, 540);
        int h = 116+visible*32;
        y = (height-h)/2+(int)(12*Math.pow(Math.max(0,1-(System.currentTimeMillis()-opened)/280.0),3));
        Ui.round(ctx,x,y,w,h,16,0xF50D0D0D);
        Ui.outline(ctx,x,y,w,h,16,0x39FFFFFF);
        label(ctx,"Amigos",x+15,y+15,w-150,0xFFFFFFFF);
        button(ctx,"Atualizar",x+w-124,y+10,58,mx,my,false);
        button(ctx,"Fechar",x+w-62,y+10,50,mx,my,false);
        Ui.round(ctx,x+12,y+36,w-96,18,9,0x15FFFFFF);
        label(ctx,input.isEmpty()?"Nick do jogador":input+"_",x+20,y+41,w-112,input.isEmpty()?0xFFAFAFAF:0xFFFFFFFF);
        button(ctx,"Adicionar",x+w-78,y+36,66,mx,my,true);
        label(ctx,busy?"Atualizando...":!message.isEmpty()?message:rows.isEmpty()?"Nenhum amigo ou pedido.":(offset+1)+"–"+Math.min(offset+visible,rows.size())+" de "+rows.size(),x+15,y+59,w-30,0xFFBEBEBE);
        for (int i=0;i<visible && i+offset<rows.size();i++) {
            Row r = rows.get(i+offset);
            int b = y+72+i*32;
            Ui.round(ctx,x+12,b,w-24,29,10,0x12FFFFFF);
            Ui.round(ctx,x+19,b+11,7,7,4,r.online()?0xFFFFFFFF:0xFF696969);
            boolean action = r.pending() || r.server()!=null;
            int max = w-(action?171:111);
            label(ctx,r.nick(),x+31,b+5,max,0xFFFFFFFF);
            label(ctx,r.pending()?"Pedido recebido":!r.online()?"Offline":r.server()==null?"Online":r.server(),x+31,b+16,max,0xFFBDBDBD);
            if (action) button(ctx,r.pending()?"Aceitar":"Entrar",x+w-135,b+5,52,mx,my,true);
            button(ctx,confirm.equals(r.nick())?"Confirmar":r.pending()?"Recusar":"Remover",x+w-79,b+5,61,mx,my,false);
        }
        if (rows.size()>visible) Ui.round(ctx,x+w-8,y+72+offset*(visible*32-16)/(rows.size()-visible),3,16,2,0x99FFFFFF);
        button(ctx,"Mostrar meu servidor   "+(Online.share?"Ligado":"Desligado"),x+12,bottom()+4,w-24,mx,my,Online.share);
        label(ctx,"Só para amigos aceitos durante esta sessão",x+18,bottom()+27,w-36,0xFFA9A9A9);
    }

    public boolean mouseClicked(double mx,double my,int button) {
        if (button!=0) return false;
        if (hit(mx,my,x+w-62,y+10,50)) { close(); return true; }
        if (hit(mx,my,x+12,bottom()+4,w-24)) {
            Online.share = !Online.share;
            Online.refreshPresence();
            return true;
        }
        if (busy) return true;
        if (hit(mx,my,x+w-124,y+10,58)) { refresh(null,""); return true; }
        if (hit(mx,my,x+w-78,y+36,66)) { add(); return true; }
        for (int i=0;i<visible && i+offset<rows.size();i++) {
            Row r = rows.get(i+offset);
            int b = y+77+i*32;
            if (hit(mx,my,x+w-79,b,61)) {
                if (!confirm.equals(r.nick())) confirm=r.nick();
                else { confirm=""; refresh(Friends.remove(client,r.nick()),"Lista atualizada."); }
                return true;
            }
            if (hit(mx,my,x+w-135,b,52)) {
                if (r.pending()) refresh(Friends.requestOrAccept(client,r.nick()),"Pedido aceito.");
                else if (r.online() && r.server()!=null) {
                    if (r.server().matches("[A-Za-z0-9.-]{1,253}(:[0-9]{1,5})?") &&
                        (!r.server().contains(":") || Integer.parseInt(r.server().split(":")[1])<=65535))
                        Servers.joinFriend(this,client,r.nick(),r.server());
                    else message="Endereço inválido.";
                }
                return true;
            }
        }
        confirm="";
        return true;
    }
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        offset=Math.max(0,Math.min(rows.size()-visible,offset-(int)Math.signum(vertical)));
        return true;
    }
    public boolean charTyped(char chr, int modifiers) {
        if (input.length()<16 && String.valueOf(chr).matches("[A-Za-z0-9_]")) input+=chr;
        return true;
    }
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key==259 && !input.isEmpty()) { input=input.substring(0,input.length()-1); return true; }
        if (key==257 || key==335) { add(); return true; }
        return super.keyPressed(key, scan, modifiers);
    }
    public void close() { client.setScreen(parent); }
}
