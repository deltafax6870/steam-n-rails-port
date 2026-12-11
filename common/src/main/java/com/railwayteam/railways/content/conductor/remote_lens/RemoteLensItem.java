/*
 * Steam 'n' Rails
 * Copyright (c) 2022-2025 The Railways Team
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.railwayteam.railways.content.conductor.remote_lens;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.util.TextUtils;
import com.simibubi.create.AllSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class RemoteLensItem extends Item {
    public RemoteLensItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.Item.TooltipContext portContext, net.minecraft.world.item.component.TooltipDisplay portDisplay, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        net.minecraft.world.level.Level level = portContext.level();
        super.appendHoverText(stack, portContext, portDisplay, tooltip, flag);
        CompoundTag tag = com.railwayteam.railways.util.ItemDataCompat.read(stack);
        if (tag != null && com.railwayteam.railways.util.NbtCompat.hasUuid(tag, "SelectedConductor")) {
            UUID conductorId = com.railwayteam.railways.util.NbtCompat.uuid(tag, "SelectedConductor");

            tooltip.accept(Component.translatable("railways.whistle.tool.bound").withStyle(ChatFormatting.DARK_GREEN));
            tooltip.accept(TextUtils.translateWithFormatting("railways.whistle.tool.conductor_id", conductorId.toString().substring(0, 5)));
            tooltip.accept(Component.translatable("railways.remote_lens.tool.bound_usage"));
        } else {
            tooltip.accept(Component.translatable("railways.remote_lens.tool.not_bound").withStyle(ChatFormatting.DARK_RED));
        }
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack pStack, @NotNull Player pPlayer,
                                                           @NotNull LivingEntity pInteractionTarget, @NotNull InteractionHand pUsedHand) {
        if (pPlayer.level().isClientSide())
            return InteractionResult.CONSUME;
        if (pInteractionTarget instanceof ConductorEntity conductor && conductor.getJob() == ConductorEntity.Job.SPY) {
            CompoundTag stackTag = com.railwayteam.railways.util.ItemDataCompat.readOrEmpty(pStack);
            com.railwayteam.railways.util.NbtCompat.putUuid(stackTag, "SelectedConductor", conductor.getUUID());
            com.railwayteam.railways.util.MessageCompat.display(pPlayer, Component.translatable("railways.remote_lens.set"), true);
            com.railwayteam.railways.util.ItemDataCompat.write(pStack, stackTag);
            pPlayer.setItemInHand(pUsedHand, pStack);
            AllSoundEvents.PECULIAR_BELL_USE.play(pPlayer.level(), null, conductor.getX(), conductor.getY(), conductor.getZ(), .5f, 1.1f);
            return InteractionResult.SUCCESS;
        }
        return super.interactLivingEntity(pStack, pPlayer, pInteractionTarget, pUsedHand);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() == null)
            return InteractionResult.FAIL;
        return use(context.getLevel(), context.getPlayer(), context.getHand());
    }

    @Override
    public @NotNull InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            CompoundTag stackTag = com.railwayteam.railways.util.ItemDataCompat.read(stack);
            if (stackTag == null || !com.railwayteam.railways.util.NbtCompat.hasUuid(stackTag, "SelectedConductor"))
                return InteractionResult.FAIL;
            UUID conductorId = com.railwayteam.railways.util.NbtCompat.uuid(stackTag, "SelectedConductor");
            if (player.isShiftKeyDown()) {
                stackTag.remove("SelectedConductor");
                com.railwayteam.railways.util.ItemDataCompat.write(stack, stackTag);
                AllSoundEvents.CONTROLLER_CLICK.play(level, null, player.blockPosition(), .5f, 1.1f);
                com.railwayteam.railways.util.MessageCompat.display(player, Component.translatable("railways.remote_lens.clear"), true);
                return InteractionResult.SUCCESS;
            }
            Entity entity = serverLevel.getEntity(conductorId);
            if (entity instanceof ConductorEntity conductor && conductor.getJob() == ConductorEntity.Job.SPY) {
                return conductor.startViewing(serverPlayer) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
            } else {
                return InteractionResult.FAIL;
            }
        } else {
            return InteractionResult.SUCCESS;
        }
    }
}
