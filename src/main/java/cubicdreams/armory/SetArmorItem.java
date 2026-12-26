package cubicdreams.armory;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

/** Normal armour whose tooltip says what its set can do. */
public final class SetArmorItem extends ArmorItem {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final Supplier<List<Component>> about;

    public SetArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties, Supplier<List<Component>> about) {
        super(material, type, properties);
        this.about = about;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (Component line : about.get()) tooltip.add(line.copy().withStyle(ChatFormatting.GRAY));
    }

    /** How many pieces of this set someone wears, 0 to 4. */
    public static int piecesWorn(LivingEntity entity, Holder<ArmorMaterial> set) {
        int n = 0;
        for (EquipmentSlot slot : SLOTS)
            if (entity.getItemBySlot(slot).getItem() instanceof ArmorItem armor && armor.getMaterial().value() == set.value()) n++;
        return n;
    }

    public static boolean wearsAll(LivingEntity entity, Holder<ArmorMaterial> set) { return piecesWorn(entity, set) == 4; }
}
