package cubicdreams.armory.gametest;

import cubicdreams.armory.CubicDreamsArmory;
import cubicdreams.armory.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tests that use the items as a player does: crafting on a grid, taking hits, blocking, and hiding from a mob that thinks for itself. */
@GameTestHolder(CubicDreamsArmory.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlayTests {
    private static final String EMPTY = "empty";

    private static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }

    private static void crafts(GameTestHelper h, Item result, Map<Character, List<Item>> key, String... rows) {
        List<ItemStack> grid = new ArrayList<>();
        int n = 0;
        for (String row : rows)
            for (char c : row.toCharArray())
                grid.add(c == ' ' ? ItemStack.EMPTY : new ItemStack(key.get(c).get(n++ % key.get(c).size())));
        var input = CraftingInput.of(rows[0].length(), rows.length, grid);
        var found = h.getLevel().getServer().getRecipeManager().getRecipesFor(RecipeType.CRAFTING, input, h.getLevel());
        check(h, found.size() == 1, result + ": one recipe expected, found " + found.stream().map(r -> r.id().toString()).toList());
        ItemStack out = found.getFirst().value().assemble(input, h.getLevel().registryAccess());
        check(h, out.is(result) && out.getCount() == 1, result + " expected, got " + out);
    }

    /** C1: all thirteen recipes work on the crafting grid, with mixed kinds of wood and leaves, and clash with no other recipe. */
    @GameTest(template = EMPTY)
    public static void craftingOnAGrid(GameTestHelper h) {
        Map<Character, List<Item>> key = Map.of('L', List.of(Items.OAK_LOG, Items.STRIPPED_CHERRY_LOG, Items.CRIMSON_STEM), 'P', List.of(Items.BAMBOO_PLANKS),
                'B', List.of(Items.BONE), 'F', List.of(Items.OAK_LEAVES, Items.AZALEA_LEAVES), 'S', List.of(Items.STICK));
        crafts(h, ModItems.WOODEN_HELMET.get(), key, "LLL", "L L");
        crafts(h, ModItems.WOODEN_CHESTPLATE.get(), key, "L L", "LLL", "LLL");
        crafts(h, ModItems.WOODEN_LEGGINGS.get(), key, "LLL", "L L", "L L");
        crafts(h, ModItems.WOODEN_BOOTS.get(), key, "L L", "L L");
        crafts(h, ModItems.WOODEN_SHIELD.get(), key, "LLL", "LPL", "LLL");
        crafts(h, ModItems.BONE_HELMET.get(), key, "BBB", "B B");
        crafts(h, ModItems.BONE_CHESTPLATE.get(), key, "B B", "BBB", "BBB");
        crafts(h, ModItems.BONE_LEGGINGS.get(), key, "BBB", "B B", "B B");
        crafts(h, ModItems.BONE_BOOTS.get(), key, "B B", "B B");
        crafts(h, ModItems.GHILLIE_HOOD.get(), key, "FFF", "FSF");
        crafts(h, ModItems.GHILLIE_TUNIC.get(), key, "FSF", "FFF", "FFF");
        crafts(h, ModItems.GHILLIE_LEGGINGS.get(), key, "FFF", "FSF", "F F");
        crafts(h, ModItems.GHILLIE_BOOTS.get(), key, "FSF", "F F");
        h.succeed();
    }

    /** Blocks one hit of 3 from the front with this shield, and returns the wear. */
    private static int wearFromAHit(GameTestHelper h, Item shield) {
        TestPlayer p = TestPlayer.at(h, 2.5, 1, 1.5);
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 3));
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(shield));
        float health = p.getHealth();
        p.gameMode.useItem(p, h.getLevel(), p.getOffhandItem(), InteractionHand.OFF_HAND);
        for (int i = 0; i < 6; i++) p.doTick();
        check(h, p.isBlocking(), shield + ": blocking after the usual 5 ticks");
        p.hurt(h.getLevel().damageSources().mobAttack(zombie), 3.0F);
        check(h, p.getHealth() == health, shield + ": no damage through the shield");
        int wear = p.getOffhandItem().getDamageValue();
        p.disableShield();
        check(h, p.getCooldowns().isOnCooldown(shield), shield + ": an axe disables it");
        zombie.discard();
        return wear;
    }

    /** C2: a raised Wooden Shield stops a hit from the front and wears exactly like Minecraft's own (1 + the damage, unless another mod changes that). */
    @GameTest(template = EMPTY, batch = "shield")
    public static void shieldTakesAHit(GameTestHelper h) {
        // the least wear of ten hits each: in the full pack another mod saves most of the wear of any shield, by chance
        int ours = Integer.MAX_VALUE, minecrafts = Integer.MAX_VALUE;
        for (int i = 0; i < 10; i++) {
            ours = Math.min(ours, wearFromAHit(h, ModItems.WOODEN_SHIELD.get()));
            minecrafts = Math.min(minecrafts, wearFromAHit(h, Items.SHIELD));
        }
        com.mojang.logging.LogUtils.getLogger().info("Shield wear from a hit of 3: ours {}, Minecraft's {}", ours, minecrafts);
        check(h, ours == minecrafts, "wear " + minecrafts + " like Minecraft's shield, was " + ours);
        h.succeed();
    }

    /** C3: a zombie that thinks for itself, 4 blocks away, doesn't notice the full suit (it reaches 3.5), but does once the hood is off. */
    @GameTest(template = EMPTY, batch = "hiding", timeoutTicks = 400)
    public static void hidesFromARealZombie(GameTestHelper h) {
        TestPlayer p = TestPlayer.at(h, 4.5, 1, 2.5);
        h.getLevel().players().add(p);   // enough for mobs to find it, without joining for real
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        List<Item> suit = List.of(ModItems.GHILLIE_HOOD.get(), ModItems.GHILLIE_TUNIC.get(), ModItems.GHILLIE_LEGGINGS.get(), ModItems.GHILLIE_BOOTS.get());
        for (int s = 0; s < 4; s++) p.setItemSlot(slots[s], new ItemStack(suit.get(s)));
        var zombie = h.spawn(EntityType.ZOMBIE, new BlockPos(0, 1, 2));
        zombie.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        zombie.setInvulnerable(true);
        h.runAfterDelay(150, () -> {
            check(h, zombie.getTarget() == null, "not noticed in the full suit");
            p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        });
        h.runAfterDelay(151, () -> h.succeedWhen(() -> {
            check(h, zombie.getTarget() == p, "noticed without the hood");
            h.getLevel().players().remove(p);
        }));
    }

    /** C4: a hit of up to 7 damage wears a worn piece by 1, and a wooden chestplate breaks at its 48th. */
    @GameTest(template = EMPTY, batch = "wear")
    public static void armourWears(GameTestHelper h) {
        TestPlayer p = TestPlayer.at(h, 2.5, 1, 2.5);
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 4));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.WOODEN_CHESTPLATE.get()));
        for (int hit = 1; hit <= 48; hit++) {
            p.setHealth(20);
            p.invulnerableTime = 0;
            p.hurt(h.getLevel().damageSources().mobAttack(zombie), 3.0F);
            ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
            check(h, hit < 48 ? chest.getDamageValue() == hit : chest.isEmpty(), "after hit " + hit + ": " + chest + " with wear " + chest.getDamageValue());
        }
        h.succeed();
    }
}
