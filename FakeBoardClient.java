package pl.fakeboard;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.command.CommandSource;
import net.minecraft.text.Text;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class FakeBoardClient implements ClientModInitializer {
    /** klucz komendy -> etykieta na scoreboardzie */
    public static final Map<String, String> LABELS = new LinkedHashMap<>();
    /** etykieta -> wartosc ktora ma byc widoczna */
    public static final Map<String, String> OVERRIDES = new LinkedHashMap<>();
    /** nazwa profilu (nick) -> (etykieta -> wartosc) */
    public static final Map<String, Map<String, String>> PROFILES = new LinkedHashMap<>();

    /** czy ukrywac renderowanie innych graczy */
    public static boolean HIDE_PLAYERS = false;
    /** czy gracze maja nie miec hitboxa dla celownika */
    public static boolean NO_PLAYER_HITBOX = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    static {
        LABELS.put("nick", "Gracz");
        LABELS.put("klan", "Klan");
        LABELS.put("serca", "Serca");
        LABELS.put("czas", "Czas gry");
        LABELS.put("kasa", "Stan konta");
        LABELS.put("kille", "Zab\u00f3jstwa");
        LABELS.put("smierci", "\u015amierci");
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fakeboard.json");
    }

    private static void loadProfiles() {
        try {
            Path p = file();
            if (!Files.exists(p)) return;
            try (Reader r = Files.newBufferedReader(p)) {
                Map<String, Map<String, String>> m = GSON.fromJson(r,
                    new TypeToken<Map<String, Map<String, String>>>() {}.getType());
                if (m != null) PROFILES.putAll(m);
            }
        } catch (Exception ignored) {}
    }

    private static void saveProfiles() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(PROFILES, w);
        } catch (Exception ignored) {}
    }

    private static String findProfile(String name) {
        for (String k : PROFILES.keySet()) if (k.equalsIgnoreCase(name)) return k;
        return null;
    }

    @Override
    public void onInitializeClient() {
        loadProfiles();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var root = ClientCommandManager.literal("fb");

            // /fb <pole> <wartosc...>  - wartosc to DOWOLNY tekst (spacje, przecinki, kropki, $ itd.)
            // /fb <pole>               - bez wartosci: przywraca prawdziwa wartosc tego pola
            for (String key : LABELS.keySet()) {
                root.then(ClientCommandManager.literal(key)
                    .executes(ctx -> {
                        OVERRIDES.remove(LABELS.get(key));
                        ctx.getSource().sendFeedback(Text.literal("[FakeBoard] " + key + " = prawdziwa wartosc"));
                        return 1;
                    })
                    .then(ClientCommandManager.argument("wartosc", StringArgumentType.greedyString())
                        .executes(ctx -> {
                            String v = StringArgumentType.getString(ctx, "wartosc");
                            OVERRIDES.put(LABELS.get(key), v);
                            ctx.getSource().sendFeedback(Text.literal("[FakeBoard] " + key + " = " + v));
                            return 1;
                        })));
            }

            // /fb gracz <nick> - zaladuj zapisany profil gracza (albo tylko podmien nick)
            root.then(ClientCommandManager.literal("gracz")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .suggests((c, b) -> CommandSource.suggestMatching(PROFILES.keySet(), b))
                    .executes(ctx -> {
                        String nick = StringArgumentType.getString(ctx, "nick");
                        String found = findProfile(nick);
                        if (found != null) {
                            OVERRIDES.clear();
                            OVERRIDES.putAll(PROFILES.get(found));
                            OVERRIDES.putIfAbsent(LABELS.get("nick"), found);
                            ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Zaladowano profil: " + found));
                        } else {
                            OVERRIDES.put(LABELS.get("nick"), nick);
                            ctx.getSource().sendFeedback(Text.literal(
                                "[FakeBoard] Brak profilu '" + nick + "' - ustawiono sam nick. "
                                + "Ustaw reszte i zapisz: /fb zapisz " + nick));
                        }
                        return 1;
                    })));

            // /fb zapisz <nick> - zapisz aktualne ustawienia jako profil
            root.then(ClientCommandManager.literal("zapisz")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .executes(ctx -> {
                        String nick = StringArgumentType.getString(ctx, "nick");
                        String old = findProfile(nick);
                        if (old != null) PROFILES.remove(old);
                        Map<String, String> copy = new LinkedHashMap<>(OVERRIDES);
                        copy.putIfAbsent(LABELS.get("nick"), nick);
                        PROFILES.put(nick, copy);
                        saveProfiles();
                        ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Zapisano profil: " + nick));
                        return 1;
                    })));

            // /fb usunprofil <nick>
            root.then(ClientCommandManager.literal("usunprofil")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .suggests((c, b) -> CommandSource.suggestMatching(PROFILES.keySet(), b))
                    .executes(ctx -> {
                        String found = findProfile(StringArgumentType.getString(ctx, "nick"));
                        if (found == null) {
                            ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Nie ma takiego profilu."));
                            return 0;
                        }
                        PROFILES.remove(found);
                        saveProfiles();
                        ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Usunieto profil: " + found));
                        return 1;
                    })));

            // /fb lista
            root.then(ClientCommandManager.literal("lista").executes(ctx -> {
                ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Profile: "
                    + (PROFILES.isEmpty() ? "(brak)" : String.join(", ", PROFILES.keySet()))));
                return 1;
            }));

            root.then(ClientCommandManager.literal("reset").executes(ctx -> {
                OVERRIDES.clear();
                ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Przywrocono prawdziwe wartosci."));
                return 1;
            }));

            root.then(ClientCommandManager.literal("ukryj").executes(ctx -> {
                HIDE_PLAYERS = !HIDE_PLAYERS;
                ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Ukrywanie graczy: " + (HIDE_PLAYERS ? "WLACZONE" : "wylaczone")));
                return 1;
            }));

            root.then(ClientCommandManager.literal("przenikaj").executes(ctx -> {
                NO_PLAYER_HITBOX = !NO_PLAYER_HITBOX;
                ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Brak hitboxa graczy: " + (NO_PLAYER_HITBOX ? "WLACZONE" : "wylaczone")));
                return 1;
            }));

            dispatcher.register(root);
        });
    }
}
