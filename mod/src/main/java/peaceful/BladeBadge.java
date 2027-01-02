package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.text.Text;

/** Usa apenas a entidade sob a mira e os itens que o cliente já recebeu. */
final class BladeBadge {
    private static Text label;
    private static String line;
    private static boolean marked(ItemStack s){
        return !s.isEmpty() && s.getItem() instanceof net.minecraft.item.SwordItem && Guarda.doServidor(s);
    }
    private static String title(ItemStack s) {
        String name=s.getName().getString();
        int end=Math.min(name.length(),30);
        if(end>0&&Character.isHighSurrogate(name.charAt(end-1)))end--;
        return name.substring(0,end).replace('\n',' ').replace('\r',' ')+(name.length()>end?"…":"");
    }
    static void draw(DrawContext ctx,MinecraftClient mc){
        Module m=Module.BLADEBADGE;
        if(!m.active()||mc.currentScreen!=null||Pulse.streamer()||mc.player==null
            ||!(mc.crosshairTarget instanceof EntityHitResult hit)
            ||!(hit.getEntity() instanceof PlayerEntity other)||other==mc.player
            ||other.isInvisible()||other.isSpectator()||!other.isAlive())return;
        var main=other.getMainHandStack();var off=other.getOffHandStack();
        boolean a=marked(main),b=marked(off);
        if(!a&&!b)return;
        String s=other.getName().getString();
        if(m.is("bladeName"))s+="  ·  "+(a?title(main):title(off))+(a&&b?"  /  "+title(off):"");
        if(!s.equals(line)){line=s;label=Ui.text(s);}
        int width=mc.textRenderer.getWidth(label),mid=ctx.getScaledWindowWidth()/2;
        var shown=label;
        if(width>mid*2-24){shown=Ui.text(other.getName().getString());width=mc.textRenderer.getWidth(shown);}
        int y=ctx.getScaledWindowHeight()/2+19;
        Ui.round(ctx,mid-width/2-8,y,width+16,17,8,0xC0090B0F);
        ctx.drawText(mc.textRenderer,shown,mid-width/2,y+4,Theme.tint(0xFFF4F6F5),false);
    }
}
