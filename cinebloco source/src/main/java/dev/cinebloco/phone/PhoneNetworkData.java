package dev.cinebloco.phone;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Server-authoritative, world-persistent registry for CineBloco phone numbers. */
public final class PhoneNetworkData extends SavedData {
    private static final String STORAGE_KEY = "cinebloco_phone_network";
    private final Map<UUID, String> numbers = new HashMap<>();
    private final Set<String> reserved = new HashSet<>();
    private final Random random = new Random();

    public static PhoneNetworkData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                PhoneNetworkData::load, PhoneNetworkData::new, STORAGE_KEY);
    }

    public synchronized String numberFor(UUID playerId) {
        String existing = numbers.get(playerId);
        if (existing != null) return existing;
        String created;
        do {
            created = String.format("+972-5%d-%03d-%04d", random.nextInt(10),
                    random.nextInt(1000), random.nextInt(10000));
        } while (reserved.contains(created));
        numbers.put(playerId, created);
        reserved.add(created);
        setDirty();
        return created;
    }

    public synchronized boolean ownsNumber(UUID playerId, String number) {
        return number != null && number.equals(numbers.get(playerId));
    }

    @Override
    public synchronized CompoundTag save(CompoundTag tag) {
        ListTag entries = new ListTag();
        numbers.forEach((id, number) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Player", id);
            entry.putString("Number", number);
            entries.add(entry);
        });
        tag.put("Numbers", entries);
        return tag;
    }

    public static PhoneNetworkData load(CompoundTag tag) {
        PhoneNetworkData data = new PhoneNetworkData();
        ListTag entries = tag.getList("Numbers", 10);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (entry.hasUUID("Player") && entry.contains("Number")) {
                UUID id = entry.getUUID("Player");
                String number = entry.getString("Number");
                if (!number.isBlank() && data.reserved.add(number)) data.numbers.put(id, number);
            }
        }
        return data;
    }
}
