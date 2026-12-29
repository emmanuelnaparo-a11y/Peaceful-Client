package peaceful;

import java.util.ArrayList;
import java.util.List;

/** Lê os códigos de cor da mensagem do servidor (§a e §#rrggbb). */
final class Motd {
    record Run(String text, int color) { }

    private static final String CODES = "0123456789abcdef";
    private static final int[] RGB = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};
    private static final String[] NAMES = {"black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple", "gold", "gray",
            "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white"};

    /** Código para a cor de um componente JSON; nome desconhecido mantém a cor de fora. */
    static String code(String name, String outer) {
        if (name.matches("#[0-9a-fA-F]{6}")) return "§" + name;
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equals(name)) return "§" + CODES.charAt(i);
        return outer;
    }

    static List<Run> runs(String s, int base) {
        List<Run> out = new ArrayList<>();
        StringBuilder text = new StringBuilder();
        int color = base;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '§' || i + 1 >= s.length()) { text.append(c); continue; }
            int next = color;
            char k = Character.toLowerCase(s.charAt(i + 1));
            if (k == '#' && i + 8 <= s.length() && s.substring(i + 2, i + 8).matches("[0-9a-fA-F]{6}")) {
                next = Integer.parseInt(s.substring(i + 2, i + 8), 16);
                i += 7;
            } else if (k == 'x' && i + 14 <= s.length() && s.substring(i + 2, i + 14).matches("(§[0-9a-fA-F]){6}")) {
                next = Integer.parseInt(s.substring(i + 2, i + 14).replace("§", ""), 16);
                i += 13;
            } else {
                int n = CODES.indexOf(k);
                if (n >= 0) next = RGB[n];
                else if (k == 'r') next = base;
                i++;
            }
            if (next != color && !text.isEmpty()) { out.add(new Run(text.toString(), color)); text.setLength(0); }
            color = next;
        }
        if (!text.isEmpty()) out.add(new Run(text.toString(), color));
        return out;
    }
}
