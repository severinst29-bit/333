package com.cooltrees;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemTree extends Item {
    private final String type;

    public ItemTree(String type) {
        this.type = type;
        setRegistryName(CoolTrees.MODID, "tree_" + type);
        setUnlocalizedName(CoolTrees.MODID + ".tree_" + type);
        setCreativeTab(CoolTrees.TAB);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing side, float hitX, float hitY, float hitZ) {
        BlockPos base = pos.offset(side);
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(base, side, stack)) return EnumActionResult.FAIL;
        if (!world.isRemote) {
            Trees.build(type, world, base);
            if (!player.capabilities.isCreativeMode) stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }
}
