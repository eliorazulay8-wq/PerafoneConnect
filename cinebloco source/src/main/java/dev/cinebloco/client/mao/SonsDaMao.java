/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.Util
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 */
package dev.cinebloco.client.mao;

import dev.cinebloco.CBSons;
import dev.cinebloco.client.mao.AnimacaoMao;
import dev.cinebloco.client.mao.MaoEstado;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SonsDaMao {
    private static final Map<Integer, Tocando> TOCANDO = new HashMap<Integer, Tocando>();
    private static final Map<ResourceLocation, SoundEvent> EVENTOS = new HashMap<ResourceLocation, SoundEvent>();

    private SonsDaMao() {
    }

    public static void quadro(Minecraft mc) {
        if (mc.f_91073_ == null) {
            for (Tocando tc : TOCANDO.values()) {
                tc.soltar();
            }
            TOCANDO.clear();
            return;
        }
        Map<Integer, MaoEstado.Inspecao> insp = MaoEstado.inspecoes();
        long agora = Util.m_137550_();
        Iterator<Map.Entry<Integer, Tocando>> it = TOCANDO.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Tocando> entry = it.next();
            Tocando tc = entry.getValue();
            Entity ent = mc.f_91073_.m_6815_(entry.getKey().intValue());
            if (insp.get(entry.getKey()) == tc.inspecao && ent instanceof LivingEntity) {
                LivingEntity le = (LivingEntity)ent;
                if (!le.f_20911_ && SonsDaMao.segura(le, tc)) continue;
            }
            tc.soltar();
            it.remove();
        }
        for (Map.Entry<Integer, MaoEstado.Inspecao> entry : insp.entrySet()) {
            List<AnimacaoMao.Som> sons;
            AnimacaoMao.Conjunto c;
            MaoEstado.Inspecao in;
            ItemStack s;
            Entity ent = mc.f_91073_.m_6815_(entry.getKey().intValue());
            if (!(ent instanceof LivingEntity)) continue;
            LivingEntity le = (LivingEntity)ent;
            if (le.f_20911_ || (s = (in = entry.getValue()).principal() ? le.m_21205_() : le.m_21206_()).m_41619_() || in.item() != null && s.m_41720_() != in.item() || (c = AnimacaoMao.de(s.m_41720_())) == null || (sons = c.sons(MaoEstado.clipeInspecao(in.variacao()))).isEmpty()) continue;
            float t = (float)(agora - in.inicio()) / 1000.0f;
            Tocando tc = TOCANDO.get(entry.getKey());
            if (tc == null) {
                tc = new Tocando(in, s.m_41720_(), Math.max(-1.0f, t - 0.15f));
                TOCANDO.put(entry.getKey(), tc);
            }
            for (AnimacaoMao.Som som : sons) {
                if (!(som.t() > tc.ate) || !(som.t() <= t)) continue;
                tc.tocar(mc, le, som);
            }
            tc.ate = Math.max(tc.ate, t);
        }
    }

    private static boolean segura(LivingEntity le, Tocando tc) {
        ItemStack s = tc.inspecao.principal() ? le.m_21205_() : le.m_21206_();
        return !s.m_41619_() && s.m_41720_() == tc.item;
    }

    private static SoundEvent evento(ResourceLocation id) {
        SoundEvent registrado = CBSons.porNome(id.toString());
        return registrado != null ? registrado : EVENTOS.computeIfAbsent(id, SoundEvent::m_262824_);
    }

    private static final class Tocando {
        final MaoEstado.Inspecao inspecao;
        final Item item;
        final List<Som> sons = new ArrayList<Som>();
        float ate;

        Tocando(MaoEstado.Inspecao inspecao, Item item, float ate) {
            this.inspecao = inspecao;
            this.item = item;
            this.ate = ate;
        }

        void tocar(Minecraft mc, LivingEntity dono, AnimacaoMao.Som s) {
            Som som = new Som(SonsDaMao.evento(s.som()), dono, s.vol(), s.tom(), dono == mc.f_91074_);
            this.sons.add(som);
            mc.m_91106_().m_120367_((SoundInstance)som);
        }

        void soltar() {
            for (Som s : this.sons) {
                s.soltar();
            }
        }
    }

    private static final class Som
    extends AbstractTickableSoundInstance {
        private static final int SOLTA = 3;
        private final LivingEntity dono;
        private final boolean proprio;
        private final float cheio;
        private int soltando = -1;

        Som(SoundEvent ev, LivingEntity dono, float vol, float tom, boolean proprio) {
            super(ev, SoundSource.PLAYERS, SoundInstance.m_235150_());
            this.dono = dono;
            this.proprio = proprio;
            this.f_119573_ = this.cheio = vol;
            this.f_119574_ = tom;
            this.f_119578_ = false;
            this.f_119579_ = 0;
            this.f_119582_ = proprio;
            this.f_119580_ = proprio ? SoundInstance.Attenuation.NONE : SoundInstance.Attenuation.LINEAR;
            this.seguir();
        }

        private void seguir() {
            if (this.proprio) {
                this.f_119575_ = 0.0;
                this.f_119576_ = 0.0;
                this.f_119577_ = 0.0;
            } else {
                this.f_119575_ = this.dono.m_20185_();
                this.f_119576_ = this.dono.m_20188_() - 0.35;
                this.f_119577_ = this.dono.m_20189_();
            }
        }

        public void m_7788_() {
            if (this.dono.m_213877_()) {
                this.m_119609_();
                return;
            }
            this.seguir();
            if (this.soltando >= 0) {
                ++this.soltando;
                this.f_119573_ = this.cheio * Math.max(0.0f, 1.0f - (float)this.soltando / 3.0f);
                if (this.soltando >= 3) {
                    this.m_119609_();
                }
            }
        }

        void soltar() {
            if (this.soltando < 0) {
                this.soltando = 0;
            }
        }

        public boolean m_7784_() {
            return true;
        }
    }
}

