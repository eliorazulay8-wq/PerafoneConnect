/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.GlobalPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.client.extensions.common.IClientItemExtensions
 */
package dev.cinebloco.item;

import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.mao.MaoTerceiraPessoa;
import dev.cinebloco.config.CBConfig;
import dev.cinebloco.net.C2SControl;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2COpenEditor;
import dev.cinebloco.net.ServerGuard;
import dev.cinebloco.screen.ControlAction;
import dev.cinebloco.security.Permissions;
import dev.cinebloco.server.ChannelActions;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class RemoteItem
extends Item {
    private static final String TAG_POS = "cbPos";
    private static final String TAG_DIM = "cbDim";

    public RemoteItem(Item.Properties props) {
        super(props);
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(MaoTerceiraPessoa.EXTENSOES);
    }

    public InteractionResult m_6225_(UseOnContext ctx) {
        Level level = ctx.m_43725_();
        BlockEntity blockEntity = level.m_7702_(ctx.m_8083_());
        if (!(blockEntity instanceof ScreenBlockEntity)) {
            return InteractionResult.PASS;
        }
        ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
        if (level.f_46443_) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = ctx.m_43722_();
        BlockPos p = be.controller() != null ? be.controller().m_58899_() : ctx.m_8083_();
        RemoteItem.bind(stack, level, p);
        if (ctx.m_43723_() != null) {
            ctx.m_43723_().m_5661_((Component)Component.m_237110_((String)"cinebloco.remote.bound", (Object[])new Object[]{p.m_123341_(), p.m_123342_(), p.m_123343_()}).m_130940_(ChatFormatting.GREEN), true);
        }
        return InteractionResult.CONSUME;
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level.f_46443_) {
            return InteractionResultHolder.m_19090_((Object)stack);
        }
        Optional<GlobalPos> target = RemoteItem.boundTarget(stack);
        if (target.isEmpty()) {
            player.m_5661_((Component)Component.m_237115_((String)"cinebloco.remote.unbound").m_130940_(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.m_19100_((Object)stack);
        }
        if (player instanceof ServerPlayer) {
            BlockEntity blockEntity;
            boolean inRange;
            ServerPlayer sp = (ServerPlayer)player;
            GlobalPos gp = target.get();
            ServerLevel sl = sp.m_284548_();
            boolean sameDim = sl.m_46472_().equals((Object)gp.m_122640_());
            boolean bl = inRange = sameDim && sp.m_20182_().m_82554_(Vec3.m_82512_((Vec3i)gp.m_122646_())) <= (double)((Integer)CBConfig.REMOTE_RANGE.get()).intValue();
            if (!(inRange && sl.m_46749_(gp.m_122646_()) && (blockEntity = sl.m_7702_(gp.m_122646_())) instanceof ScreenBlockEntity)) {
                sp.m_5661_((Component)Component.m_237115_((String)"cinebloco.remote.out_of_range").m_130940_(ChatFormatting.RED), true);
                return InteractionResultHolder.m_19100_((Object)stack);
            }
            ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
            if (sp.m_36341_()) {
                if (!ServerGuard.rateOk(sp, ServerGuard.Rate.CONTROL)) {
                    return InteractionResultHolder.m_19100_((Object)stack);
                }
                if (be.source() == ScreenBlockEntity.Source.CHANNEL) {
                    ChannelActions.zap(sp, be, 1);
                } else {
                    C2SControl.apply(sp, be, ControlAction.TOGGLE, 0L);
                }
            } else {
                CBNetwork.sendTo(sp, new S2COpenEditor(gp.m_122646_(), Permissions.mask(sp, be), true));
            }
        }
        return InteractionResultHolder.m_19096_((Object)stack);
    }

    public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Optional<GlobalPos> t = RemoteItem.boundTarget(stack);
        if (t.isPresent()) {
            BlockPos p = t.get().m_122646_();
            tooltip.add((Component)Component.m_237110_((String)"cinebloco.remote.tooltip.bound", (Object[])new Object[]{p.m_123341_(), p.m_123342_(), p.m_123343_()}).m_130940_(ChatFormatting.GRAY));
        } else {
            tooltip.add((Component)Component.m_237115_((String)"cinebloco.remote.tooltip.unbound").m_130940_(ChatFormatting.GRAY));
        }
    }

    public boolean m_5812_(ItemStack stack) {
        return RemoteItem.boundTarget(stack).isPresent();
    }

    public static void bind(ItemStack stack, Level level, BlockPos pos) {
        CompoundTag tag = stack.m_41784_();
        tag.m_128356_(TAG_POS, pos.m_121878_());
        tag.m_128359_(TAG_DIM, level.m_46472_().m_135782_().toString());
    }

    public static Optional<GlobalPos> boundTarget(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(TAG_POS) || !tag.m_128441_(TAG_DIM)) {
            return Optional.empty();
        }
        ResourceLocation dim = ResourceLocation.m_135820_((String)tag.m_128461_(TAG_DIM));
        if (dim == null) {
            return Optional.empty();
        }
        return Optional.of(GlobalPos.m_122643_((ResourceKey)ResourceKey.m_135785_((ResourceKey)Registries.f_256858_, (ResourceLocation)dim), (BlockPos)BlockPos.m_122022_((long)tag.m_128454_(TAG_POS))));
    }

    public static boolean holdsRemoteFor(Player player, BlockPos pos) {
        for (InteractionHand hand : InteractionHand.values()) {
            Optional<GlobalPos> t;
            ItemStack s = player.m_21120_(hand);
            if (!(s.m_41720_() instanceof RemoteItem) || !(t = RemoteItem.boundTarget(s)).isPresent() || !t.get().m_122646_().equals((Object)pos) || !t.get().m_122640_().equals((Object)player.m_9236_().m_46472_())) continue;
            return true;
        }
        return false;
    }
}

