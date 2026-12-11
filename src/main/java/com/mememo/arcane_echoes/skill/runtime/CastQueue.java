package com.mememo.arcane_echoes.skill.runtime;

import com.mememo.arcane_echoes.ArcaneEchoes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = ArcaneEchoes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CastQueue {

    private static final List<Task> PENDING  = new ArrayList<>();
    private static final List<Task> INCOMING = new ArrayList<>();

    private CastQueue() {}

    public static void schedule(int delayTicks, Runnable action) {
        INCOMING.add(new Task(Math.max(0, delayTicks), action));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        if (!INCOMING.isEmpty()) {
            PENDING.addAll(INCOMING);
            INCOMING.clear();
        }
        if (PENDING.isEmpty()) return;

        List<Task> ready = new ArrayList<>();
        Iterator<Task> it = PENDING.iterator();
        while (it.hasNext()) {
            Task task = it.next();
            if (--task.remaining <= 0) {
                it.remove();
                ready.add(task);
            }
        }
        for (Task task : ready) {
            try {
                task.action.run();
            } catch (Throwable t) {
                ArcaneEchoes.LOGGER.error("[CastQueue] scheduled task failed", t);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
        INCOMING.clear();
    }

    private static final class Task {
        private int remaining;
        private final Runnable action;

        private Task(int remaining, Runnable action) {
            this.remaining = remaining;
            this.action = action;
        }
    }
}
