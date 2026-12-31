package peaceful;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DownloadingTerrainScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;

/** Transição entre telas e indicador de carregamento. */
final class MenuFx {
    private static Class<?> last;
    private static long changed;

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen.getClass() != last) { last = screen.getClass(); changed = System.currentTimeMillis(); }
            if (screen instanceof net.minecraft.client.gui.screen.GameMenuScreen) {
                PauseMenu.titleHidden = false;
                if (Module.MENUS.active())
                    for (var widget : net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen))
                        if (!(widget instanceof net.minecraft.client.gui.widget.PressableWidget)) {
                            widget.visible = false;
                            PauseMenu.titleHidden = true;
                        }
            }
            if (screen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?>) Inventario.aplicar(client);
            final long start=System.nanoTime();
            boolean[] pushed={false};
            if(screen instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?>)
                ScreenEvents.beforeRender(screen).register((s, ctx, mx, my, delta) -> {
                    var m=Module.INVANIM;
                    if(!m.active())return;
                    double t=(System.nanoTime()-start)/(1000000.*m.number("duration"));
                    if(t>=1)return;
                    float k=(float)Math.pow(1-t,3);
                    float z=switch(m.get("look")){
                        case "Slide" -> 1f;
                        case "Bounce" -> 1f-.18f*k*(float)Math.cos(t*8);
                        default -> 1f-.16f*k;
                    };
                    float dy=m.get("look").equals("Slide")?34*k:0;
                    ctx.getMatrices().push();
                    pushed[0]=true;
                    ctx.getMatrices().translate(width*(1-z)/2, height*(1-z)/2+dy, 0);
                    ctx.getMatrices().scale(z, z, 1);
                });
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                if(Module.SHULKERTIPS.active() && s instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?>)
                    ShulkerTips.draw(ctx,((peaceful.mixin.HandledScreenAccessor)s).peaceful$slot(),mx,my);
                if ((Module.THEMES.active() || Module.INVPHOTO.active() && Module.INVPHOTO.is("border") && s instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen) && s instanceof net.minecraft.client.gui.screen.ingame.HandledScreen<?>) { // moldura do inventário
                    var inv = (peaceful.mixin.HandledScreenAccessor) s;
                    int left = inv.peaceful$x(), top = inv.peaceful$y(), iw = inv.peaceful$width(), ih = inv.peaceful$height();
                    ctx.getMatrices().push();
                    ctx.getMatrices().translate(0, 0, 500);
                    Ui.outline(ctx, left - 1, top - 1, iw + 2, ih + 2, 9, Module.INVPHOTO.active() && s instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen ? Inventario.edge() : 0xFFFFFFFF);
                    Ui.outline(ctx, left - 2, top - 2, iw + 4, ih + 4, 10, 0x80FFFFFF);
                    ctx.getMatrices().pop();
                }
                if(pushed[0]){
                    ctx.getMatrices().pop();
                    pushed[0]=false;
                }
                if (!Module.MENUS.active()) return;
                boolean loading = s instanceof ConnectScreen || s instanceof LevelLoadingScreen || s instanceof DownloadingTerrainScreen;
                if (loading) spinner(ctx, ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() - 36);
                long age = System.currentTimeMillis() - changed;
                if (client.world == null && age < 220) { // o fundo é igual em todas, então só o conteúdo parece surgir
                    int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
                    ctx.getMatrices().push();
                    ctx.getMatrices().translate(0, 0, 500);
                    RenderSystem.enableBlend();
                    ctx.setShaderColor(1, 1, 1, 1 - age / 220f);
                    ctx.drawTexture(MainMenu.FUNDO, 0, 0, w, h, 0, 0, 960, 540, 960, 540);
                    ctx.setShaderColor(1, 1, 1, 1);
                    ctx.getMatrices().pop();
                }
            });
        });
    }

    private static void spinner(DrawContext ctx, int cx, int cy) {
        double t = System.currentTimeMillis() % 100000 / 1000.0;
        for (int i = 0; i < 10; i++) {
            double a = t * 4 - i * .38;
            int x = cx + (int) Math.round(Math.cos(a) * 12), y = cy + (int) Math.round(Math.sin(a) * 12);
            Ui.round(ctx, x - 2, y - 2, 4, 4, 2, (255 - i * 23) << 24 | 0xFFFFFF);
        }
    }
}
