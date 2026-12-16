
package dev.mgt.mixin;

import dev.mgt.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class GlowMixin {

    @Inject(
            method = "shouldEntityAppearGlowing",
            at = @At("HEAD"),
            cancellable = true
    )
    private void mgt$glow(
            Entity e,
            CallbackInfoReturnable<Boolean> cir
    ) {

        Minecraft mc = (Minecraft) (Object) this;

        if (mc.player == null || e == mc.player) {
            return;
        }

        if ((Module.PLAYER_ESP.enabled && e instanceof Player)
                || (Module.MOB_ESP.enabled && e instanceof Mob)
                || (Module.ITEM_ESP.enabled && e instanceof ItemEntity)) {

            cir.setReturnValue(true);
        }
    }
}
