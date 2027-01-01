/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceLocation
 */
package dev.cinebloco.client.peraos;

import dev.cinebloco.CineBloco;
import dev.cinebloco.client.peraos.Capas;
import dev.cinebloco.client.peraos.Glifo;
import dev.cinebloco.client.peraos.PeraOS;
import dev.cinebloco.client.peraos.Tela;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public abstract class App {
    protected PeraOS os;

    public abstract String id();

    public String nome() {
        return Component.m_237115_((String)("cinebloco.peraos.app." + this.id())).getString();
    }

    public ResourceLocation icone() {
        return CineBloco.id("textures/peraos/app/" + this.id() + ".png");
    }

    public int fundo() {
        return -15855596;
    }

    public boolean barraEscura() {
        return false;
    }

    void ligar(PeraOS sistema) {
        this.os = sistema;
    }

    public boolean telaCheia() {
        return false;
    }

    public boolean mira() {
        return false;
    }

    public void cliqueMira(int botao) {
    }

    public boolean deitado() {
        return false;
    }

    protected boolean tablet() {
        return this.os.tablet;
    }

    protected boolean deitadoAgora() {
        return this.os.deitadoAgora;
    }

    protected int alturaTela() {
        return this.os.alturaAgora();
    }

    protected Capas capas() {
        return this.os.capas;
    }

    protected void aviso(String s) {
        this.os.aviso(s);
    }

    protected void aviso(Glifo icone, int cor, Glifo fim, int corFim) {
        this.os.aviso(icone, cor, fim, corFim);
    }

    protected void aviso(Glifo icone, int cor, String valor) {
        this.os.aviso(icone, cor, valor);
    }

    protected void avisoErro(String s) {
        this.os.avisoErro(s);
    }

    protected void abrirOutro(String id, @Nullable Consumer<App> depois) {
        this.os.trocarPara(id, depois);
    }

    protected void abrirOutro(String id, int[] de, @Nullable Consumer<App> depois) {
        this.os.trocarPara(id, de, depois);
    }

    protected void clique() {
        this.os.clique();
    }

    public void abriu() {
    }

    public void fechou() {
    }

    public void tick() {
    }

    public abstract void desenhar(Tela var1, int var2, int var3, int var4, int var5, int var6, int var7, float var8);

    public boolean apertou(int x, int y) {
        return false;
    }

    public boolean arrastou(int x, int y, float dx, float dy) {
        return false;
    }

    public boolean soltou(int x, int y, float vy) {
        return false;
    }

    public boolean toque(int x, int y) {
        return false;
    }

    public boolean rolou(int x, int y, double delta) {
        return false;
    }

    public boolean tecla(int key, int scan, int mods) {
        return false;
    }

    public boolean caractere(char c, int mods) {
        return false;
    }

    public boolean voltar() {
        return false;
    }

    public boolean arquivos(List<Path> paths) {
        return false;
    }

    public void autotest(String acao, String arg) {
    }

    public String autotestEstado() {
        return "";
    }

    public boolean digitando() {
        return false;
    }
}

