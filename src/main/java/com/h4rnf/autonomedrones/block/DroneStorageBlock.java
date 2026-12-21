package com.h4rnf.autonomedrones.block;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DroneStorageBlock extends BaseEntityBlock {
    public DroneStorageBlock(Properties properties) { super(properties); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DroneStorageBlockEntity(pos, state); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof DroneStorageBlockEntity storage)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty()) {
            int before = held.getCount();
            ItemStack remainder = held.copy();
            for (int i = 0; i < storage.getContainerSize() && !remainder.isEmpty(); i++) {
                ItemStack slot = storage.getItem(i);
                if (slot.isEmpty()) {
                    int moved = Math.min(remainder.getCount(), remainder.getMaxStackSize());
                    storage.setItem(i, remainder.split(moved));
                } else if (ItemStack.isSameItemSameTags(slot, remainder) && slot.getCount() < slot.getMaxStackSize()) {
                    int moved = Math.min(remainder.getCount(), slot.getMaxStackSize() - slot.getCount());
                    slot.grow(moved); remainder.shrink(moved); storage.setChanged();
                }
            }
            int inserted = before - remainder.getCount();
            if (inserted > 0) {
                if (!player.getAbilities().instabuild) held.shrink(inserted);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BARREL_CLOSE, net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 1.15F);
                player.displayClientMessage(Component.literal("В контейнер помещено: " + inserted), true);
            } else player.displayClientMessage(Component.literal("Контейнер заполнен"), true);
        } else {
            for (int i = storage.getContainerSize() - 1; i >= 0; i--) {
                ItemStack stored = storage.getItem(i);
                if (!stored.isEmpty()) {
                    ItemStack extracted = storage.removeItem(i, stored.getCount());
                    if (!player.getInventory().add(extracted)) player.drop(extracted, false);
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BARREL_OPEN, net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 1.0F);
                    player.displayClientMessage(Component.literal("Предметы извлечены"), true);
                    break;
                }
            }
        }
        return InteractionResult.CONSUME;
    }
}