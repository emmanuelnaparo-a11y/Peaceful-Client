package peaceful;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javax.imageio.ImageIO;
import javax.naming.directory.InitialDirContext;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Hashtable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Status de um servidor (mensagem, jogadores, ping, ícone). Só Java puro: serve em todas as versões. */
final class ServerStatus {
    static final int ICON = 64;
    volatile boolean done, up;
    volatile String motd = "";
    volatile int players, max, ping;
    volatile byte[] icon;   // PNG em preto e branco, ICON x ICON

    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "peaceful-ping");
        t.setDaemon(true);
        return t;
    });

    static ServerStatus query(String address) {
        ServerStatus s = new ServerStatus();
        POOL.execute(() -> {
            try { s.read(address); }
            catch (Exception e) { s.up = false; }
            s.done = true;
        });
        return s;
    }

    private void read(String address) throws Exception {
        String host = address.trim();
        int port = 25565, colon = host.lastIndexOf(':');
        boolean plain = colon < 0 || host.indexOf(':') != colon && !host.startsWith("[");
        if (!plain) { port = Integer.parseInt(host.substring(colon + 1)); host = host.substring(0, colon); }
        host = host.replace("[", "").replace("]", "");
        String target = host;
        if (plain) try {   // registro SRV, como o próprio jogo faz
            Hashtable<String, String> env = new Hashtable<>();
            env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            env.put("com.sun.jndi.dns.timeout.retries", "1");
            var a = new InitialDirContext(env).getAttributes("_minecraft._tcp." + host, new String[]{"SRV"}).get("srv");
            if (a != null) {
                String[] p = a.get().toString().split(" ");
                port = Integer.parseInt(p[2]);
                target = p[3].replaceAll("\\.$", "");
            }
        } catch (Exception ignored) { }
        try (Socket sock = new Socket()) {
            sock.connect(new InetSocketAddress(target, port), 4000);
            sock.setSoTimeout(4000);
            DataOutputStream out = new DataOutputStream(sock.getOutputStream());
            DataInputStream in = new DataInputStream(new BufferedInputStream(sock.getInputStream()));
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream hello = new DataOutputStream(bytes);
            byte[] name = host.getBytes(StandardCharsets.UTF_8);
            hello.write(0);
            varInt(hello, -1);
            varInt(hello, name.length);
            hello.write(name);
            hello.writeShort(port);
            varInt(hello, 1);
            varInt(out, bytes.size());
            bytes.writeTo(out);
            out.write(new byte[]{1, 0});
            out.flush();
            varInt(in);
            varInt(in);
            int length = varInt(in);
            if (length < 0 || length > 1 << 20) throw new IOException("resposta grande demais");
            byte[] json = new byte[length];
            in.readFully(json);
            long start = System.nanoTime();
            try {
                out.write(new byte[]{9, 1});
                out.writeLong(start);
                out.flush();
                in.readFully(new byte[10]);
            } catch (IOException ignored) { }
            ping = (int) ((System.nanoTime() - start) / 1_000_000);
            parse(new String(json, StandardCharsets.UTF_8));
        }
    }

    private void parse(String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        StringBuilder text = new StringBuilder();
        flatten(o.get("description"), text, 0);
        motd = text.toString().replaceAll("\\s+", " ").trim();
        if (o.has("players")) {
            JsonObject p = o.getAsJsonObject("players");
            players = p.get("online").getAsInt();
            max = p.get("max").getAsInt();
        }
        up = true;
        if (o.has("favicon")) try { icon = gray(o.get("favicon").getAsString()); }
        catch (Exception ignored) { }
    }

    /** Junta o texto guardando as cores como códigos §; cor #rrggbb vira §#rrggbb. */
    private static void flatten(JsonElement e, StringBuilder to, int depth) { flatten(e, to, depth, ""); }

    private static void flatten(JsonElement e, StringBuilder to, int depth, String color) {
        if (e == null || e.isJsonNull() || depth > 16 || to.length() > 900) return;
        if (e.isJsonPrimitive()) to.append(color).append(e.getAsString());
        else if (e.isJsonArray()) e.getAsJsonArray().forEach(x -> flatten(x, to, depth + 1, color));
        else {
            JsonObject o = e.getAsJsonObject();
            String own = o.has("color") ? Motd.code(o.get("color").getAsString(), color) : color;
            flatten(o.get("text"), to, depth + 1, own);
            flatten(o.get("extra"), to, depth + 1, own);
        }
    }

    private static byte[] gray(String favicon) throws IOException {
        byte[] png = Base64.getMimeDecoder().decode(favicon.substring(favicon.indexOf(',') + 1));
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(png));
        if (img == null || img.getWidth() != ICON || img.getHeight() != ICON) return null;
        BufferedImage out = new BufferedImage(ICON, ICON, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < ICON; y++)
            for (int x = 0; x < ICON; x++) {
                int c = img.getRGB(x, y);
                // cantos redondos (raio 12), com a borda suavizada
                double dx = Math.max(0, 12 - Math.min(x + .5, ICON - x - .5)), dy = Math.max(0, 12 - Math.min(y + .5, ICON - y - .5));
                int alpha = (int) ((c >>> 24) * Math.max(0, Math.min(1, 12.5 - Math.hypot(dx, dy))));
                out.setRGB(x, y, alpha << 24 | c & 0xFFFFFF);
            }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(out, "png", bytes);
        return bytes.toByteArray();
    }

    private static void varInt(DataOutputStream out, int v) throws IOException {
        while ((v & ~127) != 0) { out.write(v & 127 | 128); v >>>= 7; }
        out.write(v);
    }

    private static int varInt(DataInputStream in) throws IOException {
        int v = 0;
        for (int i = 0; i < 35; i += 7) {
            int b = in.readUnsignedByte();
            v |= (b & 127) << i;
            if ((b & 128) == 0) return v;
        }
        throw new IOException("número inválido");
    }
}
