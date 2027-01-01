/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.Rotation
 *  net.minecraft.world.level.block.entity.BlockEntity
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
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.block.TelaoParte;
import dev.cinebloco.client.render.Quebra;
import dev.cinebloco.screen.ScreenSettings;
import dev.cinebloco.screen.ScreenType;
import dev.cinebloco.screen.TvTamanho;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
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

public class TvParte
extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.f_61374_;
    public static final IntegerProperty LADO = TelaoParte.LADO;
    public static final BooleanProperty CIMA = TelaoParte.CIMA;

    public TvParte(BlockBehaviour.Properties props) {
        super(props);
        this.m_49959_((BlockState)((BlockState)((BlockState)((BlockState)this.f_49792_.m_61090_()).m_61124_((Property)FACING, (Comparable)Direction.NORTH)).m_61124_((Property)LADO, (Comparable)Integer.valueOf(0))).m_61124_((Property)CIMA, (Comparable)Boolean.valueOf(false)));
    }

    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(new Property[]{FACING, LADO, CIMA});
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static boolean dono(BlockState meio, Direction facing) {
        Block block = meio.m_60734_();
        if (!(block instanceof ScreenBlock)) return false;
        ScreenBlock sb = (ScreenBlock)block;
        if (sb.type != ScreenType.TV) return false;
        if (!meio.m_61138_((Property)BlockStateProperties.f_61374_)) return false;
        if (meio.m_61143_((Property)BlockStateProperties.f_61374_) != facing) return false;
        return true;
    }

    private static BlockState estado(Direction facing, int lado, boolean cima) {
        return (BlockState)((BlockState)((BlockState)((Block)CBRegistry.TV_PARTE.get()).m_49966_().m_61124_((Property)FACING, (Comparable)facing)).m_61124_((Property)LADO, (Comparable)Integer.valueOf(lado))).m_61124_((Property)CIMA, (Comparable)Boolean.valueOf(cima));
    }

    private static boolean nosso(BlockState s, BlockPos q, BlockPos meio) {
        return s.m_60713_((Block)CBRegistry.TV_PARTE.get()) && TelaoParte.principal(q, s).equals((Object)meio);
    }

    public static float escala(BlockGetter level, BlockPos meio) {
        ScreenBlockEntity be;
        BlockEntity blockEntity = level.m_7702_(meio);
        return blockEntity instanceof ScreenBlockEntity && (be = (ScreenBlockEntity)blockEntity).type() == ScreenType.TV ? be.settings().width : 1.0f;
    }

    public static List<BlockPos> bloqueios(BlockGetter level, BlockPos meio, Direction facing, float k) {
        ArrayList<BlockPos> out = new ArrayList<BlockPos>();
        for (int[] p : TelaoParte.PEDACOS) {
            Level l;
            boolean dentro;
            boolean cima;
            boolean bl = cima = p[1] == 1;
            if (!TvTamanho.ocupa(k, p[0], cima)) continue;
            BlockPos q = TelaoParte.pos(meio, facing, p[0], cima);
            BlockState s = level.m_8055_(q);
            boolean bl2 = dentro = !(level instanceof Level) || (l = (Level)level).m_46739_(q);
            if (dentro && (TvParte.nosso(s, q, meio) || s.m_247087_())) continue;
            out.add(q);
        }
        return out;
    }

    public static boolean cabe(BlockGetter level, BlockPos meio, Direction facing, float k) {
        return TvParte.bloqueios(level, meio, facing, k).isEmpty();
    }

    public static float maiorQueCabe(BlockGetter level, BlockPos meio, Direction facing, float k) {
        for (int i = TvTamanho.passo(k); i >= 0; --i) {
            float e = TvTamanho.escala(TvTamanho.POLEGADAS[i]);
            if (!TvParte.cabe(level, meio, facing, e)) continue;
            return e;
        }
        return TvTamanho.escala(TvTamanho.POLEGADAS[0]);
    }

    public static void ajustar(Level level, BlockPos meio, Direction facing, float k) {
        for (int[] p : TelaoParte.PEDACOS) {
            boolean cima = p[1] == 1;
            BlockPos q = TelaoParte.pos(meio, facing, p[0], cima);
            BlockState s = level.m_8055_(q);
            boolean tem = TvParte.nosso(s, q, meio);
            if (TvTamanho.ocupa(k, p[0], cima)) {
                if (tem || !level.m_46739_(q) || !s.m_247087_()) continue;
                level.m_7731_(q, TvParte.estado(facing, p[0], cima), 3);
                continue;
            }
            if (!tem) continue;
            level.m_7731_(q, Blocks.f_50016_.m_49966_(), 3);
        }
    }

    public static void tirar(Level level, BlockPos meio, Direction facing) {
        TvParte.ajustar(level, meio, facing, 0.0f);
    }

    public static boolean conferir(Level level, BlockPos meio, Direction facing, ScreenSettings s) {
        boolean mudou;
        float k = TvParte.maiorQueCabe((BlockGetter)level, meio, facing, s.width);
        boolean bl = mudou = Math.abs(k - s.width) > 1.0E-4f;
        if (mudou) {
            s.width = s.height = k;
        }
        TvParte.ajustar(level, meio, facing, k);
        return mudou;
    }

    public RenderShape m_7514_(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        BlockPos m = TelaoParte.principal(pos, state);
        if (!TvParte.dono(level.m_8055_(m), (Direction)state.m_61143_((Property)FACING))) {
            return Shapes.m_83040_();
        }
        return TvTamanho.forma((Direction)state.m_61143_((Property)FACING), TvParte.escala(level, m), (Integer)state.m_61143_((Property)LADO), (Boolean)state.m_61143_((Property)CIMA));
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
        if (!TvParte.dono(ms, (Direction)state.m_61143_((Property)FACING))) {
            return InteractionResult.PASS;
        }
        return ms.m_60664_(level, player, hand, hit.m_82430_(m));
    }

    public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
        consumer.accept(Quebra.EXTENSOES);
    }

    public void m_5707_(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos m;
        if (!level.f_46443_ && TvParte.dono(level.m_8055_(m = TelaoParte.principal(pos, state)), (Direction)state.m_61143_((Property)FACING))) {
            level.m_46953_(m, !player.m_7500_(), (Entity)player);
        }
        super.m_5707_(level, pos, state, player);
    }

    public BlockState m_7417_(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return TvParte.dono(level.m_8055_(TelaoParte.principal(pos, state)), (Direction)state.m_61143_((Property)FACING)) ? state : Blocks.f_50016_.m_49966_();
    }

    public ItemStack m_7397_(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack((ItemLike)CBRegistry.block(ScreenType.TV));
    }

    public BlockState m_6843_(BlockState state, Rotation rotation) {
        return (BlockState)state.m_61124_((Property)FACING, (Comparable)rotation.m_55954_((Direction)state.m_61143_((Property)FACING)));
    }
}

