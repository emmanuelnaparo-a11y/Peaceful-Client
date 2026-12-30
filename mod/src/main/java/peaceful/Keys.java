package peaceful;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import java.util.ArrayList;
import java.util.List;

/** Teclas do Peaceful: as 4 principais (também nos Controles do jogo) e os atalhos de módulo. */
final class Keys {
    static final String[] NAMES = {"Abrir menu", "Zoom", "Freelook", "Waypoint"};
    static KeyBinding[] main;

    static String label(int code) { return InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString(); }

    static String mainLabel(int i) { return main[i].isUnbound() ? "nenhuma" : main[i].getBoundKeyLocalizedText().getString(); }

    static void setMain(int i, int code) {
        main[i].setBoundKey(code <= 0 ? InputUtil.UNKNOWN_KEY : InputUtil.Type.KEYSYM.createFromCode(code));
        store();
    }

    static void set(int i, InputUtil.Key key) {
        main[i].setBoundKey(key);
        store();
    }

    /** Volta as 4 teclas ao padrão e limpa os atalhos de módulo. */
    static void restore() {
        for (KeyBinding b : main) b.setBoundKey(b.getDefaultKey());
        for (Module m : Module.values()) m.hotkey = 0;
        store();
        Peaceful.save();
    }

    private static void store() {
        KeyBinding.updateKeysByCode();
        MinecraftClient.getInstance().options.write();
    }

    /** Aviso para a tecla principal i, ou "" se não houver conflito. */
    static String conflictMain(int i) {
        if (main[i].isUnbound()) return "";
        return describe(KeyBindingHelper.getBoundKeyOf(main[i]), main[i], null);
    }

    static String conflictModule(Module m) {
        return m.hotkey > 0 ? describe(InputUtil.Type.KEYSYM.createFromCode(m.hotkey), null, m) : "";
    }

    private static String describe(InputUtil.Key key, KeyBinding self, Module me) {
        List<String> used = new ArrayList<>();
        List<KeyBinding> ours = List.of(main);
        for (int i = 0; i < main.length; i++)
            if (main[i] != self && KeyBindingHelper.getBoundKeyOf(main[i]).equals(key)) used.add(NAMES[i]);
        for (Module m : Module.values())
            if (m != me && m.hotkey > 0 && InputUtil.Type.KEYSYM.createFromCode(m.hotkey).equals(key)) used.add(m.title);
        for (KeyBinding b : MinecraftClient.getInstance().options.allKeys)
            if (!ours.contains(b) && KeyBindingHelper.getBoundKeyOf(b).equals(key)) { used.add("Controles do jogo"); break; }
        if (used.isEmpty()) return "";
        return "! também em: " + Lang.t(used.get(0)) + (used.size() > 1 ? " +" + (used.size() - 1) : "");
    }
}
