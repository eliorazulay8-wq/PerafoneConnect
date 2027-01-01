/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;

final class QuebraMonitor
implements Roteiros.Roteiro {
    QuebraMonitor() {
    }

    @Override
    public void quebrar(Cena c) {
        block18: for (Solido s : c.modelo.pecas()) {
            switch (s.nome) {
                case "painel": {
                    Solido[] camada = c.camadas(s, 0.3f);
                    for (Solido k : c.cacos(camada[0], 0.17f, 28)) {
                        c.comImagem(c.solta(k.beirada(2, true)).para(c.frente, 0.05f, 0.16f).fora(c.golpe, 0.045f).sobe(0.02f, 0.12f).gira(0.45f).atraso(c.onda(c.lugar(k), 2.2f, 3)).quica(2, 0.3f).vida(16, 26), k);
                    }
                    for (Solido k : c.cacos(camada[1], 0.4f, 4)) {
                        c.solta(k).para(c.tras, 0.01f, 0.05f).sobe(0.0f, 0.05f).gira(0.14f).atraso(2).vida(20, 28);
                    }
                    if (!c.ligado) continue block18;
                    c.faiscas(c.lugar(s), 9, 0.14f);
                    break;
                }
                case "queixo": {
                    for (Solido k : c.cacos(s, 0.3f, 4)) {
                        c.solta(k).para(c.frente, 0.03f, 0.08f).sobe(0.02f, 0.07f).gira(0.2f).atraso(1).quica(2, 0.3f).vida(20, 28);
                    }
                    continue block18;
                }
                case "base": 
                case "chapa": 
                case "dobra_a": 
                case "dobra_b": {
                    c.solta(s).para(c.tras, 0.01f, 0.045f).sobe(0.02f, 0.06f).gira(0.12f).atraso(2).quica(1, 0.25f).vida(22, 32);
                    break;
                }
                case "teclado": {
                    for (Solido k : c.cacos(s, 0.055f, 24)) {
                        c.solta(k).sobe(0.12f, 0.27f).espalha(0.07f).para(c.frente, 0.0f, 0.05f).gira(0.7f).atraso(c.r.m_188503_(3)).quica(3, 0.5f).vida(20, 30);
                    }
                    continue block18;
                }
                case "mouse_a": 
                case "mouse_b": {
                    c.solta(s).para(c.direita, 0.06f, 0.11f).para(c.frente, 0.02f, 0.06f).sobe(0.1f, 0.13f).gira(0.3f).quica(3, 0.45f).vida(22, 30);
                    break;
                }
                default: {
                    Roteiros.miuda(c, s);
                }
            }
        }
    }
}

