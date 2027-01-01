/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dev.cinebloco.client.render.quebra;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.Contorno;
import dev.cinebloco.client.render.quebra.Cena;
import dev.cinebloco.client.render.quebra.Modelo;
import dev.cinebloco.client.render.quebra.Roteiros;
import dev.cinebloco.client.render.quebra.Solido;
import dev.cinebloco.screen.ScreenGeometry;
import dev.cinebloco.screen.ScreenType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class QuebraQuadro
implements Roteiros.Roteiro {
    private static final float BARRA = 0.03125f;

    QuebraQuadro() {
    }

    private static Montagem montar(Cena c) {
        Vec3[] k;
        Montagem vazia = new Montagem(List.of(), List.of());
        ScreenBlockEntity be = c.be;
        if (be == null) {
            return vazia;
        }
        boolean sozinho = be.wall() == null;
        boolean moldura = sozinho && be.settings().showFrame;
        Vec3[] vec3Array = k = sozinho ? Contorno.cantosDaImagem(be) : null;
        if (k == null) {
            ScreenType.Rect r = ScreenGeometry.rect(c.tipo, be.settings());
            double z = r != null ? (double)r.z() : 16.0;
            k = new Vec3[]{ScreenGeometry.screenToWorld(c.pos, be.facing(), c.tipo, 16.0, 16.0, z), ScreenGeometry.screenToWorld(c.pos, be.facing(), c.tipo, 0.0, 16.0, z), ScreenGeometry.screenToWorld(c.pos, be.facing(), c.tipo, 0.0, 0.0, z), ScreenGeometry.screenToWorld(c.pos, be.facing(), c.tipo, 16.0, 0.0, z)};
        }
        Vec3 paraEsq = k[0].m_82546_(k[1]);
        Vec3 paraCima = k[0].m_82546_(k[3]);
        float w = (float)paraEsq.m_82553_();
        float h = (float)paraCima.m_82553_();
        if (w < 0.05f || h < 0.05f) {
            return vazia;
        }
        Vector3f x = new Vector3f((float)paraEsq.f_82479_, (float)paraEsq.f_82480_, (float)paraEsq.f_82481_).normalize();
        Vector3f y = new Vector3f((float)paraCima.f_82479_, (float)paraCima.f_82480_, (float)paraCima.f_82481_).normalize();
        Vector3f z = new Vector3f((Vector3fc)x).cross((Vector3fc)y).normalize();
        c.montadoEm(k[0].m_82549_(k[2]).m_82490_(0.5), new Quaternionf().setFromNormalized((Matrix3fc)new Matrix3f((Vector3fc)x, (Vector3fc)y, (Vector3fc)z)));
        Modelo.Montado m = Modelo.doArquivo("quadro");
        Solido vidro = m.peca("vidro");
        if (vidro == null) {
            return vazia;
        }
        float borda = moldura ? 0.03125f : 0.0f;
        List<Solido> v = List.of(vidro.refeita(new Vector3f(0.0f, 0.0f, 0.012f), w / 2.0f - borda, h / 2.0f - borda, 0.012f));
        ArrayList<Solido> barras = new ArrayList<Solido>(4);
        if (moldura) {
            float fundo = 0.03125f;
            float meioZ = fundo - 0.015625f;
            Solido cima = m.peca("moldura_cima");
            Solido baixo = m.peca("moldura_baixo");
            Solido esq = m.peca("moldura_esq");
            Solido dir = m.peca("moldura_dir");
            if (cima != null) {
                barras.add(cima.refeita(new Vector3f(0.0f, h / 2.0f - 0.015625f, meioZ), w / 2.0f, 0.015625f, fundo));
            }
            if (baixo != null) {
                barras.add(baixo.refeita(new Vector3f(0.0f, -h / 2.0f + 0.015625f, meioZ), w / 2.0f, 0.015625f, fundo));
            }
            if (esq != null) {
                barras.add(esq.refeita(new Vector3f(w / 2.0f - 0.015625f, 0.0f, meioZ), 0.015625f, h / 2.0f - 0.03125f, fundo));
            }
            if (dir != null) {
                barras.add(dir.refeita(new Vector3f(-w / 2.0f + 0.015625f, 0.0f, meioZ), 0.015625f, h / 2.0f - 0.03125f, fundo));
            }
        }
        return new Montagem(v, barras);
    }

    @Override
    public List<Solido> pecas(Cena c) {
        Montagem m = QuebraQuadro.montar(c);
        ArrayList<Solido> todas = new ArrayList<Solido>(m.vidro);
        todas.addAll(m.barras);
        return todas;
    }

    @Override
    public void quebrar(Cena c) {
        Montagem m = QuebraQuadro.montar(c);
        for (Solido vidro : m.vidro) {
            for (Solido k : c.cacos(vidro, 0.22f, 54)) {
                c.comImagem(c.solta(k).para(c.frente, 0.03f, 0.1f).fora(c.golpe, 0.04f).sobe(-0.01f, 0.08f).gira(0.4f).atraso(c.onda(c.lugar(k), 1.3f, 5)).quica(2, 0.3f).vida(18, 28), k);
            }
        }
        for (Solido barra : m.barras) {
            Vec3 lugar = c.lugar(barra);
            for (Solido k : c.barras(barra, 0.7f)) {
                c.solta(k).fora(c.meio, 0.07f).para(c.frente, 0.03f, 0.07f).sobe(lugar.f_82480_ > c.meio.f_82480_ ? 0.06f : 0.0f, lugar.f_82480_ > c.meio.f_82480_ ? 0.12f : 0.04f).gira(0.18f).atraso(1).quica(2, 0.35f).vida(22, 32);
            }
        }
        if (c.ligado) {
            c.faiscas(c.meio.m_82520_(0.0, -0.1, 0.0), 6, 0.12f);
        }
    }

    private record Montagem(List<Solido> vidro, List<Solido> barras) {
    }
}

