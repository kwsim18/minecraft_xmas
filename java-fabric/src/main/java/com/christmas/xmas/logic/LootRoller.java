package com.christmas.xmas.logic;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Weighted gift block loot. Weights and ranges mirror shared-assets/spec.json
 * and the Bedrock script (bedrock/ChristmasPack_BP/scripts/main.js).
 */
public final class LootRoller {
    public enum Tier {
        COMMON(55),
        UNCOMMON(28),
        RARE(12),
        JACKPOT(5);

        public final int weight;

        Tier(int weight) {
            this.weight = weight;
        }
    }

    public record Entry(Item item, int min, int max) {
        ItemStack roll(RandomSource random) {
            int count = min + random.nextInt(max - min + 1);
            return new ItemStack(item, count);
        }
    }

    public record Result(Tier tier, List<ItemStack> drops) {
    }

    private static final List<Entry> COMMON_DROPS = List.of(
            new Entry(Items.COOKIE, 2, 4),
            new Entry(Items.SNOWBALL, 4, 8),
            new Entry(Items.COAL, 1, 2),
            new Entry(Items.IRON_NUGGET, 4, 8)
    );

    private static final List<Entry> UNCOMMON_DROPS = List.of(
            new Entry(Items.EMERALD, 1, 2),
            new Entry(Items.GOLDEN_APPLE, 1, 1),
            new Entry(Items.DIAMOND, 1, 1)
    );

    private static final List<Entry> RARE_DROPS = List.of(
            new Entry(Items.DIAMOND, 2, 3),
            new Entry(Items.FIREWORK_ROCKET, 3, 3)
    );

    private static final List<Entry> JACKPOT_DROPS = List.of(
            new Entry(Items.NETHERITE_INGOT, 1, 1)
    );

    private LootRoller() {
    }

    public static Result roll(RandomSource random) {
        int total = 0;
        for (Tier tier : Tier.values()) {
            total += tier.weight;
        }

        int roll = random.nextInt(total);
        Tier selected = Tier.COMMON;
        for (Tier tier : Tier.values()) {
            roll -= tier.weight;
            if (roll < 0) {
                selected = tier;
                break;
            }
        }

        List<Entry> entries = switch (selected) {
            case COMMON -> COMMON_DROPS;
            case UNCOMMON -> UNCOMMON_DROPS;
            case RARE -> RARE_DROPS;
            case JACKPOT -> JACKPOT_DROPS;
        };

        List<ItemStack> drops = new ArrayList<>();
        for (Entry entry : entries) {
            drops.add(entry.roll(random));
        }
        return new Result(selected, drops);
    }

    /** Bonus drops when a Krampus wave mob dies (mirrors Bedrock main.js BOSS.bonusDrops). */
    public static List<ItemStack> bossBonusDrops() {
        return List.of(
                new ItemStack(Items.NETHERITE_INGOT, 1),
                new ItemStack(Items.DIAMOND, 2)
        );
    }
}
