package dev.iseal.scarbound.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "heal", at = @At("RETURN"))
    private void onHeal(float amount, CallbackInfo ci) {

    }

    @Inject(method = "damage", at = @At("RETURN"))
    private void onDamageReturn(ServerWorld world, DamageSource source, float amount,
                                CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return; // damage call returned false, nothing landed
        if (!((LivingEntity) (Object) this instanceof ServerPlayerEntity player)) return; // not a player
        if (player.getHealth() == 0 || player.isDead()) {
            // ban them
            player.getAttributes().getCustomInstance(EntityAttributes.MAX_HEALTH).setBaseValue(20);
            return;
        }
        player.getAttributes().getCustomInstance(EntityAttributes.MAX_HEALTH).setBaseValue((int) player.getHealth());
        System.out.println("[DamageMixin] " + player.getName().getString()
                + " took final damage: " + amount + " and now has " + player.getHealth());
    }
}
