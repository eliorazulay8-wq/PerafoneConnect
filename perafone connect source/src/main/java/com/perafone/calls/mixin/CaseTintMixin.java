package com.perafone.calls.mixin;
import com.perafone.calls.PhoneCases;
import com.perafone.calls.PhoneHardware;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reuses the base phone model's existing tint channel without replacing its assets. */
@Mixin(ItemColors.class)
public abstract class CaseTintMixin {
    @Inject(method="getColor(Lnet/minecraft/world/item/ItemStack;I)I",at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void perafoneCase$tint(ItemStack stack,int index,CallbackInfoReturnable<Integer> cir){
        if(index!=0||(!PhoneHardware.isPhone(stack)&&!PhoneCases.isCase(stack)))return;
        int color=PhoneCases.color(stack);
        if(color<0&&PhoneHardware.isPhone(stack))color=PhoneHardware.bodyColor(stack);
        if(color>=0)cir.setReturnValue(0xff000000|color);
    }
}
