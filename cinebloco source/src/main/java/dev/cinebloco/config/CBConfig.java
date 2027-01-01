/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$ConfigValue
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$EnumValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package dev.cinebloco.config;

import dev.cinebloco.screen.AccessMode;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.security.UrlPolicy;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CBConfig {
    public static final ForgeConfigSpec SERVER_SPEC;
    public static final ForgeConfigSpec.BooleanValue WHITELIST_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> WHITELIST;
    public static final ForgeConfigSpec.BooleanValue OPS_BYPASS_WHITELIST;
    public static final ForgeConfigSpec.EnumValue<AccessMode> DEFAULT_ACCESS;
    public static final ForgeConfigSpec.IntValue OP_LEVEL;
    public static final ForgeConfigSpec.BooleanValue ADVENTURE_CAN_CONTROL;
    public static final ForgeConfigSpec.IntValue MAX_WIDTH;
    public static final ForgeConfigSpec.IntValue MAX_HEIGHT;
    public static final ForgeConfigSpec.IntValue MAX_PROJECTION;
    public static final ForgeConfigSpec.IntValue MAX_RENDER_DISTANCE;
    public static final ForgeConfigSpec.IntValue MAX_AUDIO_RANGE;
    public static final ForgeConfigSpec.IntValue INTERACT_DISTANCE;
    public static final ForgeConfigSpec.IntValue REMOTE_RANGE;
    public static final ForgeConfigSpec.IntValue CONTROL_PER_SECOND;
    public static final ForgeConfigSpec.IntValue EDIT_PER_SECOND;
    public static final ForgeConfigSpec.IntValue MAX_CHANNELS_PER_PLAYER;
    public static final ForgeConfigSpec.BooleanValue TAPE_LOOT;
    public static final ForgeConfigSpec.DoubleValue TAPE_CHANCE;
    public static final ForgeConfigSpec.DoubleValue TAPE_RECORDED_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TAPE_LOOT_TABLES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TAPE_RECORDINGS;
    public static final ForgeConfigSpec.IntValue AUTO_OFF_MINUTES;
    public static final ForgeConfigSpec.EnumValue<FileSenders> FILES_WHO;
    public static final ForgeConfigSpec.IntValue FILES_MAX_MB;
    public static final ForgeConfigSpec.IntValue FILES_TOTAL_MB;
    public static final List<String> DEFAULT_WHITELIST;
    public static final List<String> DEFAULT_RECORDINGS;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec.IntValue MAX_ACTIVE_VIDEOS;
    public static final ForgeConfigSpec.IntValue MAX_VIDEO_HEIGHT;
    public static final ForgeConfigSpec.IntValue PERSONAL_VOLUME;
    public static final ForgeConfigSpec.EnumValue<SoundCategoryChoice> SOUND_CATEGORY;
    public static final ForgeConfigSpec.IntValue AUDIO_DELAY_MS;
    public static final ForgeConfigSpec.BooleanValue MUTE_UNFOCUSED;
    public static final ForgeConfigSpec.EnumValue<RenderMode> RENDER_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> VLC_PATH;
    public static final ForgeConfigSpec.ConfigValue<String> VLC_EXTRA_ARGS;
    public static final ForgeConfigSpec.BooleanValue YTDLP_AUTO_DOWNLOAD;
    public static final ForgeConfigSpec.ConfigValue<String> YTDLP_PATH;
    public static final ForgeConfigSpec.BooleanValue SHOW_DEBUG;
    public static final ForgeConfigSpec.BooleanValue AIM_HUD;
    public static final ForgeConfigSpec.BooleanValue WHEEL_SHIFT_CLICK;
    public static final ForgeConfigSpec.BooleanValue PHONE_3D;
    public static final ForgeConfigSpec.EnumValue<Mp3HudMode> MP3_HUD;
    public static final ForgeConfigSpec.EnumValue<HudCorner> MP3_HUD_CORNER;
    public static final ForgeConfigSpec.ConfigValue<String> SPOTIFY_CLIENT_ID;
    public static final ForgeConfigSpec.ConfigValue<String> SPOTIFY_CLIENT_SECRET;
    public static final ForgeConfigSpec.IntValue FILES_CACHE_MB;

    private CBConfig() {
    }

    public static ScreenSettings.Limits limits() {
        try {
            return new ScreenSettings.Limits(((Integer)MAX_WIDTH.get()).intValue(), ((Integer)MAX_HEIGHT.get()).intValue(), ((Integer)MAX_PROJECTION.get()).intValue(), (Integer)MAX_RENDER_DISTANCE.get(), (Integer)MAX_AUDIO_RANGE.get());
        }
        catch (IllegalStateException notLoaded) {
            return ScreenSettings.Limits.SAFE_DEFAULT;
        }
    }

    public static <T> T safe(ForgeConfigSpec.ConfigValue<T> v, T fallback) {
        try {
            return (T)v.get();
        }
        catch (IllegalStateException e) {
            return fallback;
        }
    }

    static {
        DEFAULT_WHITELIST = List.of("youtube.com", "youtu.be", "googlevideo.com", "ytimg.com", "twitch.tv", "ttvnw.net", "kick.com", "imgur.com", "gyazo.com", "tenor.com", "giphy.com", "discordapp.com", "discordapp.net", "catbox.moe", "streamable.com", "vimeo.com", "vimeocdn.com", "soundcloud.com", "sndcdn.com", "archive.org", "githubusercontent.com", "dropbox.com", "dropboxusercontent.com", "redd.it", "twimg.com");
        DEFAULT_RECORDINGS = List.of("vhs|A Noite dos Mortos-Vivos (1968)|https://archive.org/download/NightOfTheLivingDead1968-Restored/Notld1968Restoration-desktop.mp4", "vhs|Zumbi Branco (1932)|https://archive.org/download/WhiteZombie1932/WhiteZombie.mp4", "vhs|Mortos que Matam (1964)|https://archive.org/download/TheLastManOnEarth_72/the_last_man_on_earth.mp4", "vhs|Big Buck Bunny|https://www.youtube.com/watch?v=aqz-KE-bpKQ", "vhs|Sintel|https://www.youtube.com/watch?v=eRsGyueVLvQ", "vhs|Tears of Steel|https://www.youtube.com/watch?v=R6MlUcmOul8", "vhs|Elephants Dream|https://www.youtube.com/watch?v=TLkA0RELQ1g", "vhs|Cosmos Laundromat|https://www.youtube.com/watch?v=Y-rmzh0PI3c", "cassete|Maple Leaf Rag (Scott Joplin)|https://archive.org/download/MapleLeafRag/MapleLeafRag.mp3", "cassete|Beethoven: 5\u00aa Sinfonia|https://archive.org/download/SymphonyNo.5/Ludwig_van_Beethoven_-_symphony_no._5_in_c_minor_op._67_-_i._allegro_con_brio.mp3");
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment(new String[]{"Lista de sites permitidos (s\u00f3 vale com 'restringir' ligado). Aceita dom\u00ednio (inclui subdom\u00ednios),", "'=host.exato', IP (1.2.3.4), faixa CIDR (192.168.0.0/16) e 'localhost'."}).push("whitelist");
        WHITELIST_ENABLED = b.comment(new String[]{"S\u00f3 aceitar links dos sites da lista abaixo. Desligado (o padr\u00e3o): qualquer link http/https toca.", "Vale ligar em servidor p\u00fablico: quem p\u00f5e um link consegue ver o IP de quem assiste.", "No jogo: /cinebloco whitelist ligar | desligar."}).define("restringir", false);
        WHITELIST = b.defineListAllowEmpty("sites", DEFAULT_WHITELIST, o -> {
            String s;
            return o instanceof String && UrlPolicy.isValidEntry(s = (String)o);
        });
        OPS_BYPASS_WHITELIST = b.comment("OPs podem usar links fora da whitelist.").define("opsIgnoramWhitelist", true);
        b.pop();
        b.push("permissoes");
        DEFAULT_ACCESS = b.comment("Acesso padr\u00e3o de telas novas: PUBLICO, SO_CONTROLE ou PRIVADO.").defineEnum("acessoPadrao", (Enum)AccessMode.SO_CONTROLE);
        OP_LEVEL = b.comment("N\u00edvel de OP que manda em todas as telas.").defineInRange("nivelOp", 2, 1, 4);
        ADVENTURE_CAN_CONTROL = b.comment("Jogadores em modo aventura podem dar play/pause/volume.").define("aventuraPodeControlar", true);
        b.pop();
        b.push("limites");
        MAX_WIDTH = b.comment("Largura m\u00e1xima de quadros/proje\u00e7\u00f5es, em blocos.").defineInRange("larguraMax", 32, 1, 256);
        MAX_HEIGHT = b.comment("Altura m\u00e1xima de quadros/proje\u00e7\u00f5es, em blocos.").defineInRange("alturaMax", 32, 1, 256);
        MAX_PROJECTION = b.comment("Dist\u00e2ncia m\u00e1xima de proje\u00e7\u00e3o, em blocos.").defineInRange("projecaoMax", 32, 1, 128);
        MAX_RENDER_DISTANCE = b.comment("Dist\u00e2ncia m\u00e1xima em que uma tela aparece, em blocos.").defineInRange("distanciaRenderMax", 128, 16, 512);
        MAX_AUDIO_RANGE = b.comment("Alcance m\u00e1ximo do som, em blocos.").defineInRange("alcanceSomMax", 96, 4, 256);
        INTERACT_DISTANCE = b.comment("Dist\u00e2ncia m\u00e1xima para editar/controlar uma tela com a m\u00e3o, em blocos (al\u00e9m do tamanho da tela).").defineInRange("distanciaInteracao", 12, 4, 64);
        REMOTE_RANGE = b.comment("Alcance do controle remoto, em blocos.").defineInRange("alcanceControle", 48, 4, 256);
        CONTROL_PER_SECOND = b.comment("Comandos de controle por segundo por jogador (anti-spam).").defineInRange("controlesPorSegundo", 10, 1, 100);
        EDIT_PER_SECOND = b.comment("Edi\u00e7\u00f5es por segundo por jogador (anti-spam).").defineInRange("edicoesPorSegundo", 3, 1, 20);
        MAX_CHANNELS_PER_PLAYER = b.comment("Quantos canais cada jogador pode criar (OPs n\u00e3o t\u00eam limite).").defineInRange("canaisPorJogador", 4, 0, 64);
        b.pop();
        b.comment("Fitas VHS e cassete encontradas em ba\u00fas de loot.").push("fitas");
        TAPE_LOOT = b.comment("Liga as fitas no loot.").define("lootAtivo", true);
        TAPE_CHANCE = b.comment("Chance (0 a 1) de um ba\u00fa de loot vir com uma fita.").defineInRange("chance", 0.08, 0.0, 1.0);
        TAPE_RECORDED_CHANCE = b.comment("Das fitas encontradas, a parte que j\u00e1 vem gravada (0 a 1). O resto vem virgem.").defineInRange("chanceGravada", 0.6, 0.0, 1.0);
        TAPE_LOOT_TABLES = b.comment("Come\u00e7o do nome das tabelas de loot que podem ter fitas ('chests/' = ba\u00fas de estruturas, de qualquer mod).").defineListAllowEmpty("tabelas", List.of("chests/"), o -> {
            String s;
            return o instanceof String && !(s = (String)o).isBlank();
        });
        TAPE_RECORDINGS = b.comment("Fitas gravadas: 'vhs|T\u00edtulo|link' ou 'cassete|T\u00edtulo|link'. O link tamb\u00e9m precisa passar na whitelist.").defineListAllowEmpty("gravadas", DEFAULT_RECORDINGS, o -> {
            String s;
            return o instanceof String && (s = (String)o).chars().filter(c -> c == 124).count() >= 2L;
        });
        b.pop();
        b.push("aparelhos");
        AUTO_OFF_MINUTES = b.comment(new String[]{"TVs e monitores ligados sem tocar nada (parados, pausados ou sem nada na lista) se", "desligam sozinhos depois desse tempo, em minutos. 0 = nunca."}).defineInRange("desligarSozinhaMin", 5, 0, 1440);
        b.pop();
        b.comment(new String[]{"Arquivos do PC (v\u00eddeo, m\u00fasica, imagem) mandados pela tela de gravar fita. Ficam guardados no servidor,", "em <mundo>/cinebloco/arquivos, e cada jogador baixa uma c\u00f3pia quando precisa tocar (pela conex\u00e3o do jogo,", "sem subir o ping). O mesmo arquivo mandado de novo n\u00e3o ocupa espa\u00e7o."}).push("arquivos");
        FILES_WHO = b.comment("Quem pode mandar: TODOS, OPS ou NINGUEM (desliga).").defineEnum("quemPodeMandar", (Enum)FileSenders.TODOS);
        FILES_MAX_MB = b.comment("Tamanho m\u00e1ximo de cada arquivo, em MB.").defineInRange("tamanhoMaxMB", 2048, 1, 65536);
        FILES_TOTAL_MB = b.comment("Espa\u00e7o total para os arquivos no servidor, em MB (cheio: novos envios s\u00e3o recusados).").defineInRange("espacoTotalMB", 20480, 16, 0x100000);
        b.pop();
        SERVER_SPEC = b.build();
        b = new ForgeConfigSpec.Builder();
        b.push("desempenho");
        MAX_ACTIVE_VIDEOS = b.comment("Quantos v\u00eddeos podem estar tocando ao mesmo tempo (os mais perto/vis\u00edveis ganham).").defineInRange("videosAtivosMax", 6, 1, 32);
        MAX_VIDEO_HEIGHT = b.comment("Resolu\u00e7\u00e3o m\u00e1xima decodificada (altura em pixels). Menos = mais FPS.").defineInRange("resolucaoMax", 720, 144, 2160);
        b.pop();
        b.push("som");
        PERSONAL_VOLUME = b.comment("Seu volume pessoal para todas as telas (0-100).").defineInRange("volumePessoal", 100, 0, 100);
        SOUND_CATEGORY = b.comment("Qual slider de som do Minecraft controla as telas.").defineEnum("categoria", (Enum)SoundCategoryChoice.RECORDS);
        AUDIO_DELAY_MS = b.comment("Lat\u00eancia da sa\u00edda de som do Minecraft (fila do OpenAL), em ms. Ajuste se o som vier adiantado/atrasado.").defineInRange("latenciaSomMs", 200, 0, 1000);
        MUTE_UNFOCUSED = b.comment("Silenciar as telas quando a janela do jogo perde o foco.").define("mutarSemFoco", true);
        b.pop();
        b.push("visual");
        RENDER_MODE = b.comment("AUTO detecta shaders (Oculus/Iris). EMISSIVO deixa a tela sempre acesa com shader.").defineEnum("modoRender", (Enum)RenderMode.AUTO);
        SHOW_DEBUG = b.comment("Mostra informa\u00e7\u00f5es de diagn\u00f3stico na tela F3.").define("mostrarDiagnostico", false);
        AIM_HUD = b.comment("Ao mirar numa tela: mostra o que est\u00e1 tocando e a dica da roda de controle.").define("avisoAoMirar", true);
        WHEEL_SHIFT_CLICK = b.comment("Agachar + bot\u00e3o direito (m\u00e3o vazia ou controle remoto) abre a roda de controle.").define("rodaComShift", true);
        PHONE_3D = b.comment("Celular e tablet levantados na cara: as m\u00e3os trazem o pr\u00f3prio aparelho para a frente do rosto e o mouse mexe na tela dele (d\u00e1 para andar). Desligado = a tela plana. Tamb\u00e9m nos Ajustes do celular.").define("celular3d", true);
        b.pop();
        b.push("mp3");
        MP3_HUD = b.comment("Cart\u00e3o do MP3: AUTO aparece ao trocar de m\u00fasica ou mexer (e fica com o MP3 na m\u00e3o), SEMPRE fica na tela, NUNCA esconde.").defineEnum("cartao", (Enum)Mp3HudMode.AUTO);
        MP3_HUD_CORNER = b.comment("Canto da tela do cart\u00e3o do MP3.").defineEnum("canto", (Enum)HudCorner.CIMA_ESQUERDA);
        b.pop();
        b.push("vlc");
        VLC_PATH = b.comment("Pasta do VLC (vazio = autom\u00e1tico: natives embutidos ou VLC instalado).").define("pasta", (Object)"");
        VLC_EXTRA_ARGS = b.comment("Argumentos extras do VLC, separados por espa\u00e7o (avan\u00e7ado).").define("argumentosExtras", (Object)"");
        b.pop();
        b.comment("YouTube, Twitch, Kick, Vimeo, SoundCloud... usam o yt-dlp (oficial, conferido por SHA-256, procura atualiza\u00e7\u00e3o todo dia).").push("ytdlp");
        YTDLP_AUTO_DOWNLOAD = b.comment("Baixar o yt-dlp automaticamente na primeira vez que precisar.").define("baixarAutomaticamente", true);
        YTDLP_PATH = b.comment("Caminho de um yt-dlp seu (vazio = usar o do CineBloco).").define("caminho", (Object)"");
        b.pop();
        b.comment(new String[]{"Spotify: sem nada aqui, playlists entram com at\u00e9 100 m\u00fasicas (\u00e1lbuns inteiros).", "Para playlists INTEIRAS, crie um app gr\u00e1tis em developer.spotify.com e cole o Client ID e o Client Secret."}).push("spotify");
        SPOTIFY_CLIENT_ID = b.define("clientId", (Object)"");
        SPOTIFY_CLIENT_SECRET = b.define("clientSecret", (Object)"");
        b.pop();
        b.comment(new String[]{"C\u00f3pias dos arquivos do PC que outros jogadores mandaram (em cinebloco/arquivos). As mais antigas saem", "quando passa do limite; se precisar de novo, baixa de novo do servidor."}).push("arquivos");
        FILES_CACHE_MB = b.comment("Espa\u00e7o m\u00e1ximo das c\u00f3pias, em MB.").defineInRange("cacheMaxMB", 4096, 64, 0x100000);
        b.pop();
        CLIENT_SPEC = b.build();
    }

    public static enum FileSenders {
        TODOS,
        OPS,
        NINGUEM;

    }

    public static enum SoundCategoryChoice {
        RECORDS,
        MUSIC,
        AMBIENT,
        BLOCKS,
        MASTER;

    }

    public static enum RenderMode {
        AUTO,
        NORMAL,
        EMISSIVO;

    }

    public static enum Mp3HudMode {
        AUTO,
        SEMPRE,
        NUNCA;

    }

    public static enum HudCorner {
        CIMA_ESQUERDA,
        CIMA_DIREITA,
        BAIXO_ESQUERDA,
        BAIXO_DIREITA;

    }
}

