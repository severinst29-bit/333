package com.cooltrees;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = CoolTrees.MODID, name = "Cool Trees", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = CoolTrees.MODID)
public class CoolTrees {
    public static final String MODID = "cooltrees";
    private static final String[] NAMES = {"spruce", "christmas", "snowy", "sakura", "autumn", "willow", "palm"};
    private static final Item[] ITEMS = new Item[NAMES.length];

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(ITEMS[0]);
        }
    };

    private static final Block PINE = new BlockPine("pine");
    private static final Block FIR = new BlockPine("fir");
    private static Item firItem;
    private static Item pineItem;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide().isClient()) initObj();
    }

    @SideOnly(Side.CLIENT)
    private static void initObj() {
        OBJLoader.INSTANCE.addDomain(MODID);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(PINE);
        event.getRegistry().register(FIR);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (int i = 0; i < NAMES.length; i++) {
            ITEMS[i] = new ItemTree(NAMES[i]);
            event.getRegistry().register(ITEMS[i]);
        }
        pineItem = new ItemBlock(PINE).setRegistryName(PINE.getRegistryName());
        event.getRegistry().register(pineItem);
        firItem = new ItemBlock(FIR).setRegistryName(FIR.getRegistryName());
        event.getRegistry().register(firItem);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(pineItem, 0,
                new ModelResourceLocation(pineItem.getRegistryName(), "inventory"));
        ModelLoader.setCustomModelResourceLocation(firItem, 0,
                new ModelResourceLocation(firItem.getRegistryName(), "inventory"));
        for (Item item : ITEMS) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }
}
