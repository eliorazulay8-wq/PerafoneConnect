package com.perafone.calls.mixin;

import com.perafone.calls.PhoneClientState;
import com.perafone.calls.PhoneHardware;
import com.perafone.calls.DeviceGate;
import com.perafone.calls.CameraControls;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.PeraScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tap a sleeping phone display to wake it without a keyboard. Native hold/open wake is retained. */
@Mixin(value=PeraScreen.class,remap=false)
public abstract class PeraScreenTouchMixin implements CameraControls.ScreenAccess {
    @Shadow @Final private InteractionHand hand;
    @Shadow @Final private PeraOS os;
    @Shadow @Final private boolean tablet;
    @Shadow private boolean mirando;
    @Shadow private boolean puxandoBarrinha;
    @Shadow private long abaixarEm;
    @Shadow private float[] paraTela(double x,double y){throw new AssertionError();}
    @Shadow private boolean naTela(float[] uv){throw new AssertionError();}
    @Unique private boolean perafone$cameraClick;
    @Override public PeraOS perafoneCameraOS(){return os;}

    @Inject(method="mouseClicked(DDI)Z",at=@At("HEAD"),cancellable=true,remap=false,require=1)
    private void perafone$tapToWake(double x,double y,int button,CallbackInfoReturnable<Boolean> cir){
        if(button==0&&!tablet&&DeviceGate.reopen()){cir.setReturnValue(true);return;}
        if(button==0&&!mirando&&!puxandoBarrinha&&abaixarEm<=0L&&CameraControls.active(os)&&CameraControls.click(os,x,y,CameraControls.usesOverlay()?null:paraTela(x,y),false)){perafone$cameraClick=true;cir.setReturnValue(true);return;}
        if(button!=0||tablet||mirando||puxandoBarrinha||abaixarEm>0L||os.acesa()||PhoneClientState.batteryPercent<=0)return;
        var player=Minecraft.getInstance().player;
        if(player==null)return;
        var phone=player.getItemInHand(hand);
        if(!PhoneHardware.isPhone(phone)||!PhoneHardware.canOperate(phone))return;
        if(!naTela(paraTela(x,y)))return;
        os.acender();
        cir.setReturnValue(true);
    }
    @Inject(method="mouseReleased(DDI)Z",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void perafone$releaseCameraClick(double x,double y,int button,CallbackInfoReturnable<Boolean> cir){if(button==0&&perafone$cameraClick){perafone$cameraClick=false;cir.setReturnValue(true);}}
    @Inject(method="keyPressed(III)Z",at=@At("HEAD"),cancellable=true,remap=false,require=0)
    private void perafone$cameraKey(int key,int scan,int mods,CallbackInfoReturnable<Boolean> cir){if(CameraControls.key(os,key))cir.setReturnValue(true);}
    @Inject(method="removed()V",at=@At("TAIL"),remap=false) private void perafone$lockWhenClosed(CallbackInfo ci){CameraControls.close();if(!tablet)DeviceGate.removed();}
}
