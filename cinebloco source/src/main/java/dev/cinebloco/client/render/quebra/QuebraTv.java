/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;
import net.minecraft.world.phys.Vec3;

final class QuebraTv
implements Roteiros.Roteiro {
    QuebraTv() {
    }

    @Override
    public void quebrar(Cena c) {
        Vec3 placa = c.meio;
        block10: for (Solido s : c.modelo.pecas()) {
            switch (s.nome) {
                case "painel": {
                    Solido[] camada = c.camadas(s, 0.3f);
                    for (Solido k : c.cacos(camada[0], 0.2f, 44)) {
                        c.comImagem(c.solta(k.beirada(2, true)).para(c.frente, 0.05f, 0.17f).fora(c.golpe, 0.05f).sobe(0.02f, 0.13f).gira(0.45f).atraso(c.onda(c.lugar(k), 1.4f, 4)).quica(2, 0.3f).vida(16, 28), k);
                    }
                    for (Solido k : c.cacos(camada[1], 0.45f, 8)) {
                        c.solta(k).para(c.tras, 0.01f, 0.05f).sobe(0.0f, 0.05f).espalha(0.015f).gira(0.14f).atraso(2 + c.onda(c.lugar(k), 1.4f, 4)).vida(20, 30);
                    }
                    continue block10;
                }
                case "traseira": {
                    for (Solido k : c.cacos(s, 0.36f, 8)) {
                        c.solta(k).para(c.tras, 0.03f, 0.09f).sobe(0.0f, 0.07f).espalha(0.02f).gira(0.18f).atraso(1 + c.r.m_188503_(2)).vida(18, 28);
                    }
                    continue block10;
                }
                case "trilho": {
                    placa = c.lugar(s);
                    for (Solido k : c.barras(s, 0.55f)) {
                        c.solta(k).sobe(0.03f, 0.08f).espalha(0.025f).gira(0.1f).quica(2, 0.35f).atraso(2).vida(24, 34);
                    }
                    continue block10;
                }
                default: {
                    Roteiros.miuda(c, s);
                }
            }
        }
        if (c.ligado) {
            c.faiscas(placa, 10, 0.15f);
        }
    }
}

