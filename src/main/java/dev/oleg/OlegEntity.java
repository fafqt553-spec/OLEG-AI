package dev.oleg;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public final class OlegEntity extends PathAwareEntity {
    private int anger;

    public OlegEntity(EntityType<? extends OlegEntity> type, World world) {
        super(type, world);
        setCustomName(Text.literal("Олег"));
        setCustomNameVisible(true);
        setPersistent();
        anger = OlegConfig.get().anger;
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.add(6, new WanderAroundFarGoal(this, 0.85));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld serverWorld)) return;
        anger = OlegConfig.get().anger;
        PlayerEntity player = serverWorld.getClosestPlayer(this, 32.0);
        if (player == null) {
            getNavigation().stop();
            return;
        }
        if (anger >= 100) {
            setTarget(player);
            if (squaredDistanceTo(player) > 2.8 * 2.8) getNavigation().startMovingTo(player, 1.25);
        } else {
            setTarget(null);
            if (OlegConfig.get().follow && squaredDistanceTo(player) > 4.0) {
                getNavigation().startMovingTo(player, 1.12);
            } else {
                getNavigation().stop();
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(Items.BREAD) || held.isOf(Items.COOKED_BEEF) || held.isOf(Items.COOKED_PORKCHOP)) {
            if (!player.getAbilities().creativeMode) held.decrement(1);
            anger = Math.max(0, anger - 15);
            OlegConfig.get().anger = anger;
            OlegConfig.save();
            heal(4.0F);
            player.sendMessage(Text.literal("§bОлег: §fСпасибо! Я уже не так зол. §7(Злость: " + anger + "%)"), true);
            return ActionResult.SUCCESS;
        }
        player.sendMessage(Text.literal(anger >= 100
                ? "§cОлег: §fНе подходи ко мне!"
                : "§bОлег: §fЯ рядом. Покорми меня, чтобы улучшить настроение."), true);
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        boolean damaged = super.damage(world, source, amount);
        if (damaged && source.getAttacker() instanceof PlayerEntity player) {
            anger = Math.min(100, anger + 25);
            OlegConfig.get().anger = anger;
            OlegConfig.save();
            if (anger >= 100) {
                setTarget(player);
                player.sendMessage(Text.literal("§cОлег: §fВСЁ, ТЫ МЕНЯ ДОСТАЛ!"), true);
            }
        }
        return damaged;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("OlegAnger", anger);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        anger = nbt.getInt("OlegAnger");
    }
}
