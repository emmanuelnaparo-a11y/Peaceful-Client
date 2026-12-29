package peaceful;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import java.net.URI;
import java.net.http.*;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.concurrent.CompletableFuture;

/** Contador de online. A URL do seu Worker vai em config/peaceful-online.txt. */
final class Online {
    static volatile int count;
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static volatile String token;
    private static long next;

    // Preferência apenas desta sessão. Desativada a cada inicialização.
    static volatile boolean share;
    static boolean friendsActive;
    private static String previous;
    private static volatile boolean sending;
    static void refreshPresence() { next = 0; }

    static void tick(MinecraftClient mc) {
        boolean counter = Module.ONLINE.active();
        if (!counter && !friendsActive) { count = 0; return; }

        var entry = mc.getCurrentServerEntry();
        String address = entry == null ? null : entry.address.toLowerCase();
        if (sending || (java.util.Objects.equals(address,previous) && System.currentTimeMillis() < next)) return;
        previous = address;
        next = System.currentTimeMillis() + 60_000;
        sending = true;
        CompletableFuture.runAsync(() -> {
            try {
                var body = new JsonObject();
                if (address != null) body.addProperty("sala", HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(address.getBytes())));
                if (share && address != null) body.addProperty("servidor", address);
                int total = request(mc, "/ping", body).get("online").getAsInt();
                count = counter ? total : 0;
            } catch (Exception e) {
                count = 0;
                System.err.println("Peaceful online: " + e.getMessage());
            } finally { sending = false; }
        });
    }

    private static String origin;
    private static Object account;

    // A autenticação do Worker substitui o token anterior. Serializar fora da thread do jogo.
    static synchronized JsonObject request(MinecraftClient mc, String route, JsonObject payload) throws Exception {
        var file = FabricLoader.getInstance().getConfigDir().resolve("peaceful-online.txt");
        if (!Files.exists(file)) throw new IllegalStateException("Online não configurado");
        var uri = URI.create(Files.readString(file).trim());
        if (!"https".equals(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo()!=null
                || uri.getQuery()!=null || uri.getFragment()!=null)
            throw new IllegalStateException("Endereço do online inválido");
        String url = uri.toString().replaceFirst("/+$", "");
        var session = mc.getSession();
        if (!url.equals(origin) || account != session) {
            token = null;
            origin = url;
            account = session;
        }
        for (int attempt=0; attempt<2; attempt++) {
            if (token == null) {
               String id = call(url + "/auth", null).get("serverId").getAsString();
               // o token da conta só vai para a Mojang
               mc.getSessionService().joinServer(session.getUuidOrNull(), session.getAccessToken(), id);
               var body = new JsonObject();
               body.addProperty("nick", session.getUsername());
               body.addProperty("serverId", id);
               token = call(url + "/auth", body).get("token").getAsString();
            }
            try { return call(url + route, payload); }
            catch (Unauthorized e) { token = null; }
        }
        throw new Unauthorized();
    }

    private static final class Unauthorized extends Exception {
        Unauthorized() { super("HTTP 401"); }
    }

    private static JsonObject call(String url, JsonObject body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10));
        if (token != null) request.header("authorization", "Bearer " + token);
        if (body != null) request.header("content-type", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString()));
        var response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 401) throw new Unauthorized();
        if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }
}
