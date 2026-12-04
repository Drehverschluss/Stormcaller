package com.drehverschluss.stormcaller.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Config files of Stormcaller that are not valid JSON (and so were left as they are). Besides the error in the log,
 * operators get one red chat line per file when they join and after every {@code /reload}; a client of a remote
 * server shows its own broken files to its player (see {@code StormcallerClient}).
 */
public final class ConfigProblems {
    /**
     * @param file   {@code config/stormcaller/<name>.json}
     * @param detail what is wrong (from Gson)
     * @param kept   true: the values in effect before stay (after {@code /reload}); false: the defaults apply
     */
    public record Problem(String file, String detail, boolean kept) {
        public Component message() {
            return Component.translatable(kept ? "message.stormcaller.config_broken_kept" : "message.stormcaller.config_broken",
                    file, detail).withStyle(ChatFormatting.RED);
        }
    }

    private static final Map<String, Problem> PROBLEMS = new LinkedHashMap<>();

    private ConfigProblems() {}

    public static synchronized void report(String file, String detail, boolean kept) {
        PROBLEMS.put(file, new Problem(file, detail, kept));
    }

    public static synchronized void clear(String file) {
        PROBLEMS.remove(file);
    }

    public static synchronized List<Problem> all() {
        return new ArrayList<>(PROBLEMS.values());
    }

    /** Operators: permission level 2, or the owner of a single player / LAN world. */
    public static boolean isOperator(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        return player.hasPermissions(2) || server != null && server.isSingleplayerOwner(player.getGameProfile());
    }

    /** One chat line per broken file, if the player is an operator. */
    public static void tellIfOperator(ServerPlayer player) {
        if (!isOperator(player)) {
            return;
        }
        for (Problem problem : all()) {
            player.sendSystemMessage(problem.message());
        }
    }

    public static void tellOperators(MinecraftServer server) {
        if (all().isEmpty()) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            tellIfOperator(player);
        }
    }
}
