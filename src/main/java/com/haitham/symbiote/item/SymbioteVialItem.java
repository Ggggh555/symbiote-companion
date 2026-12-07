package com.haitham.symbiote.item;

import com.haitham.symbiote.dialogue.Relationship;
import com.haitham.symbiote.entity.SymbioteEntity;
import com.haitham.symbiote.registry.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Right-click with no bonded symbiote nearby: bonds a new one in front of the player.
 * Right-click with a bonded symbiote nearby: opens the dialogue screen.
 */
public class SymbioteVialItem extends Item {

    public SymbioteVialItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            SymbioteEntity companion = findCompanion(level, player);
            if (companion == null) {
                SymbioteEntity symbiote = ModEntities.SYMBIOTE.get().create(level);
                if (symbiote != null) {
                    Vec3 look = player.getLookAngle();
                    double x = player.getX() + look.x * 2.0D;
                    double z = player.getZ() + look.z * 2.0D;
                    symbiote.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
                    symbiote.setOwner(player);
                    level.addFreshEntity(symbiote);
                    Relationship.get(player).addTrust(5);
                    player.displayClientMessage(Component.literal("Something cold crawls out of the vial and into your shadow. It is yours now."), false);
                }
            } else if (player instanceof ServerPlayer serverPlayer) {
                com.haitham.symbiote.dialogue.DialogueManager.start(serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Nullable
    public static SymbioteEntity findCompanion(Level level, Player player) {
        for (SymbioteEntity symbiote : level.getEntitiesOfClass(SymbioteEntity.class, player.getBoundingBox().inflate(48.0D))) {
            if (symbiote.isOwner(player)) {
                return symbiote;
            }
        }
        return null;
    }
}
