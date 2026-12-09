package midvightmirage.payload.client.util;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.util.Map.entry;

public class ConversionUtil {
    public static Map<String, ResourceKey<BlockSoundSet>> soundTypes = Map.ofEntries(
            entry("minecraft:empty", ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.withDefaultNamespace("empty"))),
            entry("minecraft:wood", BlockSoundSets.WOOD),
            entry("minecraft:gravel", BlockSoundSets.GRAVEL),
            entry("minecraft:grass", BlockSoundSets.GRASS),
            entry("minecraft:lily_pad", BlockSoundSets.LILY_PAD),
            entry("minecraft:stone", BlockSoundSets.STONE),
            entry("minecraft:metal", BlockSoundSets.METAL),
            entry("minecraft:glass", BlockSoundSets.GLASS),
            entry("minecraft:wool", BlockSoundSets.WOOL),
            entry("minecraft:sand", BlockSoundSets.SAND),
            entry("minecraft:snow", BlockSoundSets.SNOW),
            entry("minecraft:powder_snow", BlockSoundSets.POWDER_SNOW),
            entry("minecraft:ladder", BlockSoundSets.LADDER),
            entry("minecraft:anvil", BlockSoundSets.ANVIL),
            entry("minecraft:slime_block", BlockSoundSets.SLIME_BLOCK),
            entry("minecraft:honey_block", BlockSoundSets.HONEY_BLOCK),

            entry("minecraft:netherite_block", BlockSoundSets.NETHERITE_BLOCK),

            entry("minecraft:copper", BlockSoundSets.COPPER),

            entry("minecraft:iron", BlockSoundSets.IRON)
    );

    public static class RarityConversion {
        public static Rarity stringToRarity(String str) {
            return Rarity.valueOf(str.toUpperCase());
        }

        public static String rarityToString(Rarity rarity) {
            return rarity.getSerializedName();
        }
    }

    public static class SoundTypeConversion {
        public static ResourceKey<BlockSoundSet> getSoundFromString(String string) {
            return soundTypes.get(string);
        }
    }

    public static <K, V> List<Pair<K, V>> mapToPairs(Map<K, V> map) {
        List<Pair<K, V>> pairs = new ArrayList<>();

        List<K> keys = new ArrayList<>(map.keySet());

        for (K key : keys) {
            V value = map.get(key);
            pairs.add(new Pair<>(key, value));
        }

        return pairs;
    }
}
