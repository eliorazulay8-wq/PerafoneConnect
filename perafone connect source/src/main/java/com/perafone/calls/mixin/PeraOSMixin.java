package com.perafone.calls.mixin;

import com.perafone.calls.PerafoneNativeApps;
import com.perafone.calls.PhoneClientState;
import com.perafone.calls.DeviceGate;
import dev.cinebloco.client.peraos.App;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = PeraOS.class, remap = false)
public abstract class PeraOSMixin {
    @Shadow @Final @Mutable private List<String> grade;
    @Shadow public int w;
    @Shadow @Final public int h;
    @Shadow public boolean tablet;

    @Inject(method = "registrar", at = @At("TAIL"), remap = false)
    private void perafoneCalls$addToHomeGrid(App app, CallbackInfo ci) {
        String id = app.id();
        if (PerafoneNativeApps.extraIconIndex(id) < 0 || grade.contains(id)) return;
        List<String> expanded = new ArrayList<>(grade);
        expanded.add(id);
        grade = expanded;
    }

    @Inject(method = "icone(Ljava/lang/String;)[I", at = @At("HEAD"), cancellable = true, remap = false)
    private void perafoneCalls$positionHomeGridIcon(String id, CallbackInfoReturnable<int[]> cir) {
        int index = PerafoneNativeApps.extraIconIndex(id);
        if (index < 0) return;

        int columns=tablet?4:5, icon=tablet?24:22;
        float step = tablet ? (w - 174) / 4.0F : w / (float)columns;
        int column = index % columns;
        int row = index / columns;
        int x = tablet
                ? Math.round(166 + step * column + (step - icon) / 2.0F)
                : Math.round(step * column + (step - icon) / 2.0F);
        int base = tablet ? 62 : 132;
        int rowStep = Math.max(26,Math.min(36,(h-base-48)/4));
        int y = base + row * rowStep;
        cir.setReturnValue(new int[]{x, y, icon, icon});
    }

    @Inject(method = "desenhar(Ldev/cinebloco/client/peraos/Tela;IIF)V", at = @At("TAIL"), remap = false)
    private void perafoneCalls$blackoutWhenEmpty(Tela tela, int x, int y, float partialTick, CallbackInfo ci) {
        com.perafone.calls.CameraControls.draw((PeraOS)(Object)this,tela);
        if (PhoneClientState.batteryPercent <= 0) tela.ret(0, 0, tela.w, tela.h, 0xFF000000);
        if(!tablet){if(DeviceGate.locked()&&PhoneClientState.batteryPercent>0){tela.ret(0,0,tela.w,tela.h,0xff14283a);tela.meio("Perafone locked",tela.h/2,0xffeaf5ff,1.0f,false);}com.perafone.calls.HardwareOverlay.draw(tela);}
    }

    @Inject(method = "desenharNaMao(Ldev/cinebloco/client/peraos/Tela;F)V", at = @At("TAIL"), remap = false)
    private void perafoneCalls$blackoutInHandWhenEmpty(Tela tela, float partialTick, CallbackInfo ci) {
        if (PhoneClientState.batteryPercent <= 0) tela.ret(0, 0, tela.w, tela.h, 0xFF000000);
        if(!tablet){if(DeviceGate.locked()&&PhoneClientState.batteryPercent>0){tela.ret(0,0,tela.w,tela.h,0xff14283a);tela.meio("Perafone locked",tela.h/2,0xffeaf5ff,1.0f,false);}com.perafone.calls.HardwareOverlay.draw(tela);}
    }
    @Inject(method="fecharApp()V",at=@At("HEAD"),remap=false,require=0) private void perafone$cameraClosed(CallbackInfo ci){com.perafone.calls.CameraControls.closed((PeraOS)(Object)this);}
    @Inject(method="apagar()V",at=@At("HEAD"),remap=false) private void perafone$lockOnPowerOff(CallbackInfo ci){com.perafone.calls.CameraControls.closed((PeraOS)(Object)this);if(!tablet)DeviceGate.powerOff();}
}
