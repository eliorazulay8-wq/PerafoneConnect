/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Plane
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.Rotation
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.BooleanProperty
 *  net.minecraft.world.level.block.state.properties.DirectionProperty
 *  net.minecraft.world.level.block.state.properties.IntegerProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  net.minecraftforge.client.extensions.common.IClientBlockExtensions
 */
package dev.cinebloco.block;

import dev.cinebloco.CBRegistry;
import dev.cinebloco.block.ScreenBlock;
import dev.cinebloco.client.render.Quebra;
import dev.cinebloco.screen.ScreenType;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;

public class TelaoParte
extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.f_61374_;
    public static final IntegerProperty LADO = IntegerProperty.m_61631_((String)"lado", (int)0, (int)2);
    public static final BooleanProperty CIMA = BooleanProperty.m_61465_((String)"cima");
    public static final int[][] PEDACOS = new int[][]{{0, 0}, {2, 0}, {0, 1}, {1, 1}, {2, 1}};
    private static final Map<Direction, VoxelShape[]> FORMAS = new EnumMap<Direction, VoxelShape[]>(Direction.class);

    public TelaoParte(BlockBehaviour.Properties props) {
        super(props);
        this.m_49959_((BlockState)((BlockState)((BlockState)((BlockState)this.f_49792_.m_61090_()).m_61124_((Property)FACING, (Comparable)Direction.NORTH)).m_61124_((Property)LADO, (Comparable)Integer.valueOf(0))).m_61124_((Property)CIMA, (Comparable)Boolean.valueOf(false)));
    }

    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(new Property[]{FACING, LADO, CIMA});
    }

    private static VoxelShape painel(Direction f, float y0, float y1) {
        return switch (f) {
            case Direction.SOUTH -> Block.m_49796_((double)0.0, (double)y0, (double)0.0, (double)16.0, (double)y1, (double)1.0);
            case Direction.EAST -> Block.m_49796_((double)0.0, (double)y0, (double)0.0, (double)1.0, (double)y1, (double)16.0);
            case Direction.WEST -> Block.m_49796_((double)15.0, (double)y0, (double)0.0, (double)16.0, (double)y1, (double)16.0);
            default -> Block.m_49796_((double)0.0, (double)y0, (double)15.0, (double)16.0, (double)y1, (double)16.0);
        };
    }

    public static BlockPos pos(BlockPos meio, Direction facing, int lado, boolean cima) {
        return meio.m_5484_(facing.m_122427_(), lado - 1).m_6630_(cima ? 1 : 0);
    }

    public static BlockPos principal(BlockPos pos, BlockState s) {
        return pos.m_5484_(((Direction)s.m_61143_((Property)FACING)).m_122427_(), 1 - (Integer)s.m_61143_((Property)LADO)).m_6625_((Boolean)s.m_61143_((Property)CIMA) != false ? 1 : 0);
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static boolean dono(BlockState meio, Direction facing) {
        Block block = meio.m_60734_();
        if (!(block instanceof ScreenBlock)) return false;
        ScreenBlock sb = (ScreenBlock)block;
        if (sb.type != ScreenType.TELAO) return false;
        if (!meio.m_61138_((Property)BlockStateProperties.f_61374_)) return false;
        if (meio.m_61143_((Property)BlockStateProperties.f_61374_) != facing) return false;
        return true;
    }

    private static BlockState estado(Direction facing, int lado, boolean cima) {
        return (BlockState)((BlockState)((BlockState)((Block)CBRegistry.TELAO_PARTE.get()).m_49966_().m_61124_((Property)FACING, (Comparable)facing)).m_61124_((Property)LADO, (Comparable)Integer.valueOf(lado))).m_61124_((Property)CIMA, (Comparable)Boolean.valueOf(cima));
    }

    public static boolean cabe(BlockPlaceContext ctx, Direction facing) {
        Level level = ctx.m_43725_();
        for (int[] p : PEDACOS) {
            BlockPos q = TelaoParte.pos(ctx.m_8083_(), facing, p[0], p[1] == 1);
            if (level.m_46739_(q) && level.m_8055_(q).m_60629_(ctx)) continue;
            return false;
        }
        return true;
    }

    public static void colocar(Level level, BlockPos meio, Direction facing) {
        for (int[] p : PEDACOS) {
            level.m_7731_(TelaoParte.pos(meio, facing, p[0], p[1] == 1), TelaoParte.estado(facing, p[0], p[1] == 1), 3);
        }
    }

    public static void completar(Level level, BlockPos meio, Direction facing) {
        for (int[] p : PEDACOS) {
            BlockPos q = TelaoParte.pos(meio, facing, p[0], p[1] == 1);
            BlockState s = level.m_8055_(q);
            if (s.m_60713_((Block)CBRegistry.TELAO_PARTE.get()) || !level.m_46739_(q) || !s.m_247087_()) continue;
            level.m_7731_(q, TelaoParte.estado(facing, p[0], p[1] == 1), 3);
        }
    }

    public static void tirar(Level level, BlockPos meio, Direction facing) {
        for (int[] p : PEDACOS) {
            BlockPos q = TelaoParte.pos(meio, facing, p[0], p[1] == 1);
            BlockState s = level.m_8055_(q);
            if (!s.m_60713_((Block)CBRegistry.TELAO_PARTE.get()) || !TelaoParte.principal(q, s).equals((Object)meio)) continue;
            level.m_7731_(q, Blocks.f_50016_.m_49966_(), 3);
        }
    }

    public RenderShape m_7514_(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return FORMAS.get(state.m_61143_((Property)FACING))[(Boolean)state.m_61143_((Property)CIMA) != false ? 1 : 0];
    }

    public VoxelShape m_5909_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.m_83040_();
    }

    public boolean m_7420_(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    public float m_7749_(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0f;
    }

    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos m = TelaoParte.principal(pos, state);
        BlockState ms = level.m_8055_(m);
        if (!TelaoParte.dono(ms, (Direction)state.m_61143_((Property)FACING))) {
            return InteractionResult.PASS;
        }
        return ms.m_60664_(level, player, hand, hit.m_82430_(m));
    }

    public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        consumer.accept(Quebra.EXTENSOES);
    }

    public void m_5707_(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos m;
        if (!level.f_46443_ && TelaoParte.dono(level.m_8055_(m = TelaoParte.principal(pos, state)), (Direction)state.m_61143_((Property)FACING))) {
            level.m_46953_(m, !player.m_7500_(), (Entity)player);
        }
        super.m_5707_(level, pos, state, player);
    }

    public BlockState m_7417_(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return TelaoParte.dono(level.m_8055_(TelaoParte.principal(pos, state)), (Direction)state.m_61143_((Property)FACING)) ? state : Blocks.f_50016_.m_49966_();
    }

    public ItemStack m_7397_(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack((ItemLike)CBRegistry.block(ScreenType.TELAO));
    }

    public BlockState m_6843_(BlockState state, Rotation rotation) {
        return (BlockState)state.m_61124_((Property)FACING, (Comparable)rotation.m_55954_((Direction)state.m_61143_((Property)FACING)));
    }

    static {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            FORMAS.put(d, new VoxelShape[]{TelaoParte.painel(d, 0.5f, 16.0f), TelaoParte.painel(d, 0.0f, 12.0f)});
        }
    }
}

