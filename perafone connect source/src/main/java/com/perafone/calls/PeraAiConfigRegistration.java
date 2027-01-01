package com.perafone.calls;
import net.minecraft.client.gui.screens.Screen;
import java.lang.reflect.*;
import java.util.Optional;
import java.util.function.Supplier;

/** Client-side NeoForge 21.1 IConfigScreenFactory extension registration.
 * Reflection avoids a build-time dependency on the separate FML loader jar. */
final class PeraAiConfigRegistration {
    static void register(){
        try{
            Class<?> listType=Class.forName("net.neoforged.fml.ModList");
            Object list=listType.getMethod("get").invoke(null);
            Optional<?> container=(Optional<?>)listType.getMethod("getModContainerById",String.class).invoke(list,PerafoneCalls.MOD_ID);
            if(container.isEmpty())throw new IllegalStateException("Missing mod container");
            Class<?> factoryType=Class.forName("net.neoforged.neoforge.client.gui.IConfigScreenFactory");
            Object factory=Proxy.newProxyInstance(factoryType.getClassLoader(),new Class<?>[]{factoryType},(proxy,m,args)->switch(m.getName()){
                case "createScreen"->new PeraAiConfigScreen((Screen)args[1]);
                case "toString"->"Perafone AI configuration";
                case "hashCode"->System.identityHashCode(proxy);
                case "equals"->proxy==args[0];
                default->throw new UnsupportedOperationException(m.getName());
            });
            Class<?> containerType=Class.forName("net.neoforged.fml.ModContainer");
            containerType.getMethod("registerExtensionPoint",Class.class,Supplier.class).invoke(container.get(),factoryType,(Supplier<Object>)()->factory);
        }catch(ReflectiveOperationException|RuntimeException ex){System.getLogger("Perafone").log(System.Logger.Level.WARNING,"Could not register NeoForge AI configuration screen (use the Update Laptop AI settings button).");}
    }
}
