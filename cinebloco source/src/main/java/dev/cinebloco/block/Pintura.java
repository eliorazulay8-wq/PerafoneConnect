/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.item.DyeColor
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.block.Block
 */
package dev.cinebloco.block;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.WallManager;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.security.Permissions;
import java.util.Arrays;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class Pintura {
    public static final int PRATA = -1;
    private static final int[] TINTA = new int[]{0xF6F6F6, 16750150, 0xE66EEB, 8571135, 16769370, 10544730, 16752840, 9212315, 0xFFFFFF, 5296855, 11173360, 6259455, 11828565, 6274660, 0xFF5A5A, 3948100};
    private static final int MOLDURA_PRATA = 987156;

    private Pintura() {
    }

    public static boolean pintavel(ScreenType t) {
        return t == ScreenType.TV || t == ScreenType.TELAO || t == ScreenType.MONITOR || t == ScreenType.PROJETOR || t == ScreenType.CAIXA_SOM || t == ScreenType.QUADRO;
    }

    public static Block[] blocos() {
        return (Block[])Arrays.stream(ScreenType.values()).filter(Pintura::pintavel).map(CBRegistry::block).toArray(Block[]::new);
    }

    public static int de(DyeColor d) {
        return d == DyeColor.LIGHT_GRAY ? -1 : d.m_41060_();
    }

    public static int tinta(int cor, int indice) {
        boolean prata;
        boolean bl = prata = cor < 0 || cor > 15;
        if (indice == 1) {
            if (prata) {
                return 987156;
            }
            int c = TINTA[cor];
            return (int)((float)(c >> 16 & 0xFF) * 0.55f) << 16 | (int)((float)(c >> 8 & 0xFF) * 0.55f) << 8 | (int)((float)(c & 0xFF) * 0.55f);
        }
        return prata ? 0xFFFFFF : TINTA[cor];
    }

    public static int doItem(ItemStack s) {
        CompoundTag t = s.m_41737_("BlockEntityTag");
        return t != null && t.m_128441_("cor") ? t.m_128451_("cor") : -1;
    }

    public static void noItem(ItemStack s, int cor) {
        if (cor == -1) {
            CompoundTag t = s.m_41737_("BlockEntityTag");
            if (t != null) {
                t.m_128473_("cor");
                if (t.m_128456_()) {
                    s.m_41749_("BlockEntityTag");
                }
            }
        } else {
            s.m_41698_("BlockEntityTag").m_128405_("cor", cor);
        }
    }

    public static InteractionResult pintar(ServerPlayer p, ScreenBlockEntity be, ItemStack held, DyeColor dye) {
        if (!Permissions.can(p, be, Permissions.Need.EDIT)) {
            S2CFeedback.send(p, false, "cinebloco.msg.no_permission");
            return InteractionResult.CONSUME;
        }
        int cor = Pintura.de(dye);
        ScreenBlockEntity c = be.controller() != null ? be.controller() : be;
        List<ScreenBlockEntity> todos = c.wall() != null && be.m_58904_() != null ? WallManager.members(be.m_58904_(), c) : List.of(be);
        boolean mudou = false;
        for (ScreenBlockEntity m : todos) {
            if (m.cor() == cor) continue;
            m.pintar(cor);
            mudou = true;
        }
        if (mudou) {
            if (!p.m_150110_().f_35937_) {
                held.m_41774_(1);
            }
            p.m_9236_().m_5594_(null, be.m_58899_(), SoundEvents.f_144133_, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        return InteractionResult.CONSUME;
    }
}

