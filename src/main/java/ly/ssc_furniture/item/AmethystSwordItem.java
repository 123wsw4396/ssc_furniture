package ly.ssc_furniture.item;

import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class AmethystSwordItem extends SwordItem {

    public AmethystSwordItem(ToolMaterial tier, int attackDamageModifier, float attackSpeedModifier, Settings properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0));
        target.getWorld().playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.BLOCK_AMETHYST_BLOCK_BREAK, SoundCategory.PLAYERS, 1.0F, 1.0F);

        if (!target.getWorld().isClient()) {
            ServerWorld serverLevel = (ServerWorld) target.getWorld();
            BlockStateParticleEffect particle = new BlockStateParticleEffect(
                    ParticleTypes.BLOCK, Blocks.AMETHYST_BLOCK.getDefaultState());
            serverLevel.spawnParticles(particle,
                    target.getX(), target.getY() + target.getHeight() / 2, target.getZ(),
                    15, 0.3, 0.5, 0.3, 0.0);
        }

        return super.postHit(stack, target, attacker);
    }
}
