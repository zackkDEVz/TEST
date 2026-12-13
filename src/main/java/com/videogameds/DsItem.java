package com.videogameds;

import com.videogameds.client.ClientHooks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DsItem extends Item {
    public static final String OPEN = "Open";
    public static final String ANIM = "Anim";
    /** Ticks de animacao (2 ticks por quadro do modelo, 7 quadros). */
    public static final int MAX_ANIM = 12;

    public final DsColor color;

    public DsItem(Properties props, DsColor color) {
        super(props);
        this.color = color;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        CompoundTag tag = stack.getOrCreateTag();
        boolean open = tag.getBoolean(OPEN);

        if (player.isShiftKeyDown() && open) {
            if (!level.isClientSide) tag.putBoolean(OPEN, false);
            level.playSound(player, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.PLAYERS, 0.6f, 1.6f);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (!open) {
            if (!level.isClientSide) tag.putBoolean(OPEN, true);
            level.playSound(player, player.blockPosition(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.6f, 1.6f);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (level.isClientSide) {
            DsColor c = color;
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openScreen(c));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide) return;
        CompoundTag t = stack.getTag();
        if (t == null) return;
        boolean open = t.getBoolean(OPEN);
        int a = t.getInt(ANIM);
        if (open && a < MAX_ANIM) t.putInt(ANIM, a + 1);
        else if (!open && a > 0) t.putInt(ANIM, a - 1);
    }

    /** Evita a "pulada" de reequipar a cada tick da animacao. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("tooltip.videogameds.1"));
        tips.add(Component.translatable("tooltip.videogameds.2"));
        tips.add(Component.translatable("tooltip.videogameds.3"));
    }
}
