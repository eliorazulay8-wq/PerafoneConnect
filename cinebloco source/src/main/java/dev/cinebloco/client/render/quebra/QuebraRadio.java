/*
 * Decompiled with CFR 0.152.
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Modelo;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;
import java.util.ArrayList;
import java.util.List;

final class QuebraRadio
implements Roteiros.Roteiro {
    private static final float FRENTE_Z = 5.25f;
    private static final float TOPO = 8.75f;
    private static final float[][] BOTOES = new float[][]{{5.25f, 4.4f}, {2.75f, 4.4f}};

    QuebraRadio() {
    }

    private static List<Solido> botoes() {
        ArrayList<Solido> out = new ArrayList<Solido>(2);
        for (float[] b : BOTOES) {
            out.add(Solido.caixa("botao", b[0] - 0.6f, b[1] - 0.6f, 4.75f, b[0] + 0.6f, b[1] + 0.6f, 5.25f, Modelo.folha("radio_partes"), 2, new float[]{0.0f, 0.0f, 4.0f, 4.0f}, new float[]{4.0f, 0.0f, 8.0f, 1.0f}));
        }
        return out;
    }

    private static List<Solido> teclas() {
        ArrayList<Solido> out = new ArrayList<Solido>(5);
        for (int i = 0; i < 5; ++i) {
            float x1 = 6.25f - (float)i * 0.83f;
            out.add(Solido.caixa("tecla", x1 - 0.75f, 8.7f, 6.0f, x1, 9.15f, 7.25f, Modelo.folha("radio_partes"), 1, new float[]{8.0f + 1.5f * (float)i, 0.0f, 9.5f + 1.5f * (float)i, 2.0f}, new float[]{4.0f, 1.0f, 8.0f, 2.0f}));
        }
        return out;
    }

    @Override
    public List<Solido> pecas(Cena c) {
        ArrayList<Solido> todas = new ArrayList<Solido>(c.modelo.pecas());
        todas.addAll(QuebraRadio.botoes());
        todas.addAll(QuebraRadio.teclas());
        return todas;
    }

    @Override
    public void quebrar(Cena c) {
        block11: for (Solido s : c.modelo.pecas()) {
            if (s.nome.startsWith("beira_")) {
                for (Solido k : c.barras(s, 0.4f)) {
                    c.solta(k).fora(c.meio, 0.06f).para(c.frente, 0.02f, 0.07f).sobe(0.04f, 0.11f).gira(0.3f).quica(2, 0.3f).vida(20, 28);
                }
                continue;
            }
            switch (s.nome) {
                case "corpo": {
                    for (Solido k : c.nacos(s, 0.2f, 16)) {
                        c.solta(k).fora(c.meio, 0.07f).sobe(0.05f, 0.14f).gira(0.3f).atraso(c.r.m_188503_(2)).quica(2, 0.25f).vida(22, 32);
                    }
                    if (!c.ligado) continue block11;
                    c.faiscas(c.lugar(s), 8, 0.14f);
                    break;
                }
                case "dial": {
                    for (Solido k : c.cacos(s, 0.11f, 6)) {
                        c.solta(k).para(c.frente, 0.07f, 0.15f).sobe(0.04f, 0.12f).gira(0.55f).quica(2, 0.3f).vida(16, 24);
                    }
                    continue block11;
                }
                case "pe_esq": 
                case "pe_dir": {
                    c.solta(s).fora(c.meio, 0.05f).sobe(0.02f, 0.07f).gira(0.4f).atraso(2).vida(18, 26);
                    break;
                }
                default: {
                    Roteiros.miuda(c, s);
                }
            }
        }
        for (Solido b : QuebraRadio.botoes()) {
            c.solta(b).para(c.frente, 0.1f, 0.17f).sobe(0.1f, 0.17f).espalha(0.03f).gira(0.6f).quica(3, 0.5f).vida(22, 30);
        }
        for (Solido t : QuebraRadio.teclas()) {
            c.solta(t).sobe(0.16f, 0.27f).espalha(0.05f).gira(0.7f).quica(3, 0.5f).vida(22, 30);
        }
    }
}

