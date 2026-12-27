package com.cooltrees;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlockPine extends Block {
    private static final AxisAlignedBB TRUNK = new AxisAlignedBB(0.25, 0, 0.25, 0.75, 1, 0.75);

    private static final AxisAlignedBB BIG_TRUNK = new AxisAlignedBB(-0.35, 0, -0.35, 1.35, 1, 1.35);

    public BlockPine(String name) {
        super(Material.WOOD);
        setRegistryName(CoolTrees.MODID, name);
        setUnlocalizedName(CoolTrees.MODID + "." + name);
        setCreativeTab(CoolTrees.TAB);
        setHardness(2.0F);
        setSoundType(SoundType.WOOD);
        setLightOpacity(0);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT; }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return "cooltrees.fir".equals(getUnlocalizedName().substring(5)) ? BIG_TRUNK : TRUNK; }
}
