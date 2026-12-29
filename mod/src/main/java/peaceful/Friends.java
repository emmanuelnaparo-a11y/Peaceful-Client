package peaceful;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Chamado sob demanda. A futura tela deve aplicar os resultados com mc.execute. */
final class Friends {
    record Friend(String nick, boolean online, String server) {}
    record Snapshot(List<Friend> friends, List<String> pending) {}

    static CompletableFuture<Snapshot> list(MinecraftClient mc) {
        return send(mc, "/amigos", new JsonObject()).thenApply(data -> {
            var friends = new ArrayList<Friend>();
            var pending = new ArrayList<String>();
            for (var item : data.getAsJsonArray("amigos")) {
                var f = item.getAsJsonObject();
                var server = f.get("servidor");
                boolean online = f.get("online").getAsBoolean();
                friends.add(new Friend(f.get("nick").getAsString(), online,
                    online && server != null && !server.isJsonNull() ? server.getAsString() : null));
            }
            for (var nick : data.getAsJsonArray("pedidos")) pending.add(nick.getAsString());
            return new Snapshot(List.copyOf(friends), List.copyOf(pending));
        });
    }

    static CompletableFuture<Void> requestOrAccept(MinecraftClient mc, String nick) {
        return change(mc, "/amigos/pedir", nick);
    }

    static CompletableFuture<Void> remove(MinecraftClient mc, String nick) {
        return change(mc, "/amigos/remover", nick);
    }

    private static CompletableFuture<Void> change(MinecraftClient mc, String route, String nick) {
        if (nick == null || !nick.matches("[a-zA-Z0-9_]{1,16}"))
            return CompletableFuture.failedFuture(new IllegalArgumentException("Nick inválido"));
        var body = new JsonObject();
        body.addProperty("nick", nick);
        return send(mc, route, body).thenApply(result -> null);
    }

    private static CompletableFuture<JsonObject> send(MinecraftClient mc, String route, JsonObject body) {
        return CompletableFuture.supplyAsync(() -> {
            try { return Online.request(mc, route, body); }
            catch (Exception e) { throw new CompletionException(e); }
        });
    }
}
