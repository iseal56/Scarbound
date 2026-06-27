package dev.iseal.scarbound.mixin;

import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.List;

@Mixin(ServerWorld.class)
public class ServerWorldMixin {

    @Shadow
    @Final
    List<ServerPlayerEntity> players;

    @Unique
    private long lastDay = 0;

    @Inject(method = "setTimeOfDay", at = @At("TAIL"))
    public void setTimeOfDay(long timeOfDay, CallbackInfo ci) {
        long day = (long) (timeOfDay / 24000f); // cast to truncate
        if (day == 0) return;
        if (day == lastDay) return; // already ran today
        lastDay = day;
        if (day % 100 == 0) {
            players.forEach(player -> {
                player.getAttributes().getCustomInstance(EntityAttributes.MAX_HEALTH).setBaseValue(20);
                player.sendMessage(Text.literal("Your scars have faded. Your health has been restored.").withColor(Color.GREEN.getRGB()), true);
            });
        }
    }

}
