package peaceful;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.*;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.MinecraftClient;

final class ShulkerTips {
    static void draw(DrawContext ctx,Slot slot,int mx,int my){
        if(slot==null||!slot.hasStack())return;
        ItemStack stack=slot.getStack();
        if(!(stack.getItem() instanceof BlockItem block)||!(block.getBlock() instanceof net.minecraft.block.ShulkerBoxBlock))return;
        var contents=stack.get(net.minecraft.component.DataComponentTypes.CONTAINER);
        if(contents==null)return;
        var items=contents.stream().limit(27).toList();
        if(items.isEmpty())return;
        int w=ctx.getScaledWindowWidth(),h=ctx.getScaledWindowHeight();
        int x=Math.max(1,Math.min(w-171,mx-85)),y=my>h/2?Math.max(1,my-114):Math.min(h-63,my+55);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, 0, 500);
        Ui.round(ctx,x,y,170,62,5,0xF2191423);
        Ui.outline(ctx,x,y,170,62,5,0xFFB895ED);
        for(int i=0;i<27;i++){
            int u=x+5+18*(i%9),v=y+5+18*(i/9);
            ctx.fill(u,v,u+16,v+16,Theme.accent(0x22FFFFFF));
            if(i>=items.size()||items.get(i).isEmpty())continue;
            var item=items.get(i);
            ctx.drawItem(item,u,v);
            if(item.getCount()>1){
                var font=MinecraftClient.getInstance().textRenderer;
                String count=String.valueOf(item.getCount());
                ctx.getMatrices().push();
                ctx.getMatrices().translate(0, 0, 500);
                ctx.drawText(font,count,u+16-font.getWidth(count),v+9,Theme.accent(0xFFFFFFFF),true);
                ctx.getMatrices().pop();
            }
        }
        ctx.getMatrices().pop();
    }
}
