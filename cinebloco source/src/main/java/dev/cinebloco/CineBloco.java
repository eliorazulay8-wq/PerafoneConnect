/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  dev.cinebloco.dev.DevAutotest
 *  dev.cinebloco.dev.DevMigrationTest
 *  dev.cinebloco.dev.DevMpTest
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  org.slf4j.Logger
 */
package dev.cinebloco;

import com.mojang.logging.LogUtils;
import dev.cinebloco.CBRegistry;
import dev.cinebloco.compat.WaterFramesImport;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.dev.DevAutotest;
import dev.cinebloco.dev.DevMigrationTest;
import dev.cinebloco.dev.DevMpTest;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.server.ServerEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(value="cinebloco")
public final class CineBloco {
    public static final String MOD_ID = "cinebloco";
    public static final Logger LOG = LogUtils.getLogger();

    public CineBloco() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        CBRegistry.register(modBus);
        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, (IConfigSpec)CBConfig.SERVER_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, (IConfigSpec)CBConfig.CLIENT_SPEC);
        MinecraftForge.EVENT_BUS.register(ServerEvents.class);
        MinecraftForge.EVENT_BUS.register(WaterFramesImport.class);
        if (CineBloco.temPacoteDev()) {
            if (DevAutotest.ENABLED) {
                MinecraftForge.EVENT_BUS.register(DevAutotest.class);
            }
            if (!DevMigrationTest.PHASE.isEmpty()) {
                MinecraftForge.EVENT_BUS.register(DevMigrationTest.class);
            }
            if (DevMpTest.server()) {
                MinecraftForge.EVENT_BUS.register(DevMpTest.class);
            }
        }
    }

    private static boolean temPacoteDev() {
        try {
            Class.forName("dev.cinebloco.dev.DevAutotest", false, CineBloco.class.getClassLoader());
            return true;
        }
        catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(CBNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}

