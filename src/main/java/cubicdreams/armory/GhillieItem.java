package cubicdreams.armory;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A ghillie piece: normal armour whose tooltip says what the suit is for. The hiding itself is in {@link GhillieVisibility}. */
public final class GhillieItem extends ArmorItem {
    public GhillieItem(Holder<ArmorMaterial> material, Type type, Properties properties) { super(material, type, properties); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cubicdreams_armory.ghillie", GhillieVisibility.hiddenPercent(1)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.cubicdreams_armory.ghillie_full", GhillieVisibility.hiddenPercent(4)).withStyle(ChatFormatting.GRAY));
    }
}
