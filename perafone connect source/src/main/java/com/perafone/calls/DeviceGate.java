package com.perafone.calls;
import java.util.UUID;
import dev.cinebloco.client.peraos.PeraScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.fml.common.EventBusSubscriber;
@EventBusSubscriber(modid=PerafoneCalls.MOD_ID,value=Dist.CLIENT)
public final class DeviceGate {
    private static boolean bypass,authorized;
    static String settingsStatus="";
    private static UUID authorizedId;
    @SubscribeEvent public static void opening(ScreenEvent.Opening e){
        if(!(e.getNewScreen() instanceof PeraScreen screen))return;
        var p=Minecraft.getInstance().player;if(p==null||!PhoneHardware.isPhone(PhoneHardware.held(p)))return;
        if(bypass){bypass=false;return;}
        authorized=false;authorizedId=null;e.setNewScreen(new PhoneLockScreen(screen));
    }
    static void ready(net.minecraft.client.gui.screens.Screen screen,UUID id){if(screen==null){var p=Minecraft.getInstance().player;if(p==null)return;screen=new PeraScreen(PhoneHardware.isPhone(p.getMainHandItem())?net.minecraft.world.InteractionHand.MAIN_HAND:net.minecraft.world.InteractionHand.OFF_HAND);}authorized=true;authorizedId=id;bypass=true;try{Minecraft.getInstance().setScreen(screen);}finally{bypass=false;}}
    public static boolean locked(){
        var p=Minecraft.getInstance().player;if(p==null)return false;var s=PhoneHardware.held(p);
        return PhoneHardware.isPhone(s)&&(!PhoneHardware.setupComplete(s)||PhoneHardware.pinProtected(s))&&(!authorized||authorizedId==null||!PhoneHardware.hasId(s,authorizedId));
    }
    public static void removed(){if(authorized){authorized=false;authorizedId=null;if(Minecraft.getInstance().getConnection()!=null)PerafoneCalls.sendAction(16,null,"lock");}}
    public static void powerOff(){var p=Minecraft.getInstance().player;if(p!=null&&PhoneHardware.pinProtected(PhoneHardware.held(p)))removed();}
    public static boolean reopen(){var m=Minecraft.getInstance();if(locked()&&m.screen instanceof PeraScreen screen){m.setScreen(new PhoneLockScreen(null));return true;}return false;}
    static void receive(UUID id,String text){
        String[] f=text.split(";",2);if(f.length!=2)return;
        if(Minecraft.getInstance().screen instanceof PhoneLockScreen s)s.receive(id,f[0],f[1]);
        else if(f[0].equals("settings")||f[0].equals("error"))settingsStatus=f[1];
    }
}
