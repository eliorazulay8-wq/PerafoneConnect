/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Modelo;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

final class QuebraTubo
implements Roteiros.Roteiro {
    private static final float[][] BOTOES = new float[][]{{3.25f, 11.75f, 1.0f, 0.75f}, {3.25f, 9.25f, 0.75f, 0.5f}};
    private static final float PAINEL_Z = 3.25f;

    QuebraTubo() {
    }

    private static List<Solido> botoes() {
        ArrayList<Solido> out = new ArrayList<Solido>(2);
        for (float[] b : BOTOES) {
            out.add(Solido.caixa("botao", b[0] - b[2], b[1] - b[2], 3.25f - b[3], b[0] + b[2], b[1] + b[2], 3.25f, Modelo.folha("tubo_partes"), 2, new float[]{0.0f, 0.0f, 4.0f, 4.0f}, new float[]{4.0f, 0.0f, 8.0f, 1.0f}));
        }
        return out;
    }

    @Override
    public List<Solido> pecas(Cena c) {
        ArrayList<Solido> todas = new ArrayList<Solido>(c.modelo.pecas());
        todas.addAll(QuebraTubo.botoes());
        return todas;
    }

    @Override
    public void quebrar(Cena c) {
        Solido vidro = c.modelo.peca("vidro");
        Vec3 tela = vidro != null ? c.lugar(vidro) : c.meio;
        block13: for (Solido s : c.modelo.pecas()) {
            String n = s.nome;
            if (n.startsWith("antena_") || n.startsWith("ponta_")) {
                boolean vareta = n.equals("antena_esq") || n.equals("antena_dir") || n.startsWith("ponta_");
                c.solta(s).sobe(vareta ? 0.2f : 0.1f, vareta ? 0.3f : 0.16f).espalha(0.05f).gira(vareta ? 0.5f : 0.3f).quica(2, 0.4f).vida(26, 36);
                continue;
            }
            if (n.startsWith("mascara_") || n.startsWith("beira_") || n.startsWith("painel_")) {
                for (Solido k : c.barras(s, 0.4f)) {
                    c.solta(k).fora(tela, 0.07f).para(c.frente, 0.02f, 0.08f).sobe(0.04f, 0.12f).gira(0.3f).atraso(1 + c.r.m_188503_(2)).quica(2, 0.3f).vida(20, 30);
                }
                continue;
            }
            if (n.startsWith("pe_")) {
                c.solta(s).fora(c.meio, 0.05f).sobe(0.02f, 0.07f).gira(0.4f).atraso(3).vida(18, 26);
                continue;
            }
            switch (n) {
                case "vidro": {
                    for (Solido k : c.cacos(s, 0.12f, 24)) {
                        c.comImagem(c.solta(k).para(c.frente, 0.1f, 0.24f).fora(tela, 0.06f).sobe(0.02f, 0.14f).gira(0.6f).quica(2, 0.3f).vida(16, 26), k);
                    }
                    if (!c.ligado) continue block13;
                    c.risco(s);
                    break;
                }
                case "corpo": {
                    for (Solido k : c.nacos(s, 0.23f, 14)) {
                        c.solta(k).fora(c.meio, 0.07f).sobe(0.04f, 0.13f).gira(0.22f).atraso(2).quica(2, 0.25f).vida(22, 32);
                    }
                    continue block13;
                }
                case "tubo": 
                case "tubo_tampa": {
                    c.solta(s).para(c.tras, 0.08f, 0.14f).sobe(0.03f, 0.08f).gira(0.25f).atraso(1).quica(2, 0.3f).vida(22, 30);
                    break;
                }
                case "video": {
                    for (Solido k : c.nacos(s, 0.32f, 6)) {
                        c.solta(k).sobe(0.01f, 0.05f).espalha(0.03f).gira(0.08f).atraso(4).quica(1, 0.2f).vida(22, 30);
                    }
                    continue block13;
                }
                default: {
                    Roteiros.miuda(c, s);
                }
            }
        }
        for (Solido b : QuebraTubo.botoes()) {
            c.solta(b).para(c.frente, 0.1f, 0.16f).sobe(0.1f, 0.16f).gira(0.6f).quica(3, 0.5f).vida(22, 30);
        }
        if (c.ligado) {
            c.faiscas(tela, 18, 0.2f);
        }
    }
}

