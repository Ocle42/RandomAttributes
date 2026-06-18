package com.ocle_42.randomattribute.handler;

import com.ocle_42.randomattribute.util.RandomAttributeUtil;
import com.ocle_42.randomattribute.RandomAttributes;
import com.ocle_42.randomattribute.config.ModConfig;
import com.ocle_42.randomattribute.registry.ModAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import com.ocle_42.oclelib.util.OcleItemData;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@SuppressWarnings({"all", "null", "unchecked", "deprecation"})
@Mod.EventBusSubscriber(modid = RandomAttributes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AttributeEffectsHandler {

    private static boolean isCleaving = false;
    private static java.lang.reflect.Field tickCountField;
    static {
        try {
            tickCountField = net.minecraft.world.item.ItemCooldowns.class.getDeclaredField("tickCount");
            tickCountField.setAccessible(true);
        } catch (Exception e) {}
    }

    private static double norm(net.minecraft.world.entity.ai.attributes.Attribute attr, double value) {
        if (value == 0) return 0;
        double absValue = Math.abs(value);
        double result = absValue >= 1.0 ? value / 100.0 : value;
        if (ModConfig.EXPERIMENTAL_REBALANCE.get()) {
            double cap = 1024.0;
            if (attr == ModAttributes.DURABILITY_RETENTION.get() || attr == ModAttributes.FIRE_SUPPRESSION.get()) cap = 0.90;
            else if (attr == ModAttributes.EXPERIENCE_BOOST.get() || attr == ModAttributes.HEALING_BONUS.get() || attr == ModAttributes.ITEM_MAGNET.get()) cap = 5.0;
            else if (attr == ModAttributes.PROJECTILE_DAMAGE.get() || attr == ModAttributes.PROJECTILE_SPEED.get()) cap = 10.0;
            else if (attr == ModAttributes.MAGIC_RESISTANCE.get()) cap = 0.80;
            else if (attr == ModAttributes.STEALTH.get()) cap = 0.85;
            else if (attr == ModAttributes.DODGE_CHANCE.get()) cap = 0.75;
            else if (attr == ModAttributes.COOLDOWN_REDUCTION.get()) cap = 0.80;
            else if (attr == ModAttributes.THORNS.get() || attr == ModAttributes.FALL_RESISTANCE.get() || attr == ModAttributes.EXECUTIONER.get() || attr == ModAttributes.FROST_STRIKE.get() || attr == ModAttributes.ENDER_INTERFERENCE.get() || attr == ModAttributes.MIDAS_STRIKE.get()) cap = 1.0;
            else if (attr == ModAttributes.CLEAVE.get() || attr == ModAttributes.FIRST_STRIKE.get()) cap = 5.0;
            else cap = 1.0;
            if (Math.abs(result) > cap) result = cap * Math.signum(result);
        }
        return result;
    }

    private static void addDeviceXp(ItemStack stack, Player player, int amount) {
        if (!OcleItemData.getBoolean(stack, RandomAttributeUtil.NBT_PROCESSED)) return;
        int currentLevel = OcleItemData.getInt(stack, RandomAttributeUtil.NBT_ITEM_LEVEL);
        if (currentLevel >= ModConfig.MAX_ITEM_LEVEL.get()) return;

        int scaledAmount = (int) Math.max(1, amount * ModConfig.BALANCE_MODE.get().xpMultiplier);
        int xp = OcleItemData.getInt(stack, RandomAttributeUtil.NBT_ITEM_XP) + scaledAmount;
        int xpPerLevel = RandomAttributeUtil.getRequiredXp(stack, currentLevel);
        
        if (xp >= xpPerLevel) {
            xp -= xpPerLevel;
            OcleItemData.setInt(stack, RandomAttributeUtil.NBT_ITEM_LEVEL, currentLevel + 1);
            
            List<net.minecraft.nbt.CompoundTag> list = OcleItemData.getCompoundList(stack, RandomAttributeUtil.NBT_MODIFIERS_LIST);
            double multiplier = ModConfig.EXPERIMENTAL_REBALANCE.get() ? 1.08 : 1.15;
            for (net.minecraft.nbt.CompoundTag tag : list) {
                double attrAmount = tag.getDouble("amount");
                if (attrAmount > 0) attrAmount *= multiplier;
                else { attrAmount /= multiplier; if (attrAmount > -0.01) attrAmount = 0.01; }
                tag.putDouble("amount", attrAmount);
            }
            OcleItemData.setCompoundList(stack, RandomAttributeUtil.NBT_MODIFIERS_LIST, list);
            
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4f, 1.5f);
        }
        OcleItemData.setInt(stack, RandomAttributeUtil.NBT_ITEM_XP, xp);
    }

    @SubscribeEvent
    public static void onEntityKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            if (player.level().isClientSide()) return;
            ItemStack stack = player.getMainHandItem();
            if (!stack.isEmpty() && RandomAttributeUtil.RANDOM.nextFloat() < 0.5f) {
                addDeviceXp(stack, player, 10);
            }
            if (player.getAttribute(ModAttributes.MIDAS_STRIKE.get()) != null) {
                double midas = norm(ModAttributes.MIDAS_STRIKE.get(), player.getAttributeValue(ModAttributes.MIDAS_STRIKE.get()));
                if (midas > 0 && RandomAttributeUtil.RANDOM.nextDouble() < midas) {
                    ItemEntity gold = new ItemEntity(player.level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), new ItemStack(Items.GOLD_NUGGET));
                    player.level().addFreshEntity(gold);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;
        Player player = event.getPlayer();
        if (player == null || player.level().isClientSide()) return;

        ItemStack tool = player.getMainHandItem();
        if (!tool.isEmpty() && RandomAttributeUtil.RANDOM.nextFloat() < 0.1f) {
            addDeviceXp(tool, player, 10);
        }

        BlockState state = event.getState();
        ServerLevel serverLevel = (ServerLevel) player.level();
        BlockPos pos = event.getPos();
        
        double rawLuck = player.getAttribute(Attributes.LUCK) != null ? player.getAttributeValue(Attributes.LUCK) : 0;
        double luck = Math.abs(rawLuck) >= 1.0 ? rawLuck * 0.15 : rawLuck;
        double autoSmelt = player.getAttribute(ModAttributes.AUTO_SMELT_CHANCE.get()) != null ? norm(ModAttributes.AUTO_SMELT_CHANCE.get(), player.getAttributeValue(ModAttributes.AUTO_SMELT_CHANCE.get())) : 0;
        double expBoost = player.getAttribute(ModAttributes.EXPERIENCE_BOOST.get()) != null ? norm(ModAttributes.EXPERIENCE_BOOST.get(), player.getAttributeValue(ModAttributes.EXPERIENCE_BOOST.get())) : 0;

        boolean hasLuck = luck != 0;
        boolean hasAutoSmelt = autoSmelt != 0;
        boolean hasExpBoost = expBoost != 0;

        if (hasLuck || hasAutoSmelt || hasExpBoost) {
            boolean isOre = state.is(Tags.Blocks.ORES);
            boolean isLog = state.is(BlockTags.LOGS);
            
            boolean smeltThisBlock = autoSmelt > 0 && RandomAttributeUtil.RANDOM.nextDouble() < autoSmelt;
            boolean dropNothing = luck < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(luck);
            
            int luckMultiplier = 1;
            if (luck > 0) {
                double tempLuck = luck;
                while (tempLuck >= 1.0) { luckMultiplier++; tempLuck -= 1.0; }
                if (tempLuck > 0 && RandomAttributeUtil.RANDOM.nextDouble() < tempLuck) luckMultiplier++;
            }
            
            if (isOre || isLog) {
                if (dropNothing) {
                    breakBlockCleanly(serverLevel, pos, state, player);
                    damageMiningTool(player, tool);
                    event.setCanceled(true);
                    applyDurabilityRetention(player);
                    return;
                }

                if (smeltThisBlock) {
                    BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
                    List<ItemStack> baseDrops = Block.getDrops(state, serverLevel, pos, blockEntity, player, tool);
                    for (ItemStack drop : baseDrops) {
                        ItemStack result = drop.copy();
                        boolean isSilkTouch = drop.getItem() == state.getBlock().asItem() && isOre;
                        if (!isSilkTouch && luckMultiplier > 1) {
                            result.setCount(result.getCount() * luckMultiplier);
                        }
                        if (!isSilkTouch) {
                            Optional<net.minecraft.world.item.crafting.SmeltingRecipe> recipe = serverLevel.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(drop), serverLevel);
                            if (recipe.isPresent()) {
                                ItemStack smelted = recipe.get().getResultItem(serverLevel.registryAccess()).copy();
                                smelted.setCount(result.getCount());
                                result = smelted;
                            }
                        }
                        Block.popResource(serverLevel, pos, result);
                    }
                    breakBlockCleanly(serverLevel, pos, state, player);
                    int xp = boostedXp(event.getExpToDrop(), expBoost, isOre);
                    if (xp > 0) ExperienceOrb.award(serverLevel, net.minecraft.world.phys.Vec3.atCenterOf(pos), xp);
                    damageMiningTool(player, tool);
                    event.setCanceled(true);
                    applyDurabilityRetention(player);
                    return;
                }

                if (luck > 0 && luckMultiplier > 1) {
                    BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
                    List<ItemStack> baseDrops = Block.getDrops(state, serverLevel, pos, blockEntity, player, tool);
                    int bonus = luckMultiplier - 1;
                    for (ItemStack drop : baseDrops) {
                        boolean isSilkTouch = drop.getItem() == state.getBlock().asItem() && isOre;
                        if (isSilkTouch) continue;
                        ItemStack extra = drop.copy();
                        extra.setCount(extra.getCount() * bonus);
                        Block.popResource(serverLevel, pos, extra);
                    }
                }
            }

            if (expBoost > 0 && event.getExpToDrop() > 0) {
                event.setExpToDrop(boostedXp(event.getExpToDrop(), expBoost, isOre));
            }
        }
        applyDurabilityRetention(player);
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.getAttribute(ModAttributes.MINING_SPEED.get()) != null) {
            double speedMultiplier = norm(ModAttributes.MINING_SPEED.get(), player.getAttributeValue(ModAttributes.MINING_SPEED.get()));
            if (speedMultiplier != 0) {
                event.setNewSpeed((float) (event.getOriginalSpeed() * (1.0 + speedMultiplier)));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (target instanceof Player player) {
            if (player.getAttribute(ModAttributes.DODGE_CHANCE.get()) != null) {
                double dodge = norm(ModAttributes.DODGE_CHANCE.get(), player.getAttributeValue(ModAttributes.DODGE_CHANCE.get()));
                if (dodge > 0 && RandomAttributeUtil.RANDOM.nextDouble() < dodge) {
                    event.setCanceled(true);
                    player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.5f, 1.5f);
                    if (player.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, player.getX(), player.getY() + 1.0, player.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
                    }
                }
            }
            if (event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
                if (player.getAttribute(ModAttributes.FIRE_SUPPRESSION.get()) != null) {
                    double fireSupp = norm(ModAttributes.FIRE_SUPPRESSION.get(), player.getAttributeValue(ModAttributes.FIRE_SUPPRESSION.get()));
                    if (fireSupp > 0 && RandomAttributeUtil.RANDOM.nextDouble() < fireSupp) {
                        event.setCanceled(true);
                        player.clearFire();
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target instanceof Player player) {
            if (!player.level().isClientSide() && event.getSource().getEntity() instanceof LivingEntity) {
                for (ItemStack armor : player.getInventory().armor) {
                    if (!armor.isEmpty() && RandomAttributeUtil.RANDOM.nextFloat() < 0.2f) addDeviceXp(armor, player, 1);
                }
            }
            if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
                if (player.getAttribute(ModAttributes.MAGIC_RESISTANCE.get()) != null) {
                    double magicRes = norm(ModAttributes.MAGIC_RESISTANCE.get(), player.getAttributeValue(ModAttributes.MAGIC_RESISTANCE.get()));
                    if (magicRes > 0 && RandomAttributeUtil.RANDOM.nextDouble() < magicRes) event.setAmount(event.getAmount() * 0.5f);
                    else if (magicRes < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(magicRes)) event.setAmount(event.getAmount() * 1.5f);
                }
            }
            if (player.getAttribute(ModAttributes.DODGE_CHANCE.get()) != null) {
                double dodge = norm(ModAttributes.DODGE_CHANCE.get(), player.getAttributeValue(ModAttributes.DODGE_CHANCE.get()));
                if (dodge < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(dodge)) event.setAmount(event.getAmount() * 1.5f);
            }
            if (event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
                if (player.getAttribute(ModAttributes.FALL_RESISTANCE.get()) != null) {
                    double fallRes = norm(ModAttributes.FALL_RESISTANCE.get(), player.getAttributeValue(ModAttributes.FALL_RESISTANCE.get()));
                    if (fallRes > 0) event.setAmount((float) (event.getAmount() * Math.max(0.0, 1.0 - fallRes)));
                    else if (fallRes < 0) event.setAmount((float) (event.getAmount() * (1.0 + Math.abs(fallRes))));
                }
            }
            if (event.getSource().getEntity() instanceof LivingEntity attackerEntity && event.getSource().getDirectEntity() == attackerEntity) {
                if (player.getAttribute(ModAttributes.THORNS.get()) != null) {
                    double thorns = norm(ModAttributes.THORNS.get(), player.getAttributeValue(ModAttributes.THORNS.get()));
                    if (thorns > 0 && RandomAttributeUtil.RANDOM.nextDouble() < thorns) {
                        attackerEntity.hurt(player.damageSources().thorns(player), event.getAmount() * 0.5f);
                    }
                }
                if (player.getAttribute(ModAttributes.ENDER_INTERFERENCE.get()) != null) {
                    double ender = norm(ModAttributes.ENDER_INTERFERENCE.get(), player.getAttributeValue(ModAttributes.ENDER_INTERFERENCE.get()));
                    if (ender > 0 && RandomAttributeUtil.RANDOM.nextDouble() < ender) {
                        attackerEntity.randomTeleport(attackerEntity.getX() + (RandomAttributeUtil.RANDOM.nextDouble() - 0.5D) * 16.0D, attackerEntity.getY() + (double) (RandomAttributeUtil.RANDOM.nextInt(16) - 8), attackerEntity.getZ() + (RandomAttributeUtil.RANDOM.nextDouble() - 0.5D) * 16.0D, true);
                    }
                }
            }
        }
        
        if (event.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow) {
            if (arrow.getPersistentData().contains("RandomAttributes_Venom")) {
                double venom = arrow.getPersistentData().getDouble("RandomAttributes_Venom");
                if (RandomAttributeUtil.RANDOM.nextDouble() < venom) target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            }
            if (arrow.getPersistentData().contains("RandomAttributes_Frost")) {
                double frost = arrow.getPersistentData().getDouble("RandomAttributes_Frost");
                if (RandomAttributeUtil.RANDOM.nextDouble() < frost) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            }
        }

        if (event.getSource().getEntity() instanceof Player attacker) {
            boolean isMelee = event.getSource().getDirectEntity() == attacker;
            
            if (attacker.getAttribute(ModAttributes.FIRST_STRIKE.get()) != null) {
                double firstStrike = norm(ModAttributes.FIRST_STRIKE.get(), attacker.getAttributeValue(ModAttributes.FIRST_STRIKE.get()));
                if (firstStrike > 0 && target.getHealth() >= target.getMaxHealth()) event.setAmount((float) (event.getAmount() * (1.0 + firstStrike)));
                else if (firstStrike < 0 && target.getHealth() >= target.getMaxHealth()) event.setAmount((float) (event.getAmount() * Math.max(0.1, 1.0 - Math.abs(firstStrike))));
            }
            if (attacker.getAttribute(ModAttributes.EXECUTIONER.get()) != null) {
                double exec = norm(ModAttributes.EXECUTIONER.get(), attacker.getAttributeValue(ModAttributes.EXECUTIONER.get()));
                if (exec > 0 && target.getHealth() <= target.getMaxHealth() * 0.25f && RandomAttributeUtil.RANDOM.nextDouble() < exec) event.setAmount(10000f);
            }
            
            if (isMelee) {
                if (attacker.getAttribute(ModAttributes.CRITICAL_STRIKE_CHANCE.get()) != null) {
                    double critChance = norm(ModAttributes.CRITICAL_STRIKE_CHANCE.get(), attacker.getAttributeValue(ModAttributes.CRITICAL_STRIKE_CHANCE.get()));
                    if (critChance > 0 && RandomAttributeUtil.RANDOM.nextDouble() < critChance) event.setAmount(event.getAmount() * 1.5f);
                    else if (critChance < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(critChance)) event.setAmount(event.getAmount() * 0.5f);
                }
                if (attacker.getAttribute(ModAttributes.ARMOR_PENETRATION.get()) != null) {
                    double pen = norm(ModAttributes.ARMOR_PENETRATION.get(), attacker.getAttributeValue(ModAttributes.ARMOR_PENETRATION.get()));
                    int targetArmor = target.getArmorValue();
                    if (pen > 0 && targetArmor > 0 && RandomAttributeUtil.RANDOM.nextDouble() < pen) event.setAmount(event.getAmount() + (targetArmor * 0.5f));
                }
                if (attacker.getAttribute(ModAttributes.VENOMOUS_STRIKE.get()) != null) {
                    double venom = norm(ModAttributes.VENOMOUS_STRIKE.get(), attacker.getAttributeValue(ModAttributes.VENOMOUS_STRIKE.get()));
                    if (venom > 0 && RandomAttributeUtil.RANDOM.nextDouble() < venom) target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                }
                if (attacker.getAttribute(ModAttributes.LIFE_STEAL.get()) != null) {
                    double lifeSteal = norm(ModAttributes.LIFE_STEAL.get(), attacker.getAttributeValue(ModAttributes.LIFE_STEAL.get()));
                    if (lifeSteal > 0 && RandomAttributeUtil.RANDOM.nextDouble() < lifeSteal) {
                        attacker.heal(event.getAmount() * 0.5f);
                        if (target.level() instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(), 7, 0.3, 0.3, 0.3, 0.1);
                        }
                    } else if (lifeSteal < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(lifeSteal)) {
                        attacker.hurt(attacker.damageSources().magic(), event.getAmount() * 0.2f);
                    }
                }
                if (attacker.getAttribute(ModAttributes.FROST_STRIKE.get()) != null) {
                    double frost = norm(ModAttributes.FROST_STRIKE.get(), attacker.getAttributeValue(ModAttributes.FROST_STRIKE.get()));
                    if (frost > 0 && RandomAttributeUtil.RANDOM.nextDouble() < frost) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                }
                if (attacker.getAttribute(ModAttributes.CLEAVE.get()) != null && !isCleaving) {
                    double cleave = norm(ModAttributes.CLEAVE.get(), attacker.getAttributeValue(ModAttributes.CLEAVE.get()));
                    if (cleave > 0 && RandomAttributeUtil.RANDOM.nextDouble() < cleave) {
                        isCleaving = true;
                        List<LivingEntity> nearby = target.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.0));
                        for (LivingEntity e : nearby) {
                            if (e != target && e != attacker && !attacker.isAlliedTo(e)) e.hurt(attacker.damageSources().playerAttack(attacker), event.getAmount() * 0.5f);
                        }
                        isCleaving = false;
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onProjectileShoot(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow arrow) {
            if (arrow.getOwner() instanceof Player player) {
                if (player.getAttribute(ModAttributes.PROJECTILE_DAMAGE.get()) != null) {
                    double projDmg = norm(ModAttributes.PROJECTILE_DAMAGE.get(), player.getAttributeValue(ModAttributes.PROJECTILE_DAMAGE.get()));
                    if (projDmg > 0) arrow.setBaseDamage(arrow.getBaseDamage() * (1.0 + projDmg));
                    else if (projDmg < 0) arrow.setBaseDamage(arrow.getBaseDamage() * Math.max(0.1, 1.0 - Math.abs(projDmg)));
                }
                if (player.getAttribute(ModAttributes.PROJECTILE_SPEED.get()) != null && !arrow.getPersistentData().getBoolean("RandomAttributes_SpeedScaled")) {
                    double projSpeed = norm(ModAttributes.PROJECTILE_SPEED.get(), player.getAttributeValue(ModAttributes.PROJECTILE_SPEED.get()));
                    if (projSpeed != 0) {
                        // Ð¡Ð¼ÑÐ³Ñ‡Ð°ÐµÐ¼ ÑˆÑ‚Ñ€Ð°Ñ„ Ð·Ð° Ð¿Ñ€Ð¾ÐºÐ»ÑÑ‚Ð¸Ðµ: Ð¼Ð°ÐºÑÐ¸Ð¼Ð°Ð»ÑŒÐ½Ð¾Ðµ Ð·Ð°Ð¼ÐµÐ´Ð»ÐµÐ½Ð¸Ðµ -60% (Ð¼Ð½Ð¾Ð¶Ð¸Ñ‚ÐµÐ»ÑŒ 0.4), Ñ‡Ñ‚Ð¾Ð±Ñ‹ Ð»ÑƒÐº Ð¾ÑÑ‚Ð°Ð²Ð°Ð»ÑÑ Ð¸Ð³Ñ€Ð°Ð±ÐµÐ»ÑŒÐ½Ñ‹Ð¼
                        double multiplier = projSpeed > 0 ? (1.0 + projSpeed) : Math.max(0.4, 1.0 - (Math.abs(projSpeed) * 0.6));
                        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(multiplier));
                        arrow.hasImpulse = true; // Ð—Ð°ÑÑ‚Ð°Ð²Ð»ÑÐµÐ¼ ÑÐµÑ€Ð²ÐµÑ€ Ð¼Ð³Ð½Ð¾Ð²ÐµÐ½Ð½Ð¾ Ð¾Ð±Ð½Ð¾Ð²Ð¸Ñ‚ÑŒ ÑÐºÐ¾Ñ€Ð¾ÑÑ‚ÑŒ Ð½Ð° ÐºÐ»Ð¸ÐµÐ½Ñ‚Ðµ!
                        
                        // Ð‘Ð°Ð»Ð°Ð½ÑÐ¸Ñ€ÑƒÐµÐ¼ Ð±Ð°Ð·Ð¾Ð²Ñ‹Ð¹ ÑƒÑ€Ð¾Ð½, Ñ‡Ñ‚Ð¾Ð±Ñ‹ ÑÐºÐ¾Ñ€Ð¾ÑÑ‚ÑŒ Ð½Ðµ Ð´Ð°Ð²Ð°Ð»Ð° Ð±Ð¾Ð½ÑƒÑ Ðº ÑƒÑ€Ð¾Ð½Ñƒ
                        arrow.setBaseDamage(arrow.getBaseDamage() / multiplier);
                    }
                    arrow.getPersistentData().putBoolean("RandomAttributes_SpeedScaled", true);
                }
                if (player.getAttribute(ModAttributes.VENOMOUS_STRIKE.get()) != null) {
                    double venom = norm(ModAttributes.VENOMOUS_STRIKE.get(), player.getAttributeValue(ModAttributes.VENOMOUS_STRIKE.get()));
                    if (venom > 0) arrow.getPersistentData().putDouble("RandomAttributes_Venom", venom);
                }
                if (player.getAttribute(ModAttributes.FROST_STRIKE.get()) != null) {
                    double frost = norm(ModAttributes.FROST_STRIKE.get(), player.getAttributeValue(ModAttributes.FROST_STRIKE.get()));
                    if (frost > 0) arrow.getPersistentData().putDouble("RandomAttributes_Frost", frost);
                }
            }
        }
        if (event.getEntity() instanceof ExperienceOrb orb) {
            if (!ModConfig.REQUIRE_ATTRIBUTE_FOR_XP.get()) return;
            Player nearestPlayer = event.getLevel().getNearestPlayer(orb, 16.0);
            if (nearestPlayer != null) {
                var expBoostAttr = nearestPlayer.getAttribute(ModAttributes.EXPERIENCE_BOOST.get());
                if (expBoostAttr != null) {
                    boolean hasSkill = !expBoostAttr.getModifiers().isEmpty();
                    if (!hasSkill) event.setCanceled(true); 
                }
            } else event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.getAttribute(ModAttributes.HEALING_BONUS.get()) != null) {
                double healBonus = norm(ModAttributes.HEALING_BONUS.get(), player.getAttributeValue(ModAttributes.HEALING_BONUS.get()));
                if (healBonus > 0) event.setAmount((float) (event.getAmount() * (1.0 + healBonus)));
                else if (healBonus < 0) event.setAmount((float) (event.getAmount() * Math.max(0.1, 1.0 - Math.abs(healBonus))));
            }
        }
    }

    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.getAttribute(ModAttributes.STEALTH.get()) != null) {
                double stealth = norm(ModAttributes.STEALTH.get(), player.getAttributeValue(ModAttributes.STEALTH.get()));
                if (stealth > 0) event.modifyVisibility(Math.max(0.1, 1.0 - stealth));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (player.level().isClientSide() || event.phase != TickEvent.Phase.END) return;

        if (player.getAttribute(ModAttributes.COOLDOWN_REDUCTION.get()) != null) {
            double cdr = norm(ModAttributes.COOLDOWN_REDUCTION.get(), player.getAttributeValue(ModAttributes.COOLDOWN_REDUCTION.get()));
            if (cdr != 0) {
                double chance = Math.abs(cdr);
                if (RandomAttributeUtil.RANDOM.nextDouble() < chance) {
                    if (cdr > 0) player.getCooldowns().tick();
                    else if (tickCountField != null) {
                        try {
                            int currentTick = tickCountField.getInt(player.getCooldowns());
                            tickCountField.setInt(player.getCooldowns(), currentTick - 1);
                        } catch (Exception ignored) {}
                    }
                }
            }
        }

        if (player.tickCount % 20 == 0) {
            if (player.getAttribute(ModAttributes.ITEM_MAGNET.get()) != null) {
                double magnet = norm(ModAttributes.ITEM_MAGNET.get(), player.getAttributeValue(ModAttributes.ITEM_MAGNET.get()));
                if (magnet != 0) {
                    double chancePerTick = Math.pow(Math.abs(magnet), 3) * 0.1;
                    if (RandomAttributeUtil.RANDOM.nextDouble() < chancePerTick) {
                        double radius = 3.0 + (Math.abs(magnet) * 40.0);
                        List<ItemEntity> items = player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(radius));
                        boolean triggered = false;
                        for (ItemEntity item : items) {
                            double dX = player.getX() - item.getX();
                            double dY = player.getY() - item.getY();
                            double dZ = player.getZ() - item.getZ();
                            double distSqr = dX * dX + dY * dY + dZ * dZ;
                            if (distSqr > 0.25 && distSqr <= radius * radius) {
                                double dist = Math.sqrt(distSqr);
                                triggered = true;
                                if (magnet > 0) {
                                    item.setDeltaMovement(dX / dist * 1.5, 0.4, dZ / dist * 1.5);
                                    item.setPickUpDelay(0); 
                                } else {
                                    item.setDeltaMovement(-dX / dist * 1.5, 0.4, -dZ / dist * 1.5);
                                    item.setPickUpDelay(40); 
                                }
                            }
                        }
                        if (triggered) {
                            float pitch = magnet > 0 ? 1.5f : 0.5f;
                            player.level().playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.3f, pitch);
                        }
                    }
                }
            }
            if (player.getAttribute(ModAttributes.METABOLISM.get()) != null) {
                double metabolism = norm(ModAttributes.METABOLISM.get(), player.getAttributeValue(ModAttributes.METABOLISM.get()));
                if (metabolism != 0) {
                    double chancePerTick = Math.pow(Math.abs(metabolism), 3) * 0.1;
                    if (RandomAttributeUtil.RANDOM.nextDouble() < chancePerTick) {
                        if (metabolism > 0 && player.getFoodData().getFoodLevel() < 20) {
                            player.getFoodData().setFoodLevel(player.getFoodData().getFoodLevel() + 1);
                            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.5f, 1.0f);
                        } else if (metabolism < 0) player.causeFoodExhaustion(2.0f);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget() instanceof net.minecraft.world.entity.npc.Villager) {
            Player player = event.getEntity();
            if (player.getAttribute(ModAttributes.TRADE_DISCOUNT.get()) != null) {
                double discount = norm(ModAttributes.TRADE_DISCOUNT.get(), player.getAttributeValue(ModAttributes.TRADE_DISCOUNT.get()));
                if (discount != 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(discount)) {
                    if (discount > 0) player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 1200, 0, false, false));
                    else player.removeEffect(MobEffects.HERO_OF_THE_VILLAGE);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        if (event.getEntity() instanceof Player player) {
            ItemStack stack = event.getItem();
            boolean isRangedWeapon = stack.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem
                                  || stack.is(RandomAttributeUtil.Tags.Items.C_BOWS) || stack.is(RandomAttributeUtil.Tags.Items.C_BOW) 
                                  || stack.is(RandomAttributeUtil.Tags.Items.C_CROSSBOWS) || stack.is(RandomAttributeUtil.Tags.Items.C_CROSSBOW) 
                                  || stack.is(RandomAttributeUtil.Tags.Items.FORGE_BOWS) || stack.is(RandomAttributeUtil.Tags.Items.FORGE_CROSSBOWS)
                                  || stack.is(RandomAttributeUtil.Tags.Items.C_RANGED_WEAPONS) || stack.is(RandomAttributeUtil.Tags.Items.C_TOOLS_BOW) || stack.is(RandomAttributeUtil.Tags.Items.C_TOOLS_CROSSBOW);

            if (isRangedWeapon) {
                if (player.getAttribute(ModAttributes.DRAW_SPEED.get()) != null) {
                    double drawSpeed = norm(ModAttributes.DRAW_SPEED.get(), player.getAttributeValue(ModAttributes.DRAW_SPEED.get()));
                    if (drawSpeed > 0 && RandomAttributeUtil.RANDOM.nextDouble() < drawSpeed) event.setDuration(event.getDuration() - 1);
                    else if (drawSpeed < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(drawSpeed)) event.setDuration(event.getDuration() + 1);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingXpDrop(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player != null) {
            var expBoostAttr = player.getAttribute(ModAttributes.EXPERIENCE_BOOST.get());
            if (expBoostAttr != null) {
                boolean hasSkill = !expBoostAttr.getModifiers().isEmpty();
                if (ModConfig.REQUIRE_ATTRIBUTE_FOR_XP.get() && !hasSkill) { event.setCanceled(true); return; }
                if (hasSkill) {
                    double boost = norm(ModAttributes.EXPERIENCE_BOOST.get(), expBoostAttr.getValue());
                    if (boost != 0) {
                        int modifiedXp = (int) Math.round(event.getDroppedExperience() * (1.0 + Math.max(-0.9, boost)));
                        event.setDroppedExperience(Math.max(0, modifiedXp));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onXpGain(PlayerXpEvent.XpChange event) {
        if (!ModConfig.REQUIRE_ATTRIBUTE_FOR_XP.get() || event.getAmount() <= 0) return;
        Player player = event.getEntity();
        var expBoostAttr = player.getAttribute(ModAttributes.EXPERIENCE_BOOST.get());
        if (expBoostAttr != null) {
            boolean hasSkill = !expBoostAttr.getModifiers().isEmpty();
            if (!hasSkill) event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityAttack(AttackEntityEvent event) {
        applyDurabilityRetention(event.getEntity());
    }

    private static void breakBlockCleanly(ServerLevel level, BlockPos pos, BlockState state, Player player) {
        level.removeBlock(pos, false);
        level.levelEvent(player, 2001, pos, Block.getId(state));
    }

    private static int boostedXp(int base, double expBoost, boolean isOre) {
        if (expBoost <= 0 || base <= 0) return base;
        int xp = (int) Math.round(base * (1.0 + expBoost));
        if (isOre) {
            int min = ModConfig.ORE_BONUS_XP_MIN.get();
            int max = ModConfig.ORE_BONUS_XP_MAX.get();
            xp += min + (max > min ? RandomAttributeUtil.RANDOM.nextInt(max - min + 1) : 0);
        }
        return xp;
    }

    private static void damageMiningTool(Player player, ItemStack tool) {
        if (player.getAbilities().instabuild) return;
        if (tool.isEmpty() || !tool.isDamageableItem()) return;
        tool.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
    }

    private static void applyDurabilityRetention(Player player) {
        if (player.getAttribute(ModAttributes.DURABILITY_RETENTION.get()) != null) {
            double value = norm(ModAttributes.DURABILITY_RETENTION.get(), player.getAttributeValue(ModAttributes.DURABILITY_RETENTION.get()));
            ItemStack handItem = player.getMainHandItem();
            
            if (!handItem.isDamageableItem()) return;

            if (value > 0 && RandomAttributeUtil.RANDOM.nextDouble() < value) {
                if (handItem.getDamageValue() > 0) {
                    handItem.setDamageValue(handItem.getDamageValue() - 1);
                }
            } else if (value < 0 && RandomAttributeUtil.RANDOM.nextDouble() < Math.abs(value)) {
                if (player.level() instanceof ServerLevel serverLevel) {
                    ServerPlayer serverPlayer = player instanceof ServerPlayer ? (ServerPlayer) player : null;
                    handItem.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                }
            }
        }
    }
}
