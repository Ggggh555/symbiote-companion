package com.haitham.symbiote.entity;

import com.haitham.symbiote.dialogue.DialogueManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The symbiote companion. It follows the player that bonded it and talks when
 * right-clicked. Its dialogue lives in data/symbiote/dialogues/venom.json and its
 * memory of the player lives in the player's persistent data (see Relationship).
 */
public class SymbioteEntity extends PathfinderMob {

    @Nullable
    private UUID ownerId;

    public SymbioteEntity(EntityType<? extends SymbioteEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.ownerId == null) {
            return;
        }
        if (this.tickCount % 20 != 0) {
            return;
        }
        Player owner = this.level().getPlayerByUUID(this.ownerId);
        if (owner == null || !owner.isAlive()) {
            return;
        }
        double distance = this.distanceToSqr(owner);
        if (distance > 256.0D) {
            this.teleportTo(owner.getX() + 1.0D, owner.getY(), owner.getZ() + 1.0D);
        } else if (distance > 25.0D) {
            this.getNavigation().moveTo(owner, 1.1D);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isOwner(player)) {
            if (!this.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                DialogueManager.start(serverPlayer);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!this.level().isClientSide) {
            player.displayClientMessage(Component.literal("This symbiote belongs to someone else."), true);
        }
        return InteractionResult.CONSUME;
    }

    public void setOwner(Player player) {
        this.ownerId = player.getUUID();
        this.setPersistenceRequired();
    }

    public boolean isOwner(Player player) {
        return this.ownerId != null && this.ownerId.equals(player.getUUID());
    }

    @Nullable
    public UUID getOwnerId() {
        return this.ownerId;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ownerId != null) {
            tag.putUUID("Owner", this.ownerId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.ownerId = tag.getUUID("Owner");
        }
    }
}
