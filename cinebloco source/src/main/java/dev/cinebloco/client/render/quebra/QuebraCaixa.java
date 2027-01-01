/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Modelo;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

final class QuebraCaixa
implements Roteiros.Roteiro {
    private static final float CX = 8.0f;
    private static final float CY = 4.9f;
    private static final float RAIO = 3.13f;
    private static final float Z = 10.44f;

    QuebraCaixa() {
    }

    private static Solido cone(Cena c) {
        float x = 8.0f;
        float y = 4.9f;
        if (c.state.m_61138_((Property)ScreenBlock.Caixa.DEITADA) && ((Boolean)c.state.m_61143_((Property)ScreenBlock.Caixa.DEITADA)).booleanValue()) {
            x = 10.1f;
            y = 4.5f;
        }
        return Solido.caixa("cone", x - 3.13f, y - 3.13f, 10.41f, x + 3.13f, y + 3.13f, 10.469999f, Modelo.folha("caixa_partes"), 2, new float[]{0.0f, 0.0f, 8.0f, 8.0f}, new float[]{4.0f, 4.0f, 4.0f, 4.0f});
    }

    @Override
    public List<Solido> pecas(Cena c) {
        ArrayList<Solido> todas = new ArrayList<Solido>(c.modelo.pecas());
        todas.add(QuebraCaixa.cone(c));
        return todas;
    }

    @Override
    public void quebrar(Cena c) {
        Vec3 woofer;
        Solido cone = QuebraCaixa.cone(c);
        Vec3 tweeter = woofer = c.lugar(cone);
        for (Solido s : c.modelo.pecas()) {
            if (!s.nome.equals("tweeter_h0")) continue;
            tweeter = c.lugar(s);
        }
        for (Solido s : c.modelo.pecas()) {
            if (s.nome.startsWith("woofer_")) {
                c.solta(s).fora(woofer, 0.1f).para(c.frente, 0.05f, 0.12f).sobe(0.02f, 0.07f).gira(0.5f).quica(2, 0.4f).vida(18, 28);
                continue;
            }
            if (s.nome.startsWith("tweeter_")) {
                c.solta(s).fora(tweeter, 0.07f).para(c.frente, 0.04f, 0.1f).sobe(0.02f, 0.07f).gira(0.5f).atraso(1).quica(2, 0.4f).vida(18, 26);
                continue;
            }
            if (s.nome.equals("corpo")) {
                for (Solido k : c.nacos(s, 0.21f, 16)) {
                    c.solta(k).fora(c.meio, 0.05f).para(c.tras, 0.0f, 0.03f).sobe(0.03f, 0.1f).gira(0.2f).atraso(1 + c.r.m_188503_(2)).quica(2, 0.25f).vida(22, 32);
                }
                continue;
            }
            if (s.nome.equals("luz")) {
                for (Solido k : c.cacos(s, 0.2f, 6)) {
                    c.solta(k).para(c.frente, 0.05f, 0.11f).sobe(0.02f, 0.09f).gira(0.4f).quica(2, 0.3f).vida(16, 24);
                }
                continue;
            }
            Roteiros.miuda(c, s);
        }
        c.solta(cone).para(c.frente, 0.17f, 0.23f).sobe(0.05f, 0.09f).gira(0.3f).quica(3, 0.45f).vida(26, 34);
        if (c.ligado) {
            c.faiscas(woofer, 9, 0.15f);
        }
    }
}

