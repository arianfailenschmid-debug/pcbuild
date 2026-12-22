package com.pcbuild;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(PcBuild.ID)
public class PcBuild {
    public static final String ID = "pcbuild";
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    static final DeferredBlock<PcCaseBlock> CASE = BLOCKS.registerBlock("pc_case", PcCaseBlock::new,
            BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(s -> s.getValue(PcCaseBlock.ON) ? 9 : 0));

    static final DeferredBlock<DeskBlock> MONITOR = BLOCKS.registerBlock("monitor", DeskBlock::new,
            BlockBehaviour.Properties.of().strength(1f).sound(SoundType.METAL).noOcclusion());
    static final DeferredBlock<DeskBlock> KEYBOARD = BLOCKS.registerBlock("keyboard", DeskBlock::new,
            BlockBehaviour.Properties.of().strength(1f).sound(SoundType.METAL).noOcclusion());
    static final DeferredBlock<DeskBlock> MOUSE = BLOCKS.registerBlock("mouse", DeskBlock::new,
            BlockBehaviour.Properties.of().strength(1f).sound(SoundType.METAL).noOcclusion());

    static final List<DeferredItem<Item>> PARTS = new ArrayList<>();

    static {
        ITEMS.registerSimpleBlockItem(CASE);
        ITEMS.registerSimpleBlockItem(MONITOR);
        ITEMS.registerSimpleBlockItem(KEYBOARD);
        ITEMS.registerSimpleBlockItem(MOUSE);
        // same order as PcCaseBlock.PARTS
        for (String name : new String[] {"motherboard", "cpu", "cooler", "ram", "ssd", "gpu", "psu", "panel"}) {
            PARTS.add(ITEMS.registerSimpleItem(name));
        }
        TABS.register("tab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.pcbuild"))
                .icon(() -> CASE.get().asItem().getDefaultInstance())
                .displayItems((params, out) -> {
                    out.accept(CASE.get());
                    out.accept(MONITOR.get());
                    out.accept(KEYBOARD.get());
                    out.accept(MOUSE.get());
                    PARTS.forEach(p -> out.accept(p.get()));
                }).build());
    }

    public PcBuild(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
