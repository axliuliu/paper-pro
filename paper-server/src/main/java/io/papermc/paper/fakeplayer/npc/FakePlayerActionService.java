package io.papermc.paper.fakeplayer.npc;

import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

/**
 * Runs occasional, lightweight NPC actions so fake players do not appear to be
 * completely idle. Actions are submitted to the server main thread and only
 * touch the registered NPC entity state; no client packets are required.
 */
public final class FakePlayerActionService {

    private static final Logger LOGGER = Logger.getLogger("FakePlayerActions");
    private static final long MIN_DELAY_MS = 3L * 60L * 1000L;
    private static final long MAX_DELAY_MS = 6L * 60L * 1000L;

    private static final List<String> SPANISH_MESSAGES = List.of(
            "¡Hola a todos!",
            "¿Cómo están hoy?",
            "¡Buenos días!",
            "¡Qué tal, gente!",
            "Estoy explorando el mundo.",
            "¡Buen juego para todos!",
            "Hola, ¿alguien más por aquí?",
            "Un placer estar en el servidor."
    );

    private final FakePlayerService playerService;
    private final SecureRandom random = new SecureRandom();
    private Thread thread;
    private volatile boolean running;

    public FakePlayerActionService(FakePlayerService playerService) {
        this.playerService = playerService;
    }

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        thread = new Thread(this::loop, "FakePlayer-Actions");
        thread.setDaemon(true);
        thread.start();
    }

    public synchronized void shutdown() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    private void loop() {
        while (running) {
            sleep(nextDelayMs());
            if (!running) {
                return;
            }

            List<ServerPlayer> players = new ArrayList<>(playerService.registeredPlayers());
            if (players.isEmpty()) {
                continue;
            }

            ServerPlayer npc = players.get(random.nextInt(players.size()));
            MinecraftServer server = npc.getServer();
            if (server == null || !server.isRunning() || !npc.isAlive()) {
                continue;
            }

            server.execute(() -> perform(npc));
        }
    }

    private void perform(ServerPlayer npc) {
        if (!npc.isAlive()) {
            return;
        }

        switch (random.nextInt(4)) {
            case 0 -> lookAround(npc);
            case 1 -> wave(npc);
            case 2 -> shortStep(npc);
            default -> saySpanish(npc);
        }
    }

    private void lookAround(ServerPlayer npc) {
        float yaw = random.nextFloat() * 360.0F;
        float pitch = (random.nextFloat() - 0.5F) * 20.0F;
        npc.forceSetRotation(yaw, pitch);
    }

    private void wave(ServerPlayer npc) {
        npc.swing(InteractionHand.MAIN_HAND);
    }

    private void shortStep(ServerPlayer npc) {
        npc.setSprinting(true);
        npc.moveRelative(0.6F, new Vec3(0.0D, 0.0D, 1.0D));
        npc.setSprinting(false);
    }

    private void saySpanish(ServerPlayer npc) {
        MinecraftServer server = npc.getServer();
        String name = npc.gameProfile.getName();
        if (name == null || name.isBlank()) {
            name = npc.getScoreboardName();
        }
        String message = SPANISH_MESSAGES.get(random.nextInt(SPANISH_MESSAGES.size()));
        LOGGER.info(String.format(Locale.ROOT, "[FakePlayer] %s: %s", name, message));

        if (server != null && server.getPlayerList() != null) {
            PlayerChatMessage chatMessage = PlayerChatMessage
                    .unsigned(npc.getUUID(), message)
                    .withUnsignedContent(Component.literal(message));
            ChatType.Bound chatType = ChatType.bind(ChatType.CHAT, npc);
            server.getPlayerList().broadcastChatMessage(chatMessage, npc, chatType);
        }
    }

    private long nextDelayMs() {
        long range = MAX_DELAY_MS - MIN_DELAY_MS;
        return MIN_DELAY_MS + (long) (random.nextDouble() * range);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running = false;
        }
    }
}
