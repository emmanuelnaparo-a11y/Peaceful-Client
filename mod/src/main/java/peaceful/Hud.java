package peaceful;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

final class Hud {
    private static final Style FONT = Style.EMPTY.withFont(Identifier.of("peaceful", "semi"));

    private static final java.util.EnumMap<Module, long[]> SEEN = new java.util.EnumMap<>(Module.class);

    /** 0 a 1: entrada suave sempre que o item reaparece na tela. */
    private static float appear(Module m) {
        long now = System.currentTimeMillis();
        long[] t = SEEN.computeIfAbsent(m, k -> new long[2]);
        if (now - t[1] > 200) t[0] = now;
        t[1] = now;
        float a = 1 - Math.min(1, (now - t[0]) / 220f);
        return 1 - a * a * a;
    }

    private record Row(ItemStack item, Sprite sprite, String text) {}

    private static Row row(String text) { return new Row(null, null, text); }

    private static String label(Module m, String name) { return m.is("label") ? Lang.t(name) + "  " : ""; }

    private static final java.util.EnumMap<Module, List<Row>> CACHE = new java.util.EnumMap<>(Module.class);
    private static final java.util.EnumMap<Module, Long> CACHE_AT = new java.util.EnumMap<>(Module.class);

    private static List<Row> rows(MinecraftClient mc, Module m) {
        long now = System.currentTimeMillis();
        List<Row> pronto = CACHE.get(m);
        if (pronto == null || now - CACHE_AT.get(m) >= 50) {
            CACHE.put(m, pronto = build(mc, m));
            CACHE_AT.put(m, now);
        }
        return pronto;
    }

    private static List<Row> build(MinecraftClient mc, Module m) {
        var p = mc.player;
        var out = new ArrayList<Row>();
        var net = mc.getNetworkHandler();
        var server = mc.getCurrentServerEntry();
        long now = System.currentTimeMillis();
        switch (m) {
            case RIVAL,REVENGE,RECAP,TRACKER,VICTORY,MILESTONE,COMBOTIME,LASTDEATH,PEARL,WATERMARK,HISTORY -> {
                for(String line:Arena.lines(mc,m,now))out.add(row(line));
            }
            case TAG -> {int seconds=Match.seconds();if(seconds>0)out.add(row("Combat   "+seconds+"s"));}
            case PVPSTATS -> {
                out.add(row(Lang.t("Abates")+" "+Match.kills+"   "+Lang.t("Mortes")+" "+Match.deaths));
                out.add(row("K/D  "+String.format(java.util.Locale.ROOT,"%.2f",(double)Match.kills/Math.max(1,Match.deaths))));
                if(m.is("detail")){
                    out.add(row(Lang.t("Precisão")+"  "+(Match.attempts==0?"—":Math.round(100f*Match.hits/Match.attempts)+"%")));
                    out.add(row(Lang.t("Melhor sequência")+"  "+Match.best));
                }
            }
            case BENCH -> {for(String line:Benchmark.lines())out.add(row(line));}
            case KILLCOUNT -> out.add(row(Lang.t("Abates")+"  " + Pulse.kills));
            case MEDIA -> { if (!Pulse.streamer()) out.add(row(Media.line(m.is("artist")))); }
            case FPS -> out.add(row(label(m, "FPS") + mc.getCurrentFps()));
            case PING -> {
                var e = net == null ? null : net.getPlayerListEntry(p.getUuid());
                if (e != null && !mc.isInSingleplayer()) out.add(row(label(m, "PING") + e.getLatency() + " ms"));
            }
            case CPS -> out.add(row(label(m, "CPS") + Game.cps(Game.LEFT) + (m.get("buttons").equals("os dois") ? " | " + Game.cps(Game.RIGHT) : "")));
            case COORDS -> { if(Pulse.streamer()) break;
                String f = "%." + m.get("dec") + "f";
                String px = m.get("dec").equals("0") ? "" + p.getBlockX() : String.format(f, p.getX()),
                        py = m.get("dec").equals("0") ? "" + p.getBlockY() : String.format(f, p.getY()),
                        pz = m.get("dec").equals("0") ? "" + p.getBlockZ() : String.format(f, p.getZ());
                String[] c = {"X " + px, "Y " + py, "Z " + pz};
                if (m.is("column")) for (String s : c) out.add(row(s));
                else out.add(row(label(m, "XYZ") + px + " " + py + " " + pz));
                if (m.is("dir")) out.add(row(Lang.t("Direção")+" " + p.getHorizontalFacing().asString()));
                if (m.is("biome")) mc.world.getBiome(p.getBlockPos()).getKey().ifPresent(k -> out.add(row(k.getValue().getPath())));
            }
            case CLOCK -> out.add(row(LocalTime.now().format(DateTimeFormatter.ofPattern(
                    (m.get("h").equals("24h") ? "HH:mm" : "hh:mm") + (m.is("sec") ? ":ss" : "") + (m.get("h").equals("24h") ? "" : " a")))));
            case DATE -> out.add(row(LocalDate.now().format(DateTimeFormatter.ofPattern(switch (m.get("fmt")) {
                case "MM/DD" -> "MM/dd/yyyy";
                case "extenso" -> Lang.t("d 'de' MMMM");
                default -> "dd/MM/yyyy";
            }, Locale.forLanguageTag(Lang.t("pt-BR"))))));
            case MEMORY -> {
                var r = Runtime.getRuntime();
                long used = r.totalMemory() - r.freeMemory(), max = r.maxMemory(), pct = used * 100 / max;
                String v = switch (m.get("unit")) {
                    case "GB" -> String.format("%.1f / %.1f GB", used / 1073741824.0, max / 1073741824.0);
                    case "%" -> pct + "%";
                    default -> used / 1048576 + " / " + max / 1048576 + " MB";
                };
                out.add(row(label(m, "RAM") + v + (pct > 90 ? "  !" : "")));
            }
            case SERVER -> { if (!Pulse.streamer() && server != null) out.add(row(label(m, "IP") + (m.is("hide") ? Lang.t("oculto") : server.address))); }
            case SERVERNAME -> { if (!Pulse.streamer() && !mc.isInSingleplayer()) out.add(row(label(m, "Servidor") + (server == null ? Lang.t("Conexão direta") : server.name))); }
            case PLAYERS -> { if (net != null) out.add(row(label(m, "Online") + net.getPlayerList().size())); }
            case PLAYTIME -> {
                long s = (now - Game.STARTED) / 1000;
                out.add(row(m.get("fmt").equals("minutos") ? s / 60 + " min" : String.format("%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)));
            }
            case SPEED -> {
                double v = Extra.speed(m.is("vert"));
                boolean km = m.get("unit").equals("km/h");
                out.add(row(label(m, "Velocidade") + String.format("%.1f", km ? v * 3.6 : v) + (km ? " km/h" : " b/s")));
            }
            case GAMETIME -> {
                long t = mc.world.getTimeOfDay(), day = t / 24000 + 1;
                int h = (int) ((t / 1000 + 6) % 24), min = (int) (t % 1000 * 60 / 1000);
                String hora = m.get("h").equals("24h") ? String.format("%02d:%02d", h, min)
                        : String.format("%d:%02d %s", h % 12 == 0 ? 12 : h % 12, min, h < 12 ? "AM" : "PM");
                out.add(row((m.is("dia") ? Lang.t("Dia")+" " + day + "  " : "") + hora));
            }
            case ITEMS -> {
                if (m.is("totem")) count(out, p, Items.TOTEM_OF_UNDYING);
                if (m.is("maca")) count(out, p, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);
                if (m.is("perola")) count(out, p, Items.ENDER_PEARL);
                if (m.is("flecha")) count(out, p, Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW);
            }
            case COMBO -> { int c = Extra.combo(now); if (c > 0) out.add(row(label(m, "Combo") + c)); }
            case REACH -> { if (now - Game.hitAt < m.number("time") * 1000L) out.add(row(label(m, "Alcance") + String.format("%.2f", Game.reach))); }
            case ARMOR -> {
                for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                    ItemStack it = p.getEquippedStack(slot);
                    if (it.isEmpty()) continue;
                    int left = it.getMaxDamage() - it.getDamage();
                    String v = !it.isDamageable() ? "" : m.get("num").equals("%") ? left * 100 / it.getMaxDamage() + "%" : "" + left;
                    out.add(new Row(it, null, v));
                }
            }
            case ARMORWARN -> {
                long t = now - Game.warnAt;
                if (t < 4000 && (!m.is("blink") || t / 250 % 2 == 0)) out.add(row(Lang.t("Armadura quase quebrando!")));
            }
            case POTIONS -> p.getStatusEffects().stream()
                    .sorted(m.get("order").equals("nome")
                            ? Comparator.comparing(e -> e.getEffectType().value().getName().getString())
                            : Comparator.comparingInt(e -> e.isInfinite() ? Integer.MAX_VALUE : e.getDuration()))
                    .forEach(e -> {
                        int s = e.getDuration() / 20;
                        if (m.is("blink") && !e.isInfinite() && s < 10 && now / 250 % 2 == 0) return;
                        out.add(new Row(null, m.is("badge") ? mc.getStatusEffectSpriteManager().getSprite(e.getEffectType()) : null,
                                e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  "
                                        + (e.isInfinite() ? "∞" : String.format("%d:%02d", s / 60, s % 60))));
                    });
            case SPRINT, SNEAK -> { if (m.is("ind")) out.add(row(Lang.t(m.title))); }
            case TSPRINT -> { if (m.is("ind") && p != null && (mc.options.sprintKey.isPressed() || p.isSprinting())) out.add(row(Lang.t("Correndo (alternado)"))); }
            case TSNEAK -> { if (m.is("ind") && p != null && (mc.options.sneakKey.isPressed() || p.isSneaking())) out.add(row(Lang.t("Agachado (alternado)"))); }
            default -> {}
        }
        return out;
    }

    /** Soma no inventário; só aparece se o jogador tiver algum. */
    private static void count(List<Row> out, net.minecraft.entity.player.PlayerEntity p, net.minecraft.item.Item... kinds) {
        var inv = p.getInventory();
        net.minecraft.item.Item found = null;
        int total = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            for (var k : kinds) if (s.isOf(k)) { total += s.getCount(); found = k; }
        }
        if (total > 0) out.add(new Row(new ItemStack(found), null, "" + total));
    }

    private static boolean shadow = true;

    // Até 256 rótulos, sem guardar entidades. Renova métricas após mudança de fonte.
    private record Label(Text text, int width) {}
    private static final java.util.Map<String,Label> LABELS = new java.util.HashMap<>();
    private static long renewLabels;
    private static Style lastFont;
    private static Label labelFor(String s) {
        long now = System.nanoTime();
        Style selected=Arena.font(FONT);
        if (lastFont!=selected || renewLabels == 0 || now - renewLabels >= 0) {
            lastFont=selected;
            LABELS.clear();
            renewLabels = now + 1000000000L;
        }
        Label hit = LABELS.get(s);
        if (hit != null) return hit;
        Text t = Text.literal(s).setStyle(selected);
        Label value = new Label(t, MinecraftClient.getInstance().textRenderer.getWidth(t));
        if (LABELS.size() >= 256) LABELS.clear();
        LABELS.put(s, value);
        return value;
    }
    private static String clipSong(String s){
        if(width(s)<=123)return s;
        int end=0;
        while(end<s.length()){
            int next=s.offsetByCodePoints(end,1);
            if(width(s.substring(0,next)+"…")>123)break;
            end=next;
        }
        return s.substring(0,end)+"…";
    }
    private static int width(String s) { return labelFor(s).width(); }

    private static int ink(int color) {
        int c = Theme.tint(color);
        if (c == color) return c;
        int r = c >>> 16 & 255, g = c >>> 8 & 255, b = c & 255;
        // Clarear tons escuros mantendo a matiz e o canal alfa.
        int light = (54*r + 183*g + 19*b) >> 8;
        if (light >= 165) return c;
        int mix = (165-light)*256/(255-light);
        return (c & 0xff000000) | ((r + (255-r)*mix/256) << 16)
                | ((g + (255-g)*mix/256) << 8) | (b + (255-b)*mix/256);
    }

    private static int accent,valueInk;
    private static void text(DrawContext ctx, String s, int x, int y, int color) {
        if(color==valueInk || color==0xFFFFFFFF || color==0xFFF4F6F5){
            var font=MinecraftClient.getInstance().textRenderer;
            int at=0;
            while(at<s.length()){
                int split=s.indexOf("  ",at);
                if(split<0)break;
                String name=s.substring(at,split);
                if(name.isBlank()||Character.isDigit(name.charAt(0)))break;
                ctx.drawText(font,labelFor(name).text(),x,y,accent,shadow);
                x+=width(name+"  ");
                int end=s.indexOf("  ",split+2);
                if(end<0){at=split+2;break;}
                String v=s.substring(split+2,end);
                ctx.drawText(font,labelFor(v).text(),x,y,valueInk,shadow);
                x+=width(v+"  ");at=end+2;
            }
            if(at<s.length())ctx.drawText(font,labelFor(s.substring(at)).text(),x,y,valueInk,shadow);
            return;
        }
        ctx.drawText(MinecraftClient.getInstance().textRenderer, labelFor(s).text(), x, y, ink(color), shadow);
    }

    /** Desenha um item e devolve {x, y, largura, altura}, ou null se não há nada. No editor sempre desenha. */
    static int[] draw(DrawContext ctx, Module m, boolean editing) { return draw(ctx, m, editing, null); }

    /** preview = {centro x, centro y, altura máxima}: desenha dentro do Click GUI. */
    static int[] draw(DrawContext ctx, Module m, boolean editing, int[] preview) {
        if(Pulse.streamer() && (m==Module.SERVER || m==Module.SERVERNAME || m==Module.COORDS || m==Module.MEDIA)) return null;
        shadow = m.is("shadow");
        var mc = MinecraftClient.getInstance();
        List<Row> rows = m == Module.KEYS || m == Module.COOLDOWN || m == Module.TARGET ? List.of() : rows(mc, m);
        net.minecraft.entity.LivingEntity alvo = null;
        int w = 0, h = 0, lineH = 11;
        boolean sideways = m == Module.ARMOR && m.get("dirx").equals("horizontal");
        boolean notice = m == Module.STREAKS || m == Module.KILLFEED;
        boolean streak = m == Module.STREAKS;
        boolean demo = editing || preview != null;
        var other = demo ? mc.player : streak ? Combat.lastOpponent : Duel.opponent;
        float remaining = 1;
        String left = "", right = "", pill = "";
        if(m==Module.BAG){
            if(mc.player==null)return null;
            w=166;h=m.is("bar")?76:58;
        } else if (notice) {
            if (mc.player == null || other == null) return null;
            if (!demo) remaining -= (System.currentTimeMillis()-(streak ? Combat.lastKill : Duel.at))/(1000f*m.number("dur"));
            if (remaining <= 0) return null;
            left = Pulse.streamer() ? "Player" : mc.player.getName().getString();
            right = Pulse.streamer() ? "Player" : demo ? Lang.t("Adversário") : other.getName().getString();
            pill = "STREAK x" + (demo ? 8 : Combat.streak);
            if (streak) left = Lang.t("ELIMINADO") + " · ";
            w = width(left) + width(right) + (streak ? 39 + width(pill) : 58);
            h = streak ? 23 : 19;
        } else if (m == Module.KEYS) {
            w = 68; h = 42 + (m.is("space") ? 12 : 0) + (m.is("mouse") ? 18 : 0);
        } else if (m == Module.TARGET) {
            alvo = target(mc, m, editing);
            if (alvo == null) return null;
            w = Math.max(128, 42 + Math.max(width(fit((Pulse.streamer() && Module.STREAMER.is("target") ? "Player" : alvo.getName().getString()))), width(info(mc, m, alvo))));
            h = 34;
            if (m.is("arm") || m.is("tot")) {
                h += 22;
                w = Math.max(w, 8 + (m.is("arm") ? 119 : 0) + (m.is("tot") ? (m.is("arm") ? 56 : 51) : 0));
            }
        } else if (m == Module.COOLDOWN) {
            if (!editing && mc.player.getAttackCooldownProgress(0) >= 1) return null;
            w = 42; h = 8;
        } else {
            if (rows.isEmpty()) {
                if (!editing || (!m.isHud()) || (m.options.containsKey("ind") && !m.is("ind"))) return null;
                rows = List.of(row(Lang.t(m.title)));
            }
            for (Row r : rows) {
                int rw = width(r.text) + (r.item != null || r.sprite != null ? 20 : 0) + 12;
                int rh = r.item != null || r.sprite != null ? 18 : lineH;
                if (sideways) { w += rw; h = Math.max(h, rh); }
                else { w = Math.max(w, rw); h += rh; }
            }
            h += 4;
        }
        boolean capsule = rows.size() == 1 && rows.get(0).item == null && rows.get(0).sprite == null;
        boolean badge = capsule && m.is("badge") && m != Module.POTIONS;
        boolean cover = m==Module.MEDIA && Media.cover && !Pulse.streamer();
        if(m==Module.MEDIA){w=190;h=58;badge=capsule=false;}
        if (badge) w += 16;
        if (capsule) h = Math.max(h, 15);
        float s = m.scale / 100f;
        int sw = Math.round(w * s), sh = Math.round(h * s);
        int x = 4 + Math.round(m.px * (ctx.getScaledWindowWidth() - 8 - sw));
        int y = 4 + Math.round(m.py * (ctx.getScaledWindowHeight() - 8 - sh));
        if (preview != null) {
            s = Math.min(s, Math.min(260f/Math.max(1,w),preview[2] / (float) h));
            sw = Math.round(w * s); sh = Math.round(h * s);
            x = preview[0] - sw / 2; y = preview[1] - sh / 2;
        }
        accent=java.awt.Color.HSBtoRGB(m.is("labelRainbow")?(System.currentTimeMillis()%4500)/4500f:m.number("labelHue")/360f,.76f,1);
        int color=valueInk=switch(m.get("color")){
            case "cinza" -> 0xFFCED2D4;
            case "HSV" -> java.awt.Color.HSBtoRGB(m.number("valueHue")/360f,.68f,1);
            default -> 0xFFFFFFFF;
        };
        int bg = (m.number("bg") * 255 / 100) << 24 | 0x08090B;
        if(Module.DESIGN.active()){
            String style=Module.DESIGN.get("style");
            bg=(bg&0xFF000000)|switch(style){case "Sakura"->0x491935;case "Glass"->0x496479;case "Samurai"->0x300A0E;default->0x0B1021;};
            if(style.equals("Minimal"))bg=0;
            if(style.equals("Sakura"))color=0xFFFFCDE3;
            if(style.equals("Samurai"))color=0xFFFFB29C;
        }
        ctx.getMatrices().push();
        float a = editing || preview != null ? 1 : appear(m);
        String motion=Module.DESIGN.active()?Module.DESIGN.get("motion"):"Slide";
        if(!motion.equals("Slide")){
            float factor=motion.equals("Zoom")?.7f+.3f*a:motion.equals("Bounce")?1+(float)Math.sin(a*6.28f)*.18f*(1-a):1;
            x+=Math.round(sw*(1-factor)/2); y+=Math.round(sh*(1-factor)/2);
            s*=factor; a=1;
        }
        ctx.getMatrices().translate(x + (m.px < .5f ? -1 : 1) * (1 - a) * 24, y, 0);
        ctx.getMatrices().scale(s, s, 1);
        if(m==Module.MEDIA){
            if(!editing && preview==null){
                Media.left=x;Media.top=y;Media.scale=s;Media.drawn=System.nanoTime();
            }
            Ui.round(ctx,0,0,w,h,8,0xF4121514);
            int green=0xFF1ED760;
            if(cover) ctx.drawTexture(Media.COVER,6,6,46,46,0,0,64,64,64,64);
            else {
                Ui.round(ctx,6,6,46,46,5,0xFF23342D);
                Ui.round(ctx,18,18,22,22,11,green);
                for(int i=0;i<3;i++)Ui.round(ctx,22+i,25+i*4,14-i*2,2,1,0xFF101914);
            }
            text(ctx,clipSong(Media.title()),59,6,0xFFFFFFFF);
            text(ctx,m.is("artist")?clipSong(Media.subtitle()):"Spotify",59,17,0xFFB4BEB7);
            Ui.round(ctx,113,29,18,18,9,green);
            for(int dir:new int[]{-1,1}){
                int mid=122+dir*24;
                for(int j=0;j<6;j++){
                    int dx=mid+dir*(j-3);
                    ctx.fill(dx,34+j/2,dx+1,42-j/2,0xFFFFFFFF);
                }
                ctx.fill(mid+dir*4,34,mid+dir*4+1,42,0xFFFFFFFF);
            }
            if(Media.playing){
                ctx.fill(119,34,121,42,0xFF101914);ctx.fill(123,34,125,42,0xFF101914);
            }else for(int j=0;j<7;j++)ctx.fill(120+j,34+j/2,121+j,42-j/2,0xFF101914);
            ctx.fill(59,51,183,53,0xFF505552);
            if(Media.duration>0)ctx.fill(59,51,59+(int)(124*Math.min(1,Math.max(0,Media.position/(double)Media.duration))),53,green);
        } else if(m==Module.BAG){
            Ui.round(ctx,0,0,w,h,5,bg);
            if(m.is("border"))Ui.outline(ctx,0,0,w,h,5,color);
            for(int i=0;i<(m.is("bar")?36:27);i++){
                var stack=mc.player.getInventory().getStack((i+9)%36);
                int ix=3+i%9*18,iy=3+i/9*18;
                if(m.is("empty")||!stack.isEmpty())Ui.round(ctx,ix,iy,16,16,2,0x28FFFFFF);
                if(stack.isEmpty())continue;
                ctx.drawItem(stack,ix,iy);
                if(m.is("count")&&stack.getCount()>1){
                    String amount=""+stack.getCount();
                    text(ctx,amount,ix+16-width(amount),iy+9,color);
                }
            }
        } else if (notice) {
            Ui.round(ctx, 0, 0, w, h, 5, bg);
            Ui.outline(ctx, 0, 0, w, h, 5, m.is("border") ? color : 0x55FFFFFF);
            int y0 = (h-8)/2;
            face(ctx, streak ? other : mc.player, 5, y0-2);
            text(ctx,left,21,y0,color);
            int dx = 21 + width(left);
            if (streak) {
                text(ctx,right,dx,y0,color);
                int px0 = w-width(pill)-13;
                Ui.round(ctx,px0,5,width(pill)+8,13,4,0xFFF4F6F5);
                ctx.drawText(mc.textRenderer,labelFor(pill).text(),px0+4,7,0xFF151619,false);
                ctx.fill(6,1,6+Math.round((w-12)*remaining),2,color);
            } else {
                for(int i=0;i<7;i++) {
                    ctx.fill(dx+3+i,y0+i,dx+5+i,y0+i+1,color);
                    ctx.fill(dx+9-i,y0+i,dx+11-i,y0+i+1,color);
                }
                face(ctx,other,dx+15,y0-2);
                text(ctx,right,dx+31,y0,color);
                ctx.fill(1,4,2,4+Math.round((h-8)*remaining),color);
            }
        } else if (m == Module.KEYS) keys(ctx, mc, m, bg);
        else if (alvo != null) card(ctx, mc, m, alvo, w, h, bg, color);
        else {
            if ((bg >>> 24) != 0) Ui.round(ctx, 0, 0, w, h, capsule ? 4 : 5, bg);
            if (badge) {
                Ui.round(ctx, 2, (h - 11) / 2, 11, 11, 6, 0xF0F4F4F4);
                com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                ctx.setShaderColor(.04f, .05f, .06f, 1);
                ctx.drawTexture(net.minecraft.util.Identifier.of("peaceful", "textures/gui/" + m.name().toLowerCase(java.util.Locale.ROOT) + ".png"),
                        4, (h - 11) / 2 + 2, 7, 7, 0, 0, 96, 96, 96, 96);
                ctx.setShaderColor(1, 1, 1, 1);
            }
            if (m == Module.COOLDOWN) {
                float c = editing ? .6f : mc.player.getAttackCooldownProgress(0);
                Ui.round(ctx, 2, 3, 38, 2, 1, 0x60FFFFFF);
                Ui.round(ctx, 2, 3, (int) (38 * c), 2, 1, color);
            }
            int cx = 0, cy = 2;
            for (Row r : rows) {
                boolean icon = r.item != null || r.sprite != null;
                if (r.item != null) ctx.drawItem(r.item, cx + 4, cy);
                if (r.sprite != null) ctx.drawSprite(cx + 4, cy, 0, 16, 16, r.sprite);
                text(ctx, r.text, cx + (icon ? 24 : badge ? 17 : 6), cy + (icon ? 4 : capsule ? (h - 15) / 2 + 1 : 1), color);
                if (sideways) cx += width(r.text) + 32;
                else cy += icon ? 18 : lineH;
            }
        }
        if(Module.DESIGN.active() && Module.DESIGN.get("style").equals("Glass")){
            Ui.outline(ctx,0,0,w,h,capsule?h/2:5,0x88E2F6FF);
            ctx.fill(6,1,Math.max(6,w-6),2,0x50FFFFFF);
        }
        if (m.is("border") && alvo == null && !notice) Ui.outline(ctx, 0, 0, w, h, capsule ? h / 2 : 7, 0x80FFFFFF);
        ctx.getMatrices().pop();
        return new int[]{x, y, sw, sh};
    }

    /** No editor e nos ajustes, sem alvo, o cartão mostra o próprio jogador como exemplo. */
    private static net.minecraft.entity.LivingEntity target(MinecraftClient mc, Module m, boolean editing) {
        var t = Game.target;
        boolean recent = t != null && System.currentTimeMillis() - Game.hitAt < m.number("time") * 1000L && !Game.hypixel(mc);
        return recent ? t : editing ? mc.player : null;
    }

    private static String fit(String name) { return name.length() > 18 ? name.substring(0, 17) + "..." : name; }

    private static String info(MinecraftClient mc, Module m, net.minecraft.entity.LivingEntity t) {
        var parts = new ArrayList<String>();
        if (m.is("hp")) parts.add(String.format("%.1f HP", t.getHealth()));
        if (m.is("range")) parts.add(String.format("%.1f m", mc.player.distanceTo(t)));
        return String.join("   ", parts);
    }

    private static ItemStack totem;

    /** Fileira de baixo: capacete a botas, mão principal, mão secundária e totens restantes. */
    private static void gear(DrawContext ctx, Module m, net.minecraft.entity.LivingEntity t, int color) {
        int x = 4, y = 34;
        if (m.is("arm")) {
            for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                slot(ctx, t.getEquippedStack(slot), x, y);
                x += 19;
            }
            x += 5;
            slot(ctx, t.getMainHandStack(), x, y);
            slot(ctx, t.getOffHandStack(), x + 19, y);
            x += 38;
        }
        if (m.is("tot")) {
            if (totem == null) totem = new ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING);
            if (m.is("arm")) x += 5;
            slot(ctx, totem, x, y);
            text(ctx, Totems.remaining(t), x + 20, y + 5, color);
        }
    }

    /** Círculo em textura com filtro suave: sem degraus em qualquer escala de GUI. */
    private static void slot(DrawContext ctx, ItemStack stack, int x, int y) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        ctx.drawTexture(Ui.menu("slot"), x, y, 18, 18, 0, 0, 72, 72, 72, 72);
        if (!stack.isEmpty()) ctx.drawItem(stack, x + 1, y + 1);
    }

    private static float barNow, barTrail;
    private static int barOwner;
    private static long barTime;

    private static void face(DrawContext ctx, net.minecraft.client.network.AbstractClientPlayerEntity player, int x, int y) {
        if (Pulse.streamer()) { Ui.round(ctx,x,y,12,12,3,0xFF808080); return; }
        var skin = player.getSkinTextures().texture();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        ctx.drawTexture(skin, x, y, 12, 12, 8, 8, 8, 8, 64, 64);
        ctx.drawTexture(skin, x, y, 12, 12, 40, 8, 8, 8, 64, 64);
    }

    private static void card(DrawContext ctx, MinecraftClient mc, Module m, net.minecraft.entity.LivingEntity t,
                             int w, int h, int bg, int color) {
        if ((bg >>> 24) != 0) Ui.round(ctx, 0, 0, w, h, 4, bg);
        if (m.is("border")) Ui.outline(ctx, 0, 0, w, h, 4, 0x48FFFFFF);
        String name = Pulse.streamer() && Module.STREAMER.is("target") ? "Player" : t.getName().getString();
        if (t instanceof net.minecraft.client.network.AbstractClientPlayerEntity player) {
            var skin = player.getSkinTextures().texture();
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            ctx.drawTexture(skin, 4, 4, 26, 26, 8, 8, 8, 8, 64, 64);
            ctx.drawTexture(skin, 4, 4, 26, 26, 40, 8, 8, 8, 64, 64); // camada do chapéu
        } else {
            // criaturas não têm skin: mostra a inicial
            Ui.round(ctx, 4, 4, 26, 26, 4, 0x40FFFFFF);
            String first = name.isEmpty() ? "?" : name.substring(0, 1);
            text(ctx, first, 17 - width(first) / 2, 13, color);
        }
        text(ctx, fit(name), 36, 5, color);
        text(ctx, info(mc, m, t), 36, 16, 0xFFA9AFAD);
        gear(ctx, m, t, color);
        if (!m.is("hp")) return;
        float real = Math.max(0, Math.min(1, t.getHealth() / Math.max(1, t.getMaxHealth())));
        long now = System.currentTimeMillis();
        float dt = Math.min(1, (now - barTime) / 1000f);
        barTime = now;
        if (barOwner != t.getId()) { barOwner = t.getId(); barNow = real; barTrail = real; }
        barNow += (real - barNow) * Math.min(1, dt * 14);
        barTrail = barTrail < barNow ? barNow : barTrail + (barNow - barTrail) * Math.min(1, dt * 3);
        int end = w - 6 - 36;
        Ui.round(ctx, 36, 27, end, 3, 1, 0x30FFFFFF);
        Ui.round(ctx, 36, 27, Math.round(end * barTrail), 3, 1, 0x70FFFFFF);
        Ui.round(ctx, 36, 27, Math.round(end * barNow), 3, 1, color);
    }

    private static void key(DrawContext ctx, String s, boolean down, int x, int y, int w, int h, int bg) {
        String press = Module.KEYS.get("press");
        Ui.round(ctx, x, y, w, h, 5, !down || press.equals("borda") ? bg : press.equals("cinza") ? 0xE0808388 : 0xE0F4F6F5);
        if (down && press.equals("borda")) Ui.outline(ctx, x, y, w, h, 5, 0xFFF4F6F5);
        boolean filled = down && press.equals("claro");
        int color = filled ? 0xFF0A0B0C : ink(0xFFF4F6F5);
        if (s.equals("___")) {
            Ui.round(ctx, x + 19, y + 4, w - 38, 2, 1, color);
            return;
        }
        Label label = labelFor(s);
        ctx.drawText(MinecraftClient.getInstance().textRenderer, label.text(),
                x + (w - label.width()) / 2, y + (h - 8) / 2, color, !filled && shadow);
    }

    private static final String[] names = new String[4];
    private static long renewKeys;
    private static void movement(DrawContext ctx, net.minecraft.client.option.KeyBinding bind,
                                 int n, int x, int y, int bg, boolean refresh) {
        if (refresh || names[n] == null) {
            String name = bind.getBoundKeyLocalizedText().getString().toUpperCase(Locale.ROOT);
            names[n] = name.substring(0, name.offsetByCodePoints(0, Math.min(3, name.codePointCount(0,name.length()))));
        }
        key(ctx, names[n], bind.isPressed(), x, y, 22, 20, bg);
    }
    private static void keys(DrawContext ctx, MinecraftClient mc, Module m, int bg) {
        var o = mc.options;
        long now = System.nanoTime();
        boolean refresh = renewKeys == 0 || now - renewKeys >= 0;
        if (refresh) renewKeys = now + 250000000L;
        movement(ctx, o.forwardKey, 0, 23, 0, bg, refresh);
        movement(ctx, o.leftKey, 1, 0, 21, bg, refresh);
        movement(ctx, o.backKey, 2, 23, 21, bg, refresh);
        movement(ctx, o.rightKey, 3, 46, 21, bg, refresh);
        int y = 43;
        if (m.is("space")) { key(ctx, "___", o.jumpKey.isPressed(), 0, y, 68, 10, bg); y += 12; }
        if (m.is("mouse")) {
            key(ctx, "LMB", o.attackKey.isPressed(), 0, y, 33, 16, bg);
            key(ctx, "RMB", o.useKey.isPressed(), 35, y, 33, 16, bg);
        }
    }
}
