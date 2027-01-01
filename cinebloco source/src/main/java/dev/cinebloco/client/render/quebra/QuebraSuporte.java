/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;

final class QuebraSuporte
implements Roteiros.Roteiro {
    QuebraSuporte() {
    }

    @Override
    public void quebrar(Cena c) {
        block10: for (Solido s : c.modelo.pecas()) {
            switch (s.nome) {
                case "placa": {
                    c.solta(s).para(c.frente, 0.04f, 0.08f).sobe(0.08f, 0.13f).gira(0.25f).quica(3, 0.4f).vida(24, 32);
                    break;
                }
                case "pe": {
                    c.solta(s).para(c.tras, 0.04f, 0.08f).sobe(0.06f, 0.11f).gira(0.3f).quica(3, 0.4f).vida(24, 32);
                    break;
                }
                case "base": {
                    for (Solido k : c.barras(s, 0.35f)) {
                        c.solta(k).fora(c.meio, 0.04f).sobe(0.04f, 0.09f).gira(0.18f).atraso(1).quica(2, 0.4f).vida(24, 32);
                    }
                    continue block10;
                }
                default: {
                    c.solta(s).fora(c.meio, 0.05f).sobe(0.06f, 0.12f).espalha(0.03f).gira(0.4f).quica(3, 0.4f).vida(20, 28);
                }
            }
        }
    }
}

