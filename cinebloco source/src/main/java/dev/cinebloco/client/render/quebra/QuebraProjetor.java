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

final class QuebraProjetor
implements Roteiros.Roteiro {
    QuebraProjetor() {
    }

    @Override
    public void quebrar(Cena c) {
        Solido lente = c.modelo.peca("lente");
        Vec3 boca = lente != null ? c.lugar(lente) : c.meio;
        block10: for (Solido s : c.modelo.pecas()) {
            if (s.nome.startsWith("anel_")) {
                c.solta(s).fora(boca, 0.09f).para(c.frente, 0.04f, 0.09f).sobe(0.02f, 0.08f).gira(0.5f).quica(2, 0.4f).vida(18, 26);
                continue;
            }
            if (s.nome.startsWith("pe_")) {
                c.solta(s).fora(c.meio, 0.06f).sobe(0.03f, 0.09f).gira(0.5f).quica(2, 0.4f).vida(16, 24);
                continue;
            }
            switch (s.nome) {
                case "lente": {
                    c.solta(s).para(c.frente, 0.16f, 0.22f).sobe(0.09f, 0.13f).giraEm(c.direita, 0.55f).quica(3, 0.5f).vida(26, 34);
                    break;
                }
                case "corpo": {
                    for (Solido k : c.nacos(s, 0.22f, 10)) {
                        c.solta(k).fora(c.meio, 0.06f).sobe(0.06f, 0.14f).gira(0.28f).atraso(1).quica(2, 0.3f).vida(20, 30);
                    }
                    continue block10;
                }
                case "frente": {
                    for (Solido k : c.cacos(s, 0.28f, 4)) {
                        c.solta(k).para(c.frente, 0.06f, 0.11f).sobe(0.03f, 0.08f).gira(0.3f).quica(2, 0.3f).vida(18, 26);
                    }
                    continue block10;
                }
                default: {
                    Roteiros.miuda(c, s);
                }
            }
        }
        if (c.ligado) {
            c.faiscas(boca, 14, 0.18f);
        }
    }
}

