package com.pcbuild;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DeskBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<DeskBlock> CODEC = simpleCodec(DeskBlock::new);

    public DeskBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any());
    }

    @Override
    protected MapCodec<DeskBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.is(PcBuild.MONITOR.get()) ? Block.box(0, 0, 0, 16, 14, 16) : Block.box(1, 0, 1, 15, 2, 15);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.is(PcBuild.MONITOR.get())) return InteractionResult.PASS;
        if (!level.isClientSide) return InteractionResult.CONSUME;
        boolean pc = false, keyboard = false, mouse = false;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 2, 3))) {
            BlockState s = level.getBlockState(p);
            if (s.is(PcBuild.CASE.get()) && s.getValue(PcCaseBlock.ON)) pc = true;
            if (s.is(PcBuild.KEYBOARD.get())) keyboard = true;
            if (s.is(PcBuild.MOUSE.get())) mouse = true;
        }
        String missing = !pc ? "No signal: turn on a PC nearby" : !keyboard ? "Place a keyboard nearby" : !mouse ? "Place a mouse nearby" : null;
        if (missing != null) player.displayClientMessage(Component.literal(missing), true);
        else DesktopScreen.open();
        return InteractionResult.SUCCESS;
    }
}
