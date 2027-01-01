/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 */
package dev.cinebloco.client.mao;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;

final class Espelho {
    private Espelho() {
    }

    static void aplicar(PoseStack ps) {
        ps.m_85850_().m_252922_().scale(-1.0f, 1.0f, 1.0f);
        ps.m_85850_().m_252943_().scale(-1.0f, 1.0f, 1.0f);
    }

    static MultiBufferSource buffers(MultiBufferSource buf) {
        return rt -> new Avesso(buf.m_6299_(rt));
    }

    private static final class Avesso
    implements VertexConsumer {
        private final VertexConsumer d;
        private final float[][] f = new float[4][12];
        private final int[][] i = new int[4][4];
        private int n;
        private float x;
        private float y;
        private float z;
        private float r = 1.0f;
        private float g = 1.0f;
        private float b = 1.0f;
        private float a = 1.0f;
        private float u;
        private float v;
        private float nx;
        private float ny;
        private float nz;
        private int ou;
        private int ov = 10;
        private int lu = 240;
        private int lv = 240;

        Avesso(VertexConsumer d) {
            this.d = d;
        }

        public VertexConsumer m_5483_(double px, double py, double pz) {
            this.x = (float)px;
            this.y = (float)py;
            this.z = (float)pz;
            return this;
        }

        public VertexConsumer m_6122_(int cr, int cg, int cb, int ca) {
            this.r = (float)cr / 255.0f;
            this.g = (float)cg / 255.0f;
            this.b = (float)cb / 255.0f;
            this.a = (float)ca / 255.0f;
            return this;
        }

        public VertexConsumer m_7421_(float pu, float pv) {
            this.u = pu;
            this.v = pv;
            return this;
        }

        public VertexConsumer m_7122_(int pu, int pv) {
            this.ou = pu;
            this.ov = pv;
            return this;
        }

        public VertexConsumer m_7120_(int pu, int pv) {
            this.lu = pu;
            this.lv = pv;
            return this;
        }

        public VertexConsumer m_5601_(float px, float py, float pz) {
            this.nx = px;
            this.ny = py;
            this.nz = pz;
            return this;
        }

        public void m_5752_() {
            float[] q = this.f[this.n];
            q[0] = this.x;
            q[1] = this.y;
            q[2] = this.z;
            q[3] = this.r;
            q[4] = this.g;
            q[5] = this.b;
            q[6] = this.a;
            q[7] = this.u;
            q[8] = this.v;
            q[9] = this.nx;
            q[10] = this.ny;
            q[11] = this.nz;
            int[] k = this.i[this.n];
            k[0] = this.ou;
            k[1] = this.ov;
            k[2] = this.lu;
            k[3] = this.lv;
            if (++this.n == 4) {
                this.mandar(0);
                this.mandar(3);
                this.mandar(2);
                this.mandar(1);
                this.n = 0;
            }
        }

        private void mandar(int j) {
            float[] q = this.f[j];
            int[] k = this.i[j];
            this.d.m_5483_((double)q[0], (double)q[1], (double)q[2]).m_85950_(q[3], q[4], q[5], q[6]).m_7421_(q[7], q[8]).m_7122_(k[0], k[1]).m_7120_(k[2], k[3]).m_5601_(q[9], q[10], q[11]).m_5752_();
        }

        public void m_7404_(int cr, int cg, int cb, int ca) {
            this.d.m_7404_(cr, cg, cb, ca);
        }

        public void m_141991_() {
            this.d.m_141991_();
        }
    }
}

