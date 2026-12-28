package com.xiaoyue.celestial_myriad.content.magic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.*;
import java.util.function.BooleanSupplier;

public class SpellTaskManager {

    private static final Map<ServerLevel, SpellTaskManager> LEVELS = new IdentityHashMap<>();

    private final List<BooleanSupplier> tasks = new ArrayList<>();
    private final Map<Key, BooleanSupplier> unique = new HashMap<>();
    private final TreeMap<Long, List<Runnable>> delayed = new TreeMap<>();
    private final Set<Entity> moved = new HashSet<>();

    private long nextTick;

    private SpellTaskManager() {
    }

    public static SpellTaskManager get(ServerLevel level) {
        return LEVELS.computeIfAbsent(level, lv -> new SpellTaskManager());
    }

    public static void unload(ServerLevel level) {
        LEVELS.remove(level);
    }

    public static void tick(ServerLevel level) {
        var manager = LEVELS.get(level);
        if (manager == null) return;
        manager.run(level.getGameTime());
        if (manager.tasks.isEmpty() && manager.delayed.isEmpty()) LEVELS.remove(level, manager);
    }

    public void add(BooleanSupplier task) {
        tasks.add(task);
    }

    public void add(CMSpell spell, Entity target, BooleanSupplier task) {
        var key = new Key(spell, target);
        if (unique.put(key, task) != null) return;
        add(() -> {
            var current = unique.get(key);
            if (current.getAsBoolean()) return true;
            // 执行期间可能已经用同一个键刷新了法术。
            return !unique.remove(key, current);
        });
    }

    public boolean has(CMSpell spell, Entity target) {
        return unique.containsKey(new Key(spell, target));
    }

    public void schedule(long time, Runnable task) {
        delayed.computeIfAbsent(Math.max(time, nextTick), t -> new ArrayList<>()).add(task);
    }

    public boolean claimMovement(Entity entity) {
        return moved.add(entity);
    }

    private void run(long time) {
        // 本刻回调中追加的任务留到下一刻，避免递归施法。
        nextTick = time + 1;
        int count = tasks.size();
        while (!delayed.isEmpty() && delayed.firstKey() <= time) {
            for (var task : delayed.pollFirstEntry().getValue()) task.run();
        }
        int keep = 0;
        for (int i = 0; i < count; i++) {
            var task = tasks.get(i);
            if (!task.getAsBoolean()) continue;
            if (keep != i) tasks.set(keep, task);
            keep++;
        }
        if (keep < count) tasks.subList(keep, count).clear();
        moved.clear();
    }

    private record Key(CMSpell spell, Entity target) {
    }
}
