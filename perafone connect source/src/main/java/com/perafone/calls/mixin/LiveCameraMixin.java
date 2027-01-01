package com.perafone.calls.mixin;

import com.perafone.calls.LiveVideoClient;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Override only the render camera, never teleport the player or change their hit position. */
@Mixin(Camera.class)
abstract class LiveCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Inject(method="setup",at=@At("TAIL"))
    private void perafone$liveLens(BlockGetter level,Entity entity,boolean thirdPerson,boolean inverse,float partial,CallbackInfo ci){
        var lens=LiveVideoClient.lens();if(lens==null)return;
        detached=true;
        setPosition(lens.x(),lens.y(),lens.z());setRotation(lens.yaw(),lens.pitch());
    }
}
