package com.example.pixhack;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class PixHackMinigames {
    private static final String PREFIX = "[PH:";

    // Automatische Blocklist fuer grosse oeffentliche Server (24 Eintraege)
    private static final List<String> BLOCKED_PUBLIC_SERVERS = List.of(
        "hypixel.net", "hypixel",
        "minemen.club", "minemen",
        "pvplegacy.net", "pvplegacy",
        "cubecraft.net", "cubecraft",
        "pvp.land", "pvpland",
        "donutsmp.net", "donutsmp",
        "mineberry.org", "mineberry",
        "mc-complex.com", "complexgaming",
        "pika-network.net", "pikanetwork",
        "jartexnetwork.com", "jartex",
        "manacube.com", "manacube",
        "hoplite.gg", "hoplite",
        "blocksmc.com", "blocksmc",
        "saicopvp.com", "saicopvp",
        "2b2t.org", "2b2t",
        "gommehd.net", "gommehd",
        "twerion.net", "twerion",
        "cytooxien.de", "cytooxien",
        "timolia.de", "timolia",
        "hivebedrock.network", "hivebedrock", "playhive",
        "zeqa.net", "zeqa",
        "lbsg.net", "lifeboat",
        "galaxite.net", "galaxite"
    );

    // Bekannte PixHack-Spieler auf dem aktuellen Server (kleingeschrieben -> Anzeigename)
    private static final Map<String, String> PIXHACK_USERS = new HashMap<>();
    // Bereitschaft fuer /play: "YES", "NO", "NONE"
    private static final Map<String, String> PLAY_READY = new HashMap<>();

    // Eigenes Ready-Flag
    private static String selfPlayState = "NONE";

    // Timer fuer verzoegerte Antworten, Status-Anzeige, Eisen (4s = 80 Ticks) & Brot (15s = 300 Ticks)
    private static int pendingPongTicks = -1;
    private static int pendingStatusPrintTicks = -1;
    private static int ironTimerTicks = 0;
    private static int breadTimerTicks = 0;

    // --- SWORDKING 1.21.11 MINIGAME STATE ---
    public static boolean swordKingActive = false;
    public static boolean swordKingLongMode = false;
    private static final Map<String, Integer> SWORDKING_LEVELS = new HashMap<>();
    private static final Set<String> SWORDKING_PARTICIPANTS = new HashSet<>();

    // NORMAL MODE: 6 Stufen (Holz -> Netherit)
    public static final String[] SWORD_TIERS_NORMAL = {
        "§fHolzschwert",
        "§7Steinschwert",
        "§eGoldschwert",
        "§fEisenschwert",
        "§bDiamantschwert",
        "§5§lNetheritschwert"
    };

    private static final String[] SWORD_GIVE_NORMAL = {
        "give @s minecraft:wooden_sword 1",
        "give @s minecraft:stone_sword 1",
        "give @s minecraft:golden_sword 1",
        "give @s minecraft:iron_sword 1",
        "give @s minecraft:diamond_sword 1",
        "give @s minecraft:netherite_sword 1"
    };

    // LONG MODE: 18 Stufen (jeweils Basis -> Schaerfe II -> Schaerfe IV + Verbrennung)
    public static final String[] SWORD_TIERS_LONG = {
        "§fHolzschwert",
        "§fHolzschwert §e(Schaerfe II)",
        "§fHolzschwert §c(Schaerfe IV + Feuer)",
        "§7Steinschwert",
        "§7Steinschwert §e(Schaerfe II)",
        "§7Steinschwert §c(Schaerfe IV + Feuer)",
        "§eGoldschwert",
        "§eGoldschwert §e(Schaerfe II)",
        "§eGoldschwert §c(Schaerfe IV + Feuer)",
        "§fEisenschwert",
        "§fEisenschwert §e(Schaerfe II)",
        "§fEisenschwert §c(Schaerfe IV + Feuer)",
        "§bDiamantschwert",
        "§bDiamantschwert §e(Schaerfe II)",
        "§bDiamantschwert §c(Schaerfe IV + Feuer)",
        "§5Netheritschwert",
        "§5Netheritschwert §e(Schaerfe II)",
        "§5§lNetheritschwert §c(Schaerfe IV + Feuer)"
    };

    private static final String[] SWORD_GIVE_LONG = {
        "give @s minecraft:wooden_sword 1",
        "give @s minecraft:wooden_sword[minecraft:enchantments={'minecraft:sharpness':2}] 1",
        "give @s minecraft:wooden_sword[minecraft:enchantments={'minecraft:sharpness':4,'minecraft:fire_aspect':1}] 1",
        "give @s minecraft:stone_sword 1",
        "give @s minecraft:stone_sword[minecraft:enchantments={'minecraft:sharpness':2}] 1",
        "give @s minecraft:stone_sword[minecraft:enchantments={'minecraft:sharpness':4,'minecraft:fire_aspect':1}] 1",
        "give @s minecraft:golden_sword 1",
        "give @s minecraft:golden_sword[minecraft:enchantments={'minecraft:sharpness':2}] 1",
        "give @s minecraft:golden_sword[minecraft:enchantments={'minecraft:sharpness':4,'minecraft:fire_aspect':1}] 1",
        "give @s minecraft:iron_sword 1",
        "give @s minecraft:iron_sword[minecraft:enchantments={'minecraft:sharpness':2}] 1",
        "give @s minecraft:iron_sword[minecraft:enchantments={'minecraft:sharpness':4,'minecraft:fire_aspect':1}] 1",
        "give @s minecraft:diamond_sword 1",
        "give @s minecraft:diamond_sword[minecraft:enchantments={'minecraft:sharpness':2}] 1",
        "give @s minecraft:diamond_sword[minecraft:enchantments={'minecraft:sharpness':4,'minecraft:fire_aspect':1}] 1",
        "give @s minecraft:netherite_sword 1",
        "give @s minecraft:netherite_sword[minecraft:enchantments={'minecraft:sharpness':2}] 1",
        "give @s minecraft:netherite_sword[minecraft:enchantments={'minecraft:sharpness':4,'minecraft:fire_aspect':1}] 1"
    };

    private static String[] getActiveTiers() {
        return swordKingLongMode ? SWORD_TIERS_LONG : SWORD_TIERS_NORMAL;
    }

    private static String[] getActiveGiveCommands() {
        return swordKingLongMode ? SWORD_GIVE_LONG : SWORD_GIVE_NORMAL;
    }

    public static void init() {
        // 1. Eingehende Spieler-Chatnachrichten pruefen & PixHack-Protokoll verbergen
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, timestamp) -> {
            return handleIncomingText(message.getString());
        });

        // 2. Eingehende Server-/Systemnachrichten pruefen (PaperMC Chat-Plugins + Death Messages fuer SwordKing)
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (overlay) return true;
            return handleIncomingText(message.getString());
        });
    }

    public static boolean isOnBlockedPublicServer(MinecraftClient client) {
        if (client == null || client.isIntegratedServerRunning()) {
            return false;
        }
        ServerInfo serverInfo = client.getCurrentServerEntry();
        if (serverInfo == null || serverInfo.address == null) {
            return false;
        }
        String addr = serverInfo.address.toLowerCase(Locale.ROOT).trim();
        for (String blocked : BLOCKED_PUBLIC_SERVERS) {
            if (addr.contains(blocked)) {
                return true;
            }
        }
        return false;
    }

    private static boolean blockIfPublicServer(MinecraftClient client) {
        if (isOnBlockedPublicServer(client)) {
            if (client.player != null) {
                client.player.sendMessage(
                    Text.literal("§5[PixHack] §cMinigame auf diesem Server blockiert! §eAuf eigenem spielen!"),
                    false
                );
                client.player.sendMessage(
                    Text.literal("§cBlockiert — §eAuf eigenem spielen!"),
                    true
                );
            }
            return true;
        }
        return false;
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            PIXHACK_USERS.clear();
            PLAY_READY.clear();
            SWORDKING_LEVELS.clear();
            SWORDKING_PARTICIPANTS.clear();
            swordKingActive = false;
            swordKingLongMode = false;
            pendingPongTicks = -1;
            pendingStatusPrintTicks = -1;
            ironTimerTicks = 0;
            breadTimerTicks = 0;
            return;
        }

        // Falls auf einem grossen Server verbunden -> Minigame sofort blockieren
        if (isOnBlockedPublicServer(client)) {
            if (swordKingActive) {
                swordKingActive = false;
                swordKingLongMode = false;
                SWORDKING_LEVELS.clear();
                SWORDKING_PARTICIPANTS.clear();
                ironTimerTicks = 0;
                breadTimerTicks = 0;
                blockIfPublicServer(client);
            }
            pendingPongTicks = -1;
            pendingStatusPrintTicks = -1;
            return;
        }

        // Eigene Identitaet immer als PixHack-Nutzer registrieren
        String selfName = player.getName().getString();
        String selfKey = selfName.toLowerCase(Locale.ROOT);
        PIXHACK_USERS.put(selfKey, selfName);
        PLAY_READY.put(selfKey, selfPlayState);

        // Verzoegerte PONG-Antwort
        if (pendingPongTicks > 0) {
            pendingPongTicks--;
        } else if (pendingPongTicks == 0) {
            pendingPongTicks = -1;
            sendProtocol(player, "PONG:" + selfName + ":" + selfPlayState);
        }

        // Verzoegerte /status Ausgabe
        if (pendingStatusPrintTicks > 0) {
            pendingStatusPrintTicks--;
        } else if (pendingStatusPrintTicks == 0) {
            pendingStatusPrintTicks = -1;
            printStatusList(client);
        }

        // Periodische Items fuer aktive SwordKing-Teilnehmer
        if (swordKingActive && SWORDKING_PARTICIPANTS.contains(selfKey)) {
            // Alle 4 Sekunden (80 Ticks) 1 Eisen
            ironTimerTicks++;
            if (ironTimerTicks >= 80) {
                ironTimerTicks = 0;
                giveCommand(player, "give @s minecraft:iron_ingot 1");
            }

            // Alle 15 Sekunden (300 Ticks) 1 Brot
            breadTimerTicks++;
            if (breadTimerTicks >= 300) {
                breadTimerTicks = 0;
                giveCommand(player, "give @s minecraft:bread 1");
            }
        } else {
            ironTimerTicks = 0;
            breadTimerTicks = 0;
        }
    }

    // =====================================================
    // BEFEHLE: /status, /play yes|no|status|swordking [long]|stop
    // =====================================================
    public static void requestStatus() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;
        if (blockIfPublicServer(client)) return;

        String selfName = player.getName().getString();
        PIXHACK_USERS.put(selfName.toLowerCase(Locale.ROOT), selfName);
        PLAY_READY.put(selfName.toLowerCase(Locale.ROOT), selfPlayState);

        sendProtocol(player, "PING:" + selfName + ":" + selfPlayState);
        player.sendMessage(Text.literal("§5[PixHack] §7Pruefe Online-Spieler auf PixHack..."), false);
        pendingStatusPrintTicks = 25;
    }

    private static void printStatusList(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        if (player == null || handler == null) return;

        List<String> onlineNames = new ArrayList<>();
        for (PlayerListEntry entry : handler.getPlayerList()) {
            String name = entry.getProfile().name();
            if (name != null && !name.isBlank() && !onlineNames.contains(name)) {
                onlineNames.add(name);
            }
        }
        onlineNames.sort(String.CASE_INSENSITIVE_ORDER);

        player.sendMessage(Text.literal("§5§l=== PixHack Spieler-Status ==="), false);
        for (String name : onlineNames) {
            boolean hasPixHack = PIXHACK_USERS.containsKey(name.toLowerCase(Locale.ROOT));
            if (hasPixHack) {
                player.sendMessage(Text.literal("§f• " + name + " §aonline (mit Pix Hack)"), false);
            } else {
                player.sendMessage(Text.literal("§f• " + name + " §7online (ohne Pix Hack)"), false);
            }
        }
    }

    public static void setPlayReady(boolean ready) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;
        if (blockIfPublicServer(client)) return;

        String selfName = player.getName().getString();
        selfPlayState = ready ? "YES" : "NO";
        PIXHACK_USERS.put(selfName.toLowerCase(Locale.ROOT), selfName);
        PLAY_READY.put(selfName.toLowerCase(Locale.ROOT), selfPlayState);

        sendProtocol(player, "PLAY:" + selfName + ":" + selfPlayState);
        if (ready) {
            player.sendMessage(Text.literal("§5[PixHack] §aDu bist jetzt fuer Minigames angemeldet! §7(/play status zum Pruefen)"), false);
        } else {
            player.sendMessage(Text.literal("§5[PixHack] §cDu bist fuer Minigames abgemeldet."), false);
        }
    }

    public static void printPlayStatus() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;
        if (blockIfPublicServer(client)) return;

        String selfName = player.getName().getString();
        PIXHACK_USERS.put(selfName.toLowerCase(Locale.ROOT), selfName);
        PLAY_READY.put(selfName.toLowerCase(Locale.ROOT), selfPlayState);

        player.sendMessage(Text.literal("§5§l=== Minigame Lobby (/play status) ==="), false);
        List<String> keys = new ArrayList<>(PIXHACK_USERS.keySet());
        keys.sort(String.CASE_INSENSITIVE_ORDER);

        int readyCount = 0;
        for (String key : keys) {
            String display = PIXHACK_USERS.get(key);
            String state = PLAY_READY.getOrDefault(key, "NONE");
            if ("YES".equals(state)) {
                readyCount++;
                player.sendMessage(Text.literal("§f• " + display + " §a✔ Spielt mit (YES)"), false);
            } else if ("NO".equals(state)) {
                player.sendMessage(Text.literal("§f• " + display + " §c✘ Spielt nicht mit (NO)"), false);
            } else {
                player.sendMessage(Text.literal("§f• " + display + " §7• Offen"), false);
            }
        }
        player.sendMessage(
            Text.literal("§7Bereite Spieler: §e" + readyCount + " §7| Hosten (§6Premium§7): §b/play swordking §7oder §b/play swordking long"),
            false
        );
    }

    public static void startSwordKing(boolean longMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;
        if (blockIfPublicServer(client)) return;

        if (!PixHackClient.isPremiumUnlocked) {
            PixHackClient.notifyPremiumRequired(longMode ? "Minigames hosten (/play swordking long)" : "Minigames hosten (/play swordking)");
            return;
        }

        String selfName = player.getName().getString();
        if (!"YES".equals(selfPlayState)) {
            selfPlayState = "YES";
            PLAY_READY.put(selfName.toLowerCase(Locale.ROOT), "YES");
        }

        String modeTag = longMode ? "SWORDKING_LONG" : "SWORDKING";
        sendProtocol(player, "START:" + selfName + ":" + modeTag);
        activateSwordKingLocally(player, selfName, longMode);
    }

    public static void stopMinigame() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        String selfName = player.getName().getString();
        if (!isOnBlockedPublicServer(client)) {
            sendProtocol(player, "STOP:" + selfName);
        }
        swordKingActive = false;
        swordKingLongMode = false;
        SWORDKING_LEVELS.clear();
        SWORDKING_PARTICIPANTS.clear();
        ironTimerTicks = 0;
        breadTimerTicks = 0;
        player.sendMessage(Text.literal("§5[PixHack] §eMinigame wurde beendet."), false);
    }

    private static void activateSwordKingLocally(ClientPlayerEntity player, String hostName, boolean longMode) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (isOnBlockedPublicServer(client)) return;

        swordKingActive = true;
        swordKingLongMode = longMode;
        ironTimerTicks = 0;
        breadTimerTicks = 0;
        SWORDKING_LEVELS.clear();
        SWORDKING_PARTICIPANTS.clear();

        String selfKey = player.getName().getString().toLowerCase(Locale.ROOT);
        for (Map.Entry<String, String> entry : PLAY_READY.entrySet()) {
            if ("YES".equals(entry.getValue())) {
                SWORDKING_PARTICIPANTS.add(entry.getKey());
                SWORDKING_LEVELS.put(entry.getKey(), 0);
            }
        }
        SWORDKING_PARTICIPANTS.add(hostName.toLowerCase(Locale.ROOT));
        SWORDKING_LEVELS.putIfAbsent(hostName.toLowerCase(Locale.ROOT), 0);

        String[] tiers = getActiveTiers();
        String[] gives = getActiveGiveCommands();

        if (SWORDKING_PARTICIPANTS.contains(selfKey)) {
            if (longMode) {
                player.sendMessage(Text.literal("§6§l⚔ SWORDKING LONG (18 STUFEN) GESTARTET! ⚔"), false);
                player.sendMessage(Text.literal("§eHost: §f" + hostName + " §7| Start: " + tiers[0] + " §7+ §6Werkbank"), false);
                player.sendMessage(Text.literal("§7Jedes Schwert: Basis → §eSchaerfe II §7→ §cSchaerfe IV + Feuer §7| Ziel: §6OP-Goldapfel!"), false);
                player.sendMessage(Text.literal("§7Alle 4s: §f1 Eisen §7| Alle 15s: §61 Brot §7| Pro Kill: §b2 Diamanten"), false);
            } else {
                player.sendMessage(Text.literal("§6§l⚔ SWORDKING (6 STUFEN) GESTARTET! ⚔"), false);
                player.sendMessage(Text.literal("§eHost: §f" + hostName + " §7| Start: " + tiers[0] + " §7+ §6Werkbank"), false);
                player.sendMessage(Text.literal("§7Alle 4s: §f1 Eisen §7| Alle 15s: §61 Brot §7| Pro Kill: §b2 Diamanten §7| Ziel: §6100 Netherit-Bloecke!"), false);
            }
            giveCommand(player, "give @s minecraft:crafting_table 1");
            giveCommand(player, gives[0]);
        } else {
            player.sendMessage(
                Text.literal("§5[PixHack] §e" + hostName + " hat §6SwordKing" + (longMode ? " Long" : "") + " §egestartet (du bist auf NO)."),
                false
            );
        }
    }

    private static void giveCommand(ClientPlayerEntity player, String cmd) {
        if (player != null && player.networkHandler != null) {
            player.networkHandler.sendChatCommand(cmd);
        }
    }

    // =====================================================
    // EINGEHENDE NACHRICHTEN & PROTOKOLL-PARSER
    // =====================================================
    private static boolean handleIncomingText(String raw) {
        if (raw == null || raw.isEmpty()) return true;

        MinecraftClient client = MinecraftClient.getInstance();
        if (isOnBlockedPublicServer(client)) {
            return true;
        }

        int idx = raw.indexOf(PREFIX);
        if (idx >= 0) {
            int end = raw.indexOf(']', idx);
            if (end > idx) {
                String payload = raw.substring(idx + PREFIX.length(), end);
                processProtocolPayload(payload);
                return false;
            }
        }

        if (swordKingActive) {
            checkDeathMessageForSwordKing(raw);
        }
        return true;
    }

    private static void processProtocolPayload(String payload) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null || isOnBlockedPublicServer(client)) return;

        String selfName = player.getName().getString();
        String[] parts = payload.split(":");
        if (parts.length < 2) return;

        String type = parts[0];
        String senderName = parts[1];
        String senderKey = senderName.toLowerCase(Locale.ROOT);
        boolean isSelf = senderName.equalsIgnoreCase(selfName);

        PIXHACK_USERS.put(senderKey, senderName);

        switch (type) {
            case "PING" -> {
                if (parts.length >= 3) {
                    PLAY_READY.put(senderKey, parts[2]);
                }
                if (!isSelf) {
                    pendingPongTicks = ThreadLocalRandom.current().nextInt(2, 9);
                }
            }
            case "PONG" -> {
                if (parts.length >= 3) {
                    PLAY_READY.put(senderKey, parts[2]);
                }
            }
            case "PLAY" -> {
                if (parts.length >= 3) {
                    String state = parts[2];
                    PLAY_READY.put(senderKey, state);
                    if (!isSelf) {
                        if ("YES".equals(state)) {
                            player.sendMessage(Text.literal("§5[PixHack] §a" + senderName + " spielt beim Minigame mit! (YES)"), false);
                        } else {
                            player.sendMessage(Text.literal("§5[PixHack] §c" + senderName + " spielt nicht mit. (NO)"), false);
                        }
                    }
                }
            }
            case "START" -> {
                if (!isSelf && parts.length >= 3) {
                    if ("SWORDKING".equals(parts[2])) {
                        activateSwordKingLocally(player, senderName, false);
                    } else if ("SWORDKING_LONG".equals(parts[2])) {
                        activateSwordKingLocally(player, senderName, true);
                    }
                }
            }
            case "SK" -> {
                if (parts.length >= 3) {
                    try {
                        int lvl = Integer.parseInt(parts[2]);
                        SWORDKING_PARTICIPANTS.add(senderKey);
                        SWORDKING_LEVELS.put(senderKey, lvl);
                        String[] tiers = getActiveTiers();
                        if (!isSelf) {
                            if (lvl < tiers.length) {
                                player.sendMessage(
                                    Text.literal("§6[SwordKing] §f" + senderName + " §eist jetzt auf Stufe §f" + (lvl + 1) + "/" + tiers.length + ": " + tiers[lvl]),
                                    false
                                );
                            } else {
                                String reward = swordKingLongMode ? "§61 OP-Goldapfel" : "§6100 Netherit-Bloecke";
                                player.sendMessage(
                                    Text.literal("§6§l[SWORDKING SIEG] §e" + senderName + " §fhat alle Stufen gemeistert und erhaelt " + reward + "§f!"),
                                    false
                                );
                                swordKingActive = false;
                                swordKingLongMode = false;
                                ironTimerTicks = 0;
                                breadTimerTicks = 0;
                            }
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            case "STOP" -> {
                if (!isSelf && swordKingActive) {
                    swordKingActive = false;
                    swordKingLongMode = false;
                    SWORDKING_LEVELS.clear();
                    SWORDKING_PARTICIPANTS.clear();
                    ironTimerTicks = 0;
                    breadTimerTicks = 0;
                    player.sendMessage(Text.literal("§5[PixHack] §e" + senderName + " hat das Minigame beendet."), false);
                }
            }
        }
    }

    private static void checkDeathMessageForSwordKing(String raw) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        String selfName = player.getName().getString();
        String selfKey = selfName.toLowerCase(Locale.ROOT);
        if (!SWORDKING_PARTICIPANTS.contains(selfKey)) return;

        String lower = raw.toLowerCase(Locale.ROOT);
        String selfLower = selfName.toLowerCase(Locale.ROOT);
        boolean killedBySelf =
            lower.contains("by " + selfLower)
            || lower.contains("von " + selfLower)
            || lower.contains("durch " + selfLower);

        if (killedBySelf && !lower.startsWith(selfLower + " ")) {
            // Pro Kill immer 2 Diamanten
            giveCommand(player, "give @s minecraft:diamond 2");

            String[] tiers = getActiveTiers();
            String[] gives = getActiveGiveCommands();

            int nextLevel = SWORDKING_LEVELS.getOrDefault(selfKey, 0) + 1;
            SWORDKING_LEVELS.put(selfKey, nextLevel);
            sendProtocol(player, "SK:" + selfName + ":" + nextLevel);

            if (nextLevel < tiers.length) {
                player.sendMessage(
                    Text.literal("§6§lLEVEL UP! §b+2 Diamanten §7| Stufe " + (nextLevel + 1) + "/" + tiers.length + ": " + tiers[nextLevel]),
                    true
                );
                giveCommand(player, gives[nextLevel]);
            } else {
                if (swordKingLongMode) {
                    giveCommand(player, "give @s minecraft:enchanted_golden_apple 1");
                    player.sendMessage(
                        Text.literal("§6§l★ DU BIST DER SWORDKING! ★ §eAlle 18 Long-Stufen gemeistert — Belohnung: §61 OP-Goldapfel§e!"),
                        false
                    );
                } else {
                    giveCommand(player, "give @s minecraft:netherite_block 100");
                    player.sendMessage(
                        Text.literal("§6§l★ DU BIST DER SWORDKING! ★ §eDu hast §5Netherit §egemeistert und bekommst §6100 Netherit-Bloecke§e!"),
                        false
                    );
                }
                swordKingActive = false;
                swordKingLongMode = false;
                ironTimerTicks = 0;
                breadTimerTicks = 0;
            }
        }
    }

    public static String getSelfSwordKingHudLine() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return "";
        String selfKey = client.player.getName().getString().toLowerCase(Locale.ROOT);
        String[] tiers = getActiveTiers();
        int lvl = SWORDKING_LEVELS.getOrDefault(selfKey, 0);
        String sword = lvl < tiers.length ? tiers[lvl] : "§6§lSWORDKING";
        int ironSec = Math.max(1, (80 - ironTimerTicks + 19) / 20);
        int breadSec = Math.max(1, (300 - breadTimerTicks + 19) / 20);
        String modeLabel = swordKingLongMode ? "SwordKing Long" : "SwordKing";
        return "§6⚔ " + modeLabel + " §7[" + (lvl + 1) + "/" + tiers.length + "] " + sword + " §7| Fe:" + ironSec + "s Brot:" + breadSec + "s";
    }

    public static String getLeaderSwordKingHudLine() {
        if (SWORDKING_LEVELS.isEmpty()) return "";
        Map.Entry<String, Integer> top = SWORDKING_LEVELS.entrySet().stream()
            .max(Comparator.comparingInt(Map.Entry::getValue))
            .orElse(null);
        if (top == null) return "";
        String name = PIXHACK_USERS.getOrDefault(top.getKey(), top.getKey());
        return "§7Leader: §e" + name + " §7(Kills: " + top.getValue() + "/" + getActiveTiers().length + ")";
    }

    private static void sendProtocol(ClientPlayerEntity player, String payload) {
        if (player.networkHandler != null) {
            player.networkHandler.sendChatMessage(PREFIX + payload + "]");
        }
    }
}
