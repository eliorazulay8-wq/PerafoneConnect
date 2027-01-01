/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraftforge.common.util.ForgeSoundType
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package dev.cinebloco;

import dev.cinebloco.CineBloco;
import dev.cinebloco.screen.ScreenType;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class CBSons {
    public static final DeferredRegister<SoundEvent> SONS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"cinebloco");
    public static final RegistryObject<SoundEvent> VHS_ENTRA = CBSons.som("fita.vhs_entra");
    public static final RegistryObject<SoundEvent> VHS_SAI = CBSons.som("fita.vhs_sai");
    public static final RegistryObject<SoundEvent> K7_ENTRA = CBSons.som("fita.k7_entra");
    public static final RegistryObject<SoundEvent> K7_SAI = CBSons.som("fita.k7_sai");
    public static final RegistryObject<SoundEvent> RADIO_TOCAR = CBSons.som("aparelho.radio_tocar");
    public static final RegistryObject<SoundEvent> RADIO_PARAR = CBSons.som("aparelho.radio_parar");
    public static final RegistryObject<SoundEvent> RADIO_VOLTAR = CBSons.som("aparelho.radio_voltar");
    public static final RegistryObject<SoundEvent> RADIO_AVANCAR = CBSons.som("aparelho.radio_avancar");
    public static final RegistryObject<SoundEvent> RADIO_EJETAR = CBSons.som("aparelho.radio_ejetar");
    public static final RegistryObject<SoundEvent> RADIO_VOLUME = CBSons.som("aparelho.radio_volume");
    public static final RegistryObject<SoundEvent> RADIO_SINTONIA = CBSons.som("aparelho.radio_sintonia");
    public static final RegistryObject<SoundEvent> TV_DIAL = CBSons.som("aparelho.tv_dial");
    public static final RegistryObject<SoundEvent> TV_VOLUME = CBSons.som("aparelho.tv_volume");
    public static final RegistryObject<SoundEvent> VCR_TECLA = CBSons.som("aparelho.vcr_tecla");
    public static final RegistryObject<SoundEvent> TELA_QUEBRA = CBSons.som("bloco.tela_quebra");
    public static final RegistryObject<SoundEvent> TELA_BATE = CBSons.som("bloco.tela_bate");
    public static final RegistryObject<SoundEvent> TELA_POE = CBSons.som("bloco.tela_poe");
    public static final RegistryObject<SoundEvent> TUBO_QUEBRA = CBSons.som("bloco.tubo_quebra");
    public static final RegistryObject<SoundEvent> TUBO_BATE = CBSons.som("bloco.tubo_bate");
    public static final RegistryObject<SoundEvent> TUBO_POE = CBSons.som("bloco.tubo_poe");
    public static final RegistryObject<SoundEvent> RADIO_QUEBRA = CBSons.som("bloco.radio_quebra");
    public static final RegistryObject<SoundEvent> RADIO_BATE = CBSons.som("bloco.radio_bate");
    public static final RegistryObject<SoundEvent> RADIO_POE = CBSons.som("bloco.radio_poe");
    public static final RegistryObject<SoundEvent> CAIXA_QUEBRA = CBSons.som("bloco.caixa_quebra");
    public static final RegistryObject<SoundEvent> CAIXA_BATE = CBSons.som("bloco.caixa_bate");
    public static final RegistryObject<SoundEvent> CAIXA_POE = CBSons.som("bloco.caixa_poe");
    public static final RegistryObject<SoundEvent> PROJETOR_QUEBRA = CBSons.som("bloco.projetor_quebra");
    public static final RegistryObject<SoundEvent> PROJETOR_BATE = CBSons.som("bloco.projetor_bate");
    public static final RegistryObject<SoundEvent> PROJETOR_POE = CBSons.som("bloco.projetor_poe");
    public static final RegistryObject<SoundEvent> SUPORTE_QUEBRA = CBSons.som("bloco.suporte_quebra");
    public static final RegistryObject<SoundEvent> SUPORTE_BATE = CBSons.som("bloco.suporte_bate");
    public static final RegistryObject<SoundEvent> SUPORTE_POE = CBSons.som("bloco.suporte_poe");
    public static final RegistryObject<SoundEvent> PLASTICO_PASSO = CBSons.som("bloco.plastico_passo");
    public static final RegistryObject<SoundEvent> MADEIRA_PASSO = CBSons.som("bloco.madeira_passo");
    public static final RegistryObject<SoundEvent> METAL_PASSO = CBSons.som("bloco.metal_passo");
    public static final SoundType BLOCO_TELA = CBSons.bloco(TELA_QUEBRA, PLASTICO_PASSO, TELA_POE, TELA_BATE);
    public static final SoundType BLOCO_TUBO = CBSons.bloco(TUBO_QUEBRA, MADEIRA_PASSO, TUBO_POE, TUBO_BATE);
    public static final SoundType BLOCO_RADIO = CBSons.bloco(RADIO_QUEBRA, MADEIRA_PASSO, RADIO_POE, RADIO_BATE);
    public static final SoundType BLOCO_CAIXA = CBSons.bloco(CAIXA_QUEBRA, MADEIRA_PASSO, CAIXA_POE, CAIXA_BATE);
    public static final SoundType BLOCO_PROJETOR = CBSons.bloco(PROJETOR_QUEBRA, PLASTICO_PASSO, PROJETOR_POE, PROJETOR_BATE);
    public static final SoundType BLOCO_SUPORTE = CBSons.bloco(SUPORTE_QUEBRA, METAL_PASSO, SUPORTE_POE, SUPORTE_BATE);
    public static final SoundType BLOCO_PEDACO = new ForgeSoundType(1.0f, 1.0f, () -> SoundEvents.f_271165_, PLASTICO_PASSO, TELA_POE, TELA_BATE, PLASTICO_PASSO);

    private CBSons() {
    }

    private static SoundType bloco(Supplier<SoundEvent> quebra, Supplier<SoundEvent> passo, Supplier<SoundEvent> poe, Supplier<SoundEvent> bate) {
        return new ForgeSoundType(1.0f, 1.0f, quebra, passo, poe, bate, passo);
    }

    public static SoundType doAparelho(ScreenType t) {
        return switch (t) {
            case ScreenType.TV_CRT -> BLOCO_TUBO;
            case ScreenType.RADIO -> BLOCO_RADIO;
            case ScreenType.CAIXA_SOM -> BLOCO_CAIXA;
            case ScreenType.PROJETOR -> BLOCO_PROJETOR;
            case ScreenType.SUPORTE -> BLOCO_SUPORTE;
            default -> BLOCO_TELA;
        };
    }

    private static RegistryObject<SoundEvent> som(String nome) {
        return SONS.register(nome, () -> SoundEvent.m_262824_((ResourceLocation)CineBloco.id(nome)));
    }

    @Nullable
    public static SoundEvent porNome(String nome) {
        ResourceLocation id = ResourceLocation.m_135820_((String)(nome.contains(":") ? nome : "cinebloco:" + nome));
        return id == null || !ForgeRegistries.SOUND_EVENTS.containsKey(id) ? null : (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(id);
    }
}

