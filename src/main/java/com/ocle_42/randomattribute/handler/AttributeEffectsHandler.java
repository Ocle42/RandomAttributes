package com.ocle_42.randomattribute.handler;

import com.ocle_42.oclelib.util.OcleItemData;
import com.ocle_42.randomattribute.RandomAttributes;
import com.ocle_42.randomattribute.config.ModConfig;
import com.ocle_42.randomattribute.reload.DeedCategory;
import com.ocle_42.randomattribute.registry.ModAttributes;
import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = "randomattributes")
public class AttributeEffectsHandler {
    private static double norm(Holder<Attribute> attr, double value) {
        if (value == 0) return 0;
        double result = Math.abs(value) >= 1.0 ? value / 100.0 : value;
        double cap = 1.0;
        if (attr == ModAttributes.DURABILITY_RETENTION || attr == ModAttributes.HEALING_BONUS || attr == ModAttributes.PROJECTILE_DAMAGE) cap = 0.5;
        else if (attr == ModAttributes.EXPERIENCE_BOOST) cap = 1.0;
        else if (attr == ModAttributes.ARMOR_PENETRATION || attr == ModAttributes.DRAW_SPEED) cap = 0.4;
        else if (attr == ModAttributes.AUTO_SMELT_CHANCE || attr == ModAttributes.BULWARK) cap = 0.35;
        else if (attr == ModAttributes.CRITICAL_STRIKE_CHANCE || attr == ModAttributes.LIFE_STEAL || attr == ModAttributes.ADRENALINE) cap = 0.3;
        return Math.min(Math.abs(result), cap) * Math.signum(result);
    }

    private static double valueOf(Player player, Holder<Attribute> attr) {
        return player.getAttribute(attr) == null ? 0 : norm(attr, player.getAttributeValue(attr));
    }

    @SubscribeEvent
    public static void onEntityKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player) || player.level().isClientSide()) return;

        ItemStack weapon = player.getMainHandItem();
        if (!weapon.isEmpty() && RandomAttributes.RANDOM.nextFloat() < 0.6f) {
            RandomAttributes.recordDeed(weapon, player, DeedCategory.COMBAT, 12);
        }

        double adrenaline = valueOf(player, ModAttributes.ADRENALINE);
        if (adrenaline > 0) {
            int duration = (int) (40 + adrenaline * 400);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 0, false, true));
            if (adrenaline > 0.15) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, Math.max(40, duration / 2), 0, false, true));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide) return;

        ItemStack tool = player.getMainHandItem();
        if (!tool.isEmpty() && RandomAttributes.RANDOM.nextFloat() < 0.2f) {
            RandomAttributes.recordDeed(tool, player, DeedCategory.MINING, 10);
        }
        applyDurabilityRetention(player);
    }

    @SubscribeEvent
    public static void onEntityAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide) return;
        applyDurabilityRetention(player);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player) || player.level().isClientSide()) return;

        ServerLevel serverLevel = (ServerLevel) player.level();
        BlockState state = event.getState();
        double rawLuck = player.getAttribute(Attributes.LUCK) != null ? player.getAttributeValue(Attributes.LUCK) : 0;
        double luck = Math.max(0, Math.abs(rawLuck) >= 1.0 ? rawLuck * 0.15 : rawLuck);
        double autoSmelt = Math.max(0, valueOf(player, ModAttributes.AUTO_SMELT_CHANCE));
        double expBoost = valueOf(player, ModAttributes.EXPERIENCE_BOOST);

        if (luck == 0 && autoSmelt == 0 && expBoost <= 0) return;

        boolean isOre = state.is(Tags.Blocks.ORES);
        boolean isLog = state.is(BlockTags.LOGS);
        boolean smeltThisBlock = autoSmelt > 0 && RandomAttributes.RANDOM.nextDouble() < autoSmelt;

        int luckMultiplier = luckMultiplier(luck);

        int bonusXp = 0;
        boolean silkTouchOreDrop = false;
        for (ItemEntity itemEntity : event.getDrops()) {
            ItemStack dropStack = itemEntity.getItem();
            if (dropStack.getItem() == state.getBlock().asItem() && isOre) {
                silkTouchOreDrop = true;
            }
            if (luckMultiplier > 1 && (isOre || isLog)) {
                dropStack.setCount(dropStack.getCount() * luckMultiplier);
                itemEntity.setItem(dropStack);
            }
            if (smeltThisBlock && (isOre || isLog)) {
                ItemStack smelted = trySmelt(serverLevel, dropStack);
                if (!smelted.isEmpty()) {
                    itemEntity.setItem(smelted);
                    bonusXp += dropStack.getCount();
                }
            }
        }

        int totalXp = event.getDroppedExperience() + bonusXp;
        if (expBoost > 0 && totalXp > 0) {
            totalXp = (int) Math.round(totalXp * (1.0 + expBoost));
            if (isOre && !silkTouchOreDrop) {
                int min = ModConfig.ORE_BONUS_XP_MIN.get();
                int max = ModConfig.ORE_BONUS_XP_MAX.get();
                totalXp += min + (max > min ? RandomAttributes.RANDOM.nextInt(max - min + 1) : 0);
            }
        }
        if (totalXp != event.getDroppedExperience()) {
            event.setDroppedExperience(totalXp);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel serverLevel)) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;

        double autoSmelt = Math.max(0, valueOf(player, ModAttributes.AUTO_SMELT_CHANCE));
        double luck = normalizedLuck(player);
        if (autoSmelt == 0 && luck == 0) return;

        boolean smelt = autoSmelt > 0 && RandomAttributes.RANDOM.nextDouble() < autoSmelt;
        int multiplier = luckMultiplier(luck);

        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (smelt) {
                ItemStack cooked = trySmelt(serverLevel, stack);
                if (!cooked.isEmpty()) {
                    stack = cooked;
                    drop.setItem(stack);
                }
            }

            if (multiplier > 1 && stack.getMaxStackSize() > 1) {
                stack.setCount(stack.getCount() * multiplier);
                drop.setItem(stack);
            }
        }
    }

    private static int luckMultiplier(double luck) {
        if (luck <= 0) return 1;
        int multiplier = 1;
        double remaining = luck;
        while (remaining >= 1.0) {
            multiplier++;
            remaining -= 1.0;
        }
        if (remaining > 0 && RandomAttributes.RANDOM.nextDouble() < remaining) {
            multiplier++;
        }
        return multiplier;
    }

    private static double normalizedLuck(Player player) {
        double raw = player.getAttribute(Attributes.LUCK) != null ? player.getAttributeValue(Attributes.LUCK) : 0;
        return Math.max(0, Math.abs(raw) >= 1.0 ? raw * 0.15 : raw);
    }

    private static ItemStack trySmelt(ServerLevel level, ItemStack input) {
        Optional<RecipeHolder<SmeltingRecipe>> recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(input), level);
        if (recipe.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = recipe.get().value().getResultItem(level.registryAccess()).copy();
        if (result.isEmpty()) return ItemStack.EMPTY;
        result.setCount(input.getCount());
        return result;
    }

    private static void applyDurabilityRetention(Player player) {
        double value = valueOf(player, ModAttributes.DURABILITY_RETENTION);
        if (value == 0) return;
        ItemStack handItem = player.getMainHandItem();
        if (!handItem.isDamageableItem()) return;

        if (value > 0 && RandomAttributes.RANDOM.nextDouble() < value) {
            if (handItem.getDamageValue() > 0) {
                handItem.setDamageValue(handItem.getDamageValue() - 1);
            }
        } else if (value < 0 && RandomAttributes.RANDOM.nextDouble() < Math.abs(value) && player.level() instanceof ServerLevel serverLevel) {
            ServerPlayer serverPlayer = player instanceof ServerPlayer ? (ServerPlayer) player : null;
            handItem.hurtAndBreak(1, serverLevel, serverPlayer, item -> player.onEquippedItemBroken(item, EquipmentSlot.MAINHAND));
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();

        if (target instanceof Player player) {
            if (!player.level().isClientSide() && event.getSource().getEntity() instanceof LivingEntity) {
                for (ItemStack armor : player.getInventory().armor) {
                    if (!armor.isEmpty() && RandomAttributes.RANDOM.nextFloat() < 0.25f) {
                        RandomAttributes.recordDeed(armor, player, DeedCategory.DEFENSE, 2);
                    }
                }
            }

            double bulwark = valueOf(player, ModAttributes.BULWARK);
            if (bulwark > 0) {
                event.setAmount((float) (event.getAmount() * (1.0 - bulwark)));
            } else if (bulwark < 0) {
                event.setAmount((float) (event.getAmount() * (1.0 + Math.abs(bulwark))));
            }
        }

        if (!(event.getSource().getEntity() instanceof Player attacker)) return;
        if (event.getSource().getDirectEntity() != attacker) return;

        double critChance = valueOf(attacker, ModAttributes.CRITICAL_STRIKE_CHANCE);
        if (critChance > 0 && RandomAttributes.RANDOM.nextDouble() < critChance) {
            event.setAmount(event.getAmount() * 1.5f);
            attacker.level().playSound(null, attacker.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.6f, 1.3f);
        } else if (critChance < 0 && RandomAttributes.RANDOM.nextDouble() < Math.abs(critChance)) {
            event.setAmount(event.getAmount() * 0.6f);
        }

        double pen = valueOf(attacker, ModAttributes.ARMOR_PENETRATION);
        int targetArmor = target.getArmorValue();
        if (pen > 0 && targetArmor > 0 && RandomAttributes.RANDOM.nextDouble() < pen) {
            event.setAmount(event.getAmount() + targetArmor * 0.5f);
        }

        double lifeSteal = valueOf(attacker, ModAttributes.LIFE_STEAL);
        if (lifeSteal > 0 && RandomAttributes.RANDOM.nextDouble() < lifeSteal) {
            attacker.heal(event.getAmount() * 0.25f);
        }
    }

    @SubscribeEvent
    public static void onProjectileShoot(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof Player player)) return;

        if (!player.level().isClientSide()) {
            ItemStack ranged = RandomAttributeUtil.isRangedWeapon(player.getMainHandItem()) ? player.getMainHandItem()
                    : RandomAttributeUtil.isRangedWeapon(player.getOffhandItem()) ? player.getOffhandItem() : ItemStack.EMPTY;
            if (!ranged.isEmpty() && RandomAttributes.RANDOM.nextFloat() < 0.5f) {
                RandomAttributes.recordDeed(ranged, player, DeedCategory.RANGED, 6);
            }
        }

        double projectileDamage = valueOf(player, ModAttributes.PROJECTILE_DAMAGE);
        if (projectileDamage > 0) {
            arrow.setBaseDamage(arrow.getBaseDamage() * (1.0 + projectileDamage));
        } else if (projectileDamage < 0) {
            arrow.setBaseDamage(arrow.getBaseDamage() * Math.max(0.1, 1.0 - Math.abs(projectileDamage)));
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        double healBonus = valueOf(player, ModAttributes.HEALING_BONUS);
        if (healBonus > 0) {
            event.setAmount((float) (event.getAmount() * (1.0 + healBonus)));
        } else if (healBonus < 0) {
            event.setAmount((float) (event.getAmount() * Math.max(0.1, 1.0 - Math.abs(healBonus))));
        }
    }

    @SubscribeEvent
    public static void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!RandomAttributeUtil.isRangedWeapon(event.getItem())) return;

        double drawSpeed = valueOf(player, ModAttributes.DRAW_SPEED);
        if (drawSpeed > 0 && RandomAttributes.RANDOM.nextDouble() < drawSpeed) {
            event.setDuration(event.getDuration() - 1);
        } else if (drawSpeed < 0 && RandomAttributes.RANDOM.nextDouble() < Math.abs(drawSpeed)) {
            event.setDuration(event.getDuration() + 1);
        }
    }

    @SubscribeEvent
    public static void onLivingXpDrop(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player == null) return;
        double boost = valueOf(player, ModAttributes.EXPERIENCE_BOOST);
        if (boost != 0) {
            int modifiedXp = (int) Math.round(event.getDroppedExperience() * (1.0 + Math.max(-0.9, boost)));
            event.setDroppedExperience(Math.max(0, modifiedXp));
        }
    }
}
