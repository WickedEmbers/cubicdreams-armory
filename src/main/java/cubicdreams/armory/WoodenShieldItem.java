package cubicdreams.armory;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A normal shield, but arrows can get stuck in the bark: see {@link WoodAndBone}. */
public final class WoodenShieldItem extends ShieldItem {
    public WoodenShieldItem(Properties properties) { super(properties); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cubicdreams_armory.shield").withStyle(ChatFormatting.GRAY));
    }
}
