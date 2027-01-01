/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.DyeItem
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.BaseEntityBlock
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Mirror
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.Rotation
 *  net.minecraft.world.level.block.SimpleWaterloggedBlock
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.entity.BlockEntityTicker
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.BooleanProperty
 *  net.minecraft.world.level.block.state.properties.DirectionProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.Fluid
 *  net.minecraft.world.level.material.FluidState
 *  net.minecraft.world.level.material.Fluids
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  net.minecraftforge.client.extensions.common.IClientBlockExtensions
 */
package dev.cinebloco.block;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.block.Controles;
import dev.cinebloco.block.Pintura;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.TapeActions;
import dev.cinebloco.block.TelaoParte;
import dev.cinebloco.block.TvParte;
import dev.cinebloco.block.WallManager;
import dev.cinebloco.client.render.Quebra;
import dev.cinebloco.item.PendriveItem;
import dev.cinebloco.item.RemoteItem;
import dev.cinebloco.item.TabletItem;
import dev.cinebloco.item.TapeItem;
import dev.cinebloco.net.CBNetwork;
import dev.cinebloco.net.S2CFeedback;
import dev.cinebloco.net.S2COpenEditor;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.TvTamanho;
import dev.cinebloco.security.Permissions;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;

public abstract class ScreenBlock
extends BaseEntityBlock
implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.f_61362_;
    public static final BooleanProperty POWERED = BlockStateProperties.f_61448_;
    public static final BooleanProperty LIT = BlockStateProperties.f_61443_;
    public final ScreenType type;

    protected ScreenBlock(ScreenType type, BlockBehaviour.Properties props) {
        super(props);
        this.type = type;
        this.m_49959_((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.f_49792_.m_61090_()).m_61124_((Property)this.facingProperty(), (Comparable)Direction.NORTH)).m_61124_((Property)WATERLOGGED, (Comparable)Boolean.valueOf(false))).m_61124_((Property)POWERED, (Comparable)Boolean.valueOf(false))).m_61124_((Property)LIT, (Comparable)Boolean.valueOf(false)));
    }

    @Nullable
    public static BlockPos meio(BlockPos pos, BlockState state) {
        if (state.m_60734_() instanceof ScreenBlock) {
            return pos;
        }
        if (state.m_60734_() instanceof TvParte || state.m_60734_() instanceof TelaoParte) {
            return TelaoParte.principal(pos, state);
        }
        return null;
    }

    public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        consumer.accept(Quebra.EXTENSOES);
    }

    public abstract DirectionProperty facingProperty();

    public Direction facing(BlockState state) {
        return (Direction)state.m_61143_((Property)this.facingProperty());
    }

    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(new Property[]{this.facingProperty(), WATERLOGGED, POWERED, LIT});
    }

    public RenderShape m_7514_(BlockState state) {
        return this.type == ScreenType.TV ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (this.type == ScreenType.TV) {
            return TvTamanho.forma(this.facing(state), TvParte.escala(level, pos), 1, false);
        }
        if (Projetor.pendurado(state)) {
            return this.type.shapePendurado(this.facing(state));
        }
        return this.type.shape(this.facing(state), state.m_61138_((Property)Caixa.DEITADA) && (Boolean)state.m_61143_((Property)Caixa.DEITADA) != false);
    }

    public boolean m_7923_(BlockState state) {
        return true;
    }

    protected BlockState withWater(BlockState state, BlockPlaceContext ctx) {
        boolean water = ctx.m_43725_().m_6425_(ctx.m_8083_()).m_76152_() == Fluids.f_76193_;
        return (BlockState)state.m_61124_((Property)WATERLOGGED, (Comparable)Boolean.valueOf(water));
    }

    public void m_6402_(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        BlockEntity blockEntity;
        super.m_6402_(level, pos, state, placer, stack);
        if (!level.f_46443_ && (blockEntity = level.m_7702_(pos)) instanceof ScreenBlockEntity) {
            ServerPlayer p;
            ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
            ServerPlayer sp = placer instanceof ServerPlayer ? (p = (ServerPlayer)placer) : null;
            be.onPlaced(sp);
            if (this.type.joinsByTouch()) {
                WallManager.placed(be, sp, sp != null && sp.m_36341_());
            }
            if (this.type == ScreenType.TELAO) {
                TelaoParte.colocar(level, pos, this.facing(state));
            }
            if (this.type == ScreenType.TV) {
                be.conferirTv();
            }
        }
    }

    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ScreenBlockEntity target;
        BlockEntity blockEntity;
        ServerPlayer sp;
        ItemStack held;
        block20: {
            block19: {
                held = player.m_21120_(hand);
                if (held.m_41720_() instanceof RemoteItem) {
                    return InteractionResult.PASS;
                }
                if (level.f_46443_) {
                    return InteractionResult.SUCCESS;
                }
                if (!(player instanceof ServerPlayer)) break block19;
                sp = (ServerPlayer)player;
                blockEntity = level.m_7702_(pos);
                if (blockEntity instanceof ScreenBlockEntity) break block20;
            }
            return InteractionResult.CONSUME;
        }
        ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
        Item item = held.m_41720_();
        if (item instanceof DyeItem) {
            DyeItem dye = (DyeItem)item;
            if (Pintura.pintavel(this.type)) {
                return Pintura.pintar(sp, be, held, dye.m_41089_());
            }
        }
        if ((target = be.controller()) == null) {
            return InteractionResult.CONSUME;
        }
        if (held.m_41720_() instanceof TapeItem) {
            TapeActions.insert(sp, target, hand);
        } else if (held.m_41720_() instanceof PendriveItem) {
            TapeActions.insertPendrive(sp, target, hand);
        } else if (target.type() == ScreenType.SUPORTE && held.m_41720_() instanceof TabletItem) {
            TapeActions.placeTablet(sp, target, hand);
        } else if (target.type() == ScreenType.SUPORTE && !target.hasTablet()) {
            S2CFeedback.send(sp, false, "cinebloco.stand.empty");
        } else if (!(Controles.temControles(target.type()) && held.m_41619_() && Controles.press(sp, target, Controles.hit(target.type(), target.facing(), pos, hit.m_82450_()), 10))) {
            if (held.m_41619_() && sp.m_36341_() && !target.tape().m_41619_()) {
                TapeActions.eject(sp, target);
            } else {
                CBNetwork.sendTo(sp, new S2COpenEditor(target.m_58899_(), Permissions.mask(sp, target), false));
            }
        }
        return InteractionResult.CONSUME;
    }

    public void m_6810_(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        BlockEntity blockEntity;
        if (!state.m_60713_(newState.m_60734_()) && !level.f_46443_ && (blockEntity = level.m_7702_(pos)) instanceof ScreenBlockEntity) {
            ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
            be.onBroken();
        }
        if (!state.m_60713_(newState.m_60734_()) && !level.f_46443_ && this.type == ScreenType.TELAO) {
            TelaoParte.tirar(level, pos, this.facing(state));
        }
        if (!state.m_60713_(newState.m_60734_()) && !level.f_46443_ && this.type == ScreenType.TV) {
            TvParte.tirar(level, pos, this.facing(state));
        }
        super.m_6810_(state, level, pos, newState, moving);
    }

    public void m_6861_(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        super.m_6861_(state, level, pos, block, fromPos, moving);
        if (level.f_46443_) {
            return;
        }
        boolean powered = level.m_276867_(pos);
        if (powered != (Boolean)state.m_61143_((Property)POWERED)) {
            BlockEntity blockEntity;
            level.m_7731_(pos, (BlockState)state.m_61124_((Property)POWERED, (Comparable)Boolean.valueOf(powered)), 2);
            if (powered && (blockEntity = level.m_7702_(pos)) instanceof ScreenBlockEntity) {
                ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
                be.onRedstonePulse();
            }
        }
    }

    public boolean m_7278_(BlockState state) {
        return true;
    }

    public int m_6782_(BlockState state, Level level, BlockPos pos) {
        int n;
        BlockEntity blockEntity = level.m_7702_(pos);
        if (blockEntity instanceof ScreenBlockEntity) {
            ScreenBlockEntity be = (ScreenBlockEntity)blockEntity;
            n = be.analogProgress();
        } else {
            n = 0;
        }
        return n;
    }

    public FluidState m_5888_(BlockState state) {
        return (Boolean)state.m_61143_((Property)WATERLOGGED) != false ? Fluids.f_76193_.m_76068_(false) : super.m_5888_(state);
    }

    public BlockState m_7417_(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (((Boolean)state.m_61143_((Property)WATERLOGGED)).booleanValue()) {
            level.m_186469_(pos, (Fluid)Fluids.f_76193_, Fluids.f_76193_.m_6718_((LevelReader)level));
        }
        return super.m_7417_(state, dir, neighbor, level, pos, neighborPos);
    }

    public BlockState m_6843_(BlockState state, Rotation rotation) {
        return (BlockState)state.m_61124_((Property)this.facingProperty(), (Comparable)rotation.m_55954_(this.facing(state)));
    }

    public BlockState m_6943_(BlockState state, Mirror mirror) {
        return state.m_60717_(mirror.m_54846_(this.facing(state)));
    }

    @Nullable
    public BlockEntity m_142194_(BlockPos pos, BlockState state) {
        return new ScreenBlockEntity(pos, state);
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> m_142354_(Level level, BlockState state, BlockEntityType<T> beType) {
        return level.f_46443_ ? null : ScreenBlock.m_152132_(beType, (BlockEntityType)((BlockEntityType)CBRegistry.SCREEN_BE.get()), ScreenBlockEntity::serverTick);
    }

    public static class Projetor
    extends Omni {
        public static final BooleanProperty TETO = BooleanProperty.m_61465_((String)"teto");

        public Projetor(ScreenType type, BlockBehaviour.Properties props) {
            super(type, props);
            this.m_49959_((BlockState)this.m_49966_().m_61124_((Property)TETO, (Comparable)Boolean.valueOf(false)));
        }

        @Override
        protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
            super.m_7926_(builder);
            builder.m_61104_(new Property[]{TETO});
        }

        @Override
        public BlockState m_5573_(BlockPlaceContext ctx) {
            Direction face = ctx.m_43719_();
            Direction front = face.m_122434_().m_122479_() ? face : ctx.m_8125_();
            return this.withWater((BlockState)((BlockState)this.m_49966_().m_61124_((Property)this.facingProperty(), (Comparable)front)).m_61124_((Property)TETO, (Comparable)Boolean.valueOf(face == Direction.DOWN)), ctx);
        }

        public void posicao(Level level, BlockPos pos, BlockState state, int qual, @Nullable Player p) {
            Direction lado;
            Direction f = (Direction)state.m_61143_((Property)BlockStateProperties.f_61372_);
            Direction direction = f.m_122434_().m_122479_() ? f : (lado = p != null ? p.m_6350_() : Direction.NORTH);
            Direction novo = qual == 1 ? Direction.UP : (qual == 2 ? Direction.DOWN : lado);
            BlockState next = (BlockState)state.m_61124_((Property)BlockStateProperties.f_61372_, (Comparable)novo);
            if (next != state) {
                level.m_7731_(pos, next, 3);
            }
        }

        public static int posicaoDe(BlockState state) {
            Direction f = (Direction)state.m_61143_((Property)BlockStateProperties.f_61372_);
            return f == Direction.UP ? 1 : (f == Direction.DOWN ? 2 : 0);
        }

        public static boolean pendurado(BlockState state) {
            return state.m_61138_((Property)TETO) && (Boolean)state.m_61143_((Property)TETO) != false && ((Direction)state.m_61143_((Property)BlockStateProperties.f_61372_)).m_122434_().m_122479_();
        }
    }

    public static class Caixa
    extends Omni {
        public static final BooleanProperty DEITADA = BooleanProperty.m_61465_((String)"deitada");

        public Caixa(ScreenType type, BlockBehaviour.Properties props) {
            super(type, props);
            this.m_49959_((BlockState)this.m_49966_().m_61124_((Property)DEITADA, (Comparable)Boolean.valueOf(false)));
        }

        @Override
        protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
            super.m_7926_(builder);
            builder.m_61104_(new Property[]{DEITADA});
        }

        @Override
        public BlockState m_5573_(BlockPlaceContext ctx) {
            Direction face = ctx.m_43719_();
            Direction front = face == Direction.UP ? ctx.m_8125_().m_122424_() : face;
            return this.withWater((BlockState)this.m_49966_().m_61124_((Property)this.facingProperty(), (Comparable)front), ctx);
        }

        public void posicao(Level level, BlockPos pos, BlockState state, int qual, @Nullable Player p) {
            BlockState next;
            Direction f = (Direction)state.m_61143_((Property)BlockStateProperties.f_61372_);
            Direction lado = f.m_122434_().m_122479_() ? f : (p != null ? p.m_6350_().m_122424_() : Direction.NORTH);
            switch (qual) {
                case 1: {
                    BlockState blockState = (BlockState)((BlockState)state.m_61124_((Property)BlockStateProperties.f_61372_, (Comparable)lado)).m_61124_((Property)DEITADA, (Comparable)Boolean.valueOf(true));
                    break;
                }
                case 2: {
                    BlockState blockState = (BlockState)((BlockState)state.m_61124_((Property)BlockStateProperties.f_61372_, (Comparable)Direction.UP)).m_61124_((Property)DEITADA, (Comparable)Boolean.valueOf(false));
                    break;
                }
                default: {
                    BlockState blockState = next = (BlockState)((BlockState)state.m_61124_((Property)BlockStateProperties.f_61372_, (Comparable)lado)).m_61124_((Property)DEITADA, (Comparable)Boolean.valueOf(false));
                }
            }
            if (next != state) {
                level.m_7731_(pos, next, 3);
            }
        }

        public static int posicaoDe(BlockState state) {
            if (!state.m_61138_((Property)DEITADA)) {
                return 0;
            }
            Direction f = (Direction)state.m_61143_((Property)BlockStateProperties.f_61372_);
            return f == Direction.UP ? 2 : (f == Direction.DOWN ? -1 : ((Boolean)state.m_61143_((Property)DEITADA) != false ? 1 : 0));
        }
    }

    public static class Omni
    extends ScreenBlock {
        public static final BooleanProperty FRAME = BooleanProperty.m_61465_((String)"frame");

        public Omni(ScreenType type, BlockBehaviour.Properties props) {
            super(type, props);
            this.m_49959_((BlockState)this.m_49966_().m_61124_((Property)FRAME, (Comparable)Boolean.valueOf(true)));
        }

        @Override
        public DirectionProperty facingProperty() {
            return BlockStateProperties.f_61372_;
        }

        @Override
        protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
            super.m_7926_(builder);
            builder.m_61104_(new Property[]{FRAME});
        }

        public BlockState m_5573_(BlockPlaceContext ctx) {
            return this.withWater((BlockState)this.m_49966_().m_61124_((Property)this.facingProperty(), (Comparable)ctx.m_43719_()), ctx);
        }
    }

    public static class Horizontal
    extends ScreenBlock {
        public Horizontal(ScreenType type, BlockBehaviour.Properties props) {
            super(type, props);
        }

        @Override
        public DirectionProperty facingProperty() {
            return BlockStateProperties.f_61374_;
        }

        public BlockState m_5573_(BlockPlaceContext ctx) {
            Direction front = ctx.m_8125_().m_122424_();
            if (this.type == ScreenType.TELAO && !TelaoParte.cabe(ctx, front)) {
                return null;
            }
            return this.withWater((BlockState)this.m_49966_().m_61124_((Property)this.facingProperty(), (Comparable)front), ctx);
        }
    }
}

