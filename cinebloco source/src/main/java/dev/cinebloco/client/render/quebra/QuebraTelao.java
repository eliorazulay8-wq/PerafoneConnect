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

final class QuebraTelao
implements Roteiros.Roteiro {
    QuebraTelao() {
    }

    @Override
    public void quebrar(Cena c) {
        Vec3 embaixo = c.meio;
        block13: for (Solido s : c.modelo.pecas()) {
            switch (s.nome) {
                case "painel": {
                    Solido[] camada = c.camadas(s, 0.3f);
                    for (Solido k : c.cacos(camada[0], 0.34f, 54)) {
                        c.comImagem(c.solta(k.beirada(2, true)).para(c.frente, 0.012f, 0.055f).sobe(-0.01f, 0.04f).espalha(0.012f).gira(0.16f).atraso(c.onda(c.lugar(k), 1.2f, 6)).quica(1, 0.2f).vida(20, 30), k);
                    }
                    for (Solido k : c.cacos(camada[1], 0.7f, 8)) {
                        c.solta(k).para(c.frente, 0.005f, 0.02f).sobe(-0.01f, 0.02f).gira(0.07f).atraso(3 + c.onda(c.lugar(k), 1.2f, 6)).quica(1, 0.2f).vida(22, 32);
                    }
                    continue block13;
                }
                case "borda_cima": 
                case "borda_esq": 
                case "borda_dir": 
                case "faixa": {
                    if (s.nome.equals("faixa")) {
                        embaixo = c.lugar(s);
                    }
                    for (Solido k : c.barras(s, 0.6f)) {
                        c.solta(k).para(c.frente, 0.02f, 0.06f).sobe(0.0f, 0.05f).gira(0.14f).atraso(2 + c.onda(c.lugar(k), 1.0f, 5)).quica(2, 0.3f).vida(24, 34);
                    }
                    continue block13;
                }
                case "suporte": {
                    c.solta(s).sobe(0.01f, 0.04f).gira(0.06f).atraso(5).vida(24, 32);
                    break;
                }
                default: {
                    Roteiros.miuda(c, s);
                }
            }
        }
        if (c.ligado) {
            c.faiscas(embaixo, 12, 0.15f);
        }
    }
}

