package com.pcbuild;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class PcCaseBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<PcCaseBlock> CODEC = simpleCodec(PcCaseBlock::new);
    static final BooleanProperty ON = BooleanProperty.create("on");
    static final String[] NAMES = {"Motherboard", "CPU", "Cooler", "RAM", "SSD", "Graphics card", "Power supply", "Side panel"};
    static final BooleanProperty[] PARTS = {
        BooleanProperty.create("motherboard"), BooleanProperty.create("cpu"), BooleanProperty.create("cooler"),
        BooleanProperty.create("ram"), BooleanProperty.create("ssd"), BooleanProperty.create("gpu"),
        BooleanProperty.create("psu"), BooleanProperty.create("panel")
    };
    private static final int PANEL = 7;
    // removal order: panel first, motherboard after everything mounted on it
    private static final int[] REMOVE = {7, 5, 4, 3, 2, 1, 0, 6};

    public PcCaseBlock(Properties props) {
        super(props);
        BlockState s = stateDefinition.any().setValue(ON, false);
        for (BooleanProperty p : PARTS) s = s.setValue(p, false);
        registerDefaultState(s);
    }

    @Override
    protected MapCodec<PcCaseBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ON);
        builder.add(PARTS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        for (int i = 0; i < PARTS.length; i++) {
            if (!stack.is(PcBuild.PARTS.get(i).get())) continue;
            if (!level.isClientSide) {
                String problem = null;
                if (state.getValue(PARTS[i])) problem = NAMES[i] + " is already installed";
                else if (i != PANEL && state.getValue(PARTS[PANEL])) problem = "Take off the side panel first";
                else if (i >= 1 && i <= 5 && !state.getValue(PARTS[0])) problem = "Install the motherboard first";
                else if (i == 2 && !state.getValue(PARTS[1])) problem = "Install the CPU first";

                if (problem != null) {
                    say(player, problem);
                } else {
                    level.setBlock(pos, state.setValue(PARTS[i], true), 3);
                    stack.consume(1, player);
                    level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 1f, 1.4f);
                    say(player, NAMES[i] + " installed");
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) {
            for (int i : REMOVE) {
                if (!state.getValue(PARTS[i])) continue;
                level.setBlock(pos, state.setValue(PARTS[i], false).setValue(ON, false), 3);
                popResource(level, pos, new ItemStack(PcBuild.PARTS.get(i).get()));
                say(player, NAMES[i] + " removed");
                break;
            }
            return InteractionResult.CONSUME;
        }
        // the side panel is optional for booting
        for (int i = 0; i < PANEL; i++) {
            if (!state.getValue(PARTS[i])) {
                say(player, "Missing: " + NAMES[i]);
                return InteractionResult.CONSUME;
            }
        }
        boolean on = !state.getValue(ON);
        level.setBlock(pos, state.setValue(ON, on), 3);
        level.playSound(null, pos, on ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.6f, 1.6f);
        say(player, on ? "PC booting..." : "PC shut down");
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock())) {
            for (int i = 0; i < PARTS.length; i++) {
                if (state.getValue(PARTS[i])) popResource(level, pos, new ItemStack(PcBuild.PARTS.get(i).get()));
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    private static void say(Player player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }
}
