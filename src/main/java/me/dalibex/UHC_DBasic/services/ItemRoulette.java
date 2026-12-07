package me.dalibex.UHC_DBasic.services;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import me.dalibex.UHC_DBasic.UHC_DBasic;

/** Runs native item-sprite roulettes in player action bars. */
public final class ItemRoulette {

    private final UHC_DBasic plugin;
    private final Map<UUID, ActiveRoulette> activeByPlayer = new HashMap<>();
    private final RouletteTiming timing;

    public ItemRoulette(UHC_DBasic plugin) {
        this.plugin = plugin;
        RouletteTiming defaults = RouletteTiming.defaults();
        this.timing = RouletteTiming.of(
                plugin.getConfig().getInt("item-roulette.steps", defaults.steps()),
                plugin.getConfig().getLong("item-roulette.initial-delay-ticks", defaults.initialDelay()),
                plugin.getConfig().getLong("item-roulette.final-delay-ticks", defaults.finalDelay()),
                plugin.getConfig().getLong("item-roulette.result-hold-ticks", defaults.resultHold()));
    }

    public void start(Player player, List<Material> candidates, Material result) {
        requirePrimaryThread();
        Objects.requireNonNull(player, "player");
        List<Material> pool = validatedPool(candidates);
        ItemSpriteResolver.resolve(result);

        if (!player.isOnline()) return;

        UUID playerId = player.getUniqueId();
        cancelInternal(playerId);
        List<Material> frames = ItemRouletteAnimation.frames(
                pool, result, timing.steps(), ThreadLocalRandom.current());
        ActiveRoulette roulette = new ActiveRoulette(frames);
        activeByPlayer.put(playerId, roulette);
        try {
            showNextFrame(playerId, roulette);
        } catch (RuntimeException exception) {
            activeByPlayer.remove(playerId, roulette);
            throw exception;
        }
    }

    public boolean isActive(UUID playerId) {
        return activeByPlayer.containsKey(playerId);
    }

    public long totalDurationTicks() {
        return ItemRouletteAnimation.totalDurationTicks(
                timing.steps(), timing.initialDelay(), timing.finalDelay(), timing.resultHold());
    }

    public void cancel(UUID playerId) {
        requirePrimaryThread();
        cancelInternal(playerId);
    }

    public void cancelAll() {
        requirePrimaryThread();
        shutdown();
    }

    /** Cancels every roulette without the thread check, for plugin disable. */
    public void shutdown() {
        for (ActiveRoulette roulette : activeByPlayer.values()) roulette.cancelTask();
        activeByPlayer.clear();
    }

    private void showNextFrame(UUID playerId, ActiveRoulette roulette) {
        if (activeByPlayer.get(playerId) != roulette) return;
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) {
            cancelInternal(playerId);
            return;
        }

        Material material = roulette.frames.get(roulette.frameIndex);
        player.sendActionBar(ItemComponentRenderer.render(material));
        if (material != roulette.lastShown) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.25f, 1.2f);
            roulette.lastShown = material;
        }
        roulette.frameIndex++;

        if (roulette.frameIndex < roulette.frames.size()) {
            long delay = ItemRouletteAnimation.delayAfterFrame(
                    roulette.frameIndex - 1, roulette.frames.size(),
                    timing.initialDelay(), timing.finalDelay());
            roulette.task = Bukkit.getScheduler().runTaskLater(plugin,
                    () -> showNextFrame(playerId, roulette), delay);
        } else {
            roulette.task = Bukkit.getScheduler().runTaskLater(plugin,
                    () -> complete(playerId, roulette), timing.resultHold());
        }
    }

    private void complete(UUID playerId, ActiveRoulette roulette) {
        activeByPlayer.remove(playerId, roulette);
    }

    private void cancelInternal(UUID playerId) {
        ActiveRoulette previous = activeByPlayer.remove(playerId);
        if (previous != null) previous.cancelTask();
    }

    private static List<Material> validatedPool(List<Material> candidates) {
        Objects.requireNonNull(candidates, "candidates");
        LinkedHashSet<Material> unique = new LinkedHashSet<>();
        for (Material material : candidates) {
            ItemSpriteResolver.resolve(material);
            unique.add(material);
        }
        if (unique.isEmpty()) throw new IllegalArgumentException("Candidates cannot be empty");
        return List.copyOf(unique);
    }

    private static void requirePrimaryThread() {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("Item roulettes must be controlled from the server thread");
        }
    }

    private static final class ActiveRoulette {
        private final List<Material> frames;
        private int frameIndex;
        private Material lastShown;
        private BukkitTask task;

        private ActiveRoulette(List<Material> frames) {
            this.frames = frames;
        }

        private void cancelTask() {
            if (task != null) task.cancel();
        }
    }
}
