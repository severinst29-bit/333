package com.cooltrees;

import java.util.Random;

import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Trees {

    public static void build(String type, World w, BlockPos p) {
        Random r = w.rand;
        switch (type) {
            case "spruce":    spruce(w, p, r, false, false); break;
            case "christmas": spruce(w, p, r, true, false); break;
            case "snowy":     spruce(w, p, r, false, true); break;
            case "sakura":    round(w, p, r, log(BlockPlanks.EnumType.DARK_OAK),
                                    wool(EnumDyeColor.PINK), wool(EnumDyeColor.WHITE)); break;
            case "autumn":    round(w, p, r, log(BlockPlanks.EnumType.OAK),
                                    wool(EnumDyeColor.ORANGE), wool(EnumDyeColor.RED)); break;
            case "willow":    willow(w, p, r); break;
            case "palm":      palm(w, p); break;
            default: break;
        }
    }

    // Ель с ярусами, как на картинке
    private static void spruce(World w, BlockPos p, Random r, boolean lights, boolean snow) {
        IBlockState leaf = leaves(BlockPlanks.EnumType.SPRUCE);
        int[] radius = {4, 4, 3, 4, 3, 3, 2, 2, 2, 1, 2, 1, 1};
        EnumDyeColor[] colors = {EnumDyeColor.RED, EnumDyeColor.YELLOW, EnumDyeColor.LIGHT_BLUE};

        for (int i = 0; i < radius.length; i++) {
            int rad = radius[i];
            for (int x = -rad; x <= rad; x++) {
                for (int z = -rad; z <= rad; z++) {
                    int d = Math.abs(x) + Math.abs(z);
                    if (d > rad + rad / 2) continue;                      // срезаем углы
                    boolean edge = Math.max(Math.abs(x), Math.abs(z)) == rad || d == rad + rad / 2;
                    if (edge && r.nextInt(5) == 0) continue;              // неровные края
                    BlockPos at = p.add(x, i + 1, z);
                    IBlockState state = leaf;
                    if (lights && edge && r.nextInt(6) == 0) {
                        state = r.nextBoolean() ? Blocks.GLOWSTONE.getDefaultState()
                                                : wool(colors[r.nextInt(colors.length)]);
                    }
                    set(w, at, state);
                    if (snow && edge && w.isAirBlock(at.up())) {
                        set(w, at.up(), Blocks.SNOW_LAYER.getDefaultState());
                    }
                }
            }
        }
        for (int y = 0; y < 12; y++) trunk(w, p.up(y), log(BlockPlanks.EnumType.SPRUCE));
        set(w, p.up(14), leaf);
        set(w, p.up(15), lights ? Blocks.GLOWSTONE.getDefaultState() : leaf);
    }

    // Пышная крона из нескольких шаров: сакура и осеннее дерево
    private static void round(World w, BlockPos p, Random r, IBlockState wood, IBlockState a, IBlockState b) {
        ball(w, p.up(8), 4, r, a, b);
        for (EnumFacing f : EnumFacing.HORIZONTALS) {
            BlockPos end = p.up(6).offset(f, 3);
            ball(w, end, 2, r, a, b);
            for (int i = 1; i <= 3; i++) {
                trunk(w, p.up(3 + i).offset(f, i),
                      wood.withProperty(BlockLog.LOG_AXIS, BlockLog.EnumAxis.fromFacingAxis(f.getAxis())));
            }
        }
        for (int y = 0; y < 9; y++) trunk(w, p.up(y), wood);
    }

    private static void willow(World w, BlockPos p, Random r) {
        IBlockState leaf = leaves(BlockPlanks.EnumType.OAK);
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int d = x * x + z * z;
                if (d > 28) continue;
                int top = d < 8 ? 10 : d < 18 ? 9 : 8;
                for (int y = 7; y <= top; y++) set(w, p.add(x, y, z), leaf);
                if (d > 12 && r.nextInt(2) == 0) {                        // свисающие ветки
                    int len = 2 + r.nextInt(4);
                    for (int y = 1; y <= len; y++) set(w, p.add(x, 7 - y, z), leaf);
                }
            }
        }
        for (int y = 0; y < 9; y++) trunk(w, p.up(y), log(BlockPlanks.EnumType.OAK));
    }

    private static void palm(World w, BlockPos p) {
        IBlockState wood = Blocks.LOG.getDefaultState()
                .withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.JUNGLE);
        IBlockState leaf = leaves(BlockPlanks.EnumType.JUNGLE);
        BlockPos top = p;
        for (int y = 0; y < 10; y++) {
            top = p.add(y / 4, y, 0);                                     // изогнутый ствол
            trunk(w, top, wood);
            if (y % 4 == 0 && y > 0) trunk(w, top.down(), wood);
        }
        set(w, top.up(), leaf);
        for (EnumFacing f : EnumFacing.HORIZONTALS) {
            for (int i = 1; i <= 5; i++) {
                int dy = i < 3 ? 1 : i < 5 ? 0 : -1;
                BlockPos at = top.offset(f, i).up(dy);
                set(w, at, leaf);
                if (i == 3 || i == 5) set(w, at.up(), leaf);
            }
            BlockPos diag = top.offset(f).offset(f.rotateY());
            set(w, diag, leaf);
            set(w, diag.offset(f).offset(f.rotateY()).down(), leaf);
        }
    }

    private static void ball(World w, BlockPos c, int rad, Random r, IBlockState a, IBlockState b) {
        for (int x = -rad; x <= rad; x++) {
            for (int y = -rad + 1; y <= rad - 1; y++) {
                for (int z = -rad; z <= rad; z++) {
                    if (x * x + y * y * 2 + z * z <= rad * rad + 1) {
                        set(w, c.add(x, y, z), r.nextInt(4) == 0 ? b : a);
                    }
                }
            }
        }
    }

    private static IBlockState log(BlockPlanks.EnumType t) {
        if (t == BlockPlanks.EnumType.DARK_OAK) {
            return Blocks.LOG2.getDefaultState().withProperty(BlockNewLog.VARIANT, t);
        }
        return Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, t);
    }

    private static IBlockState leaves(BlockPlanks.EnumType t) {
        return Blocks.LEAVES.getDefaultState()
                .withProperty(BlockOldLeaf.VARIANT, t)
                .withProperty(BlockLeaves.DECAYABLE, false)
                .withProperty(BlockLeaves.CHECK_DECAY, false);
    }

    private static IBlockState wool(EnumDyeColor c) {
        return Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, c);
    }

    // Крона ставится только в свободное место, чтобы не ломать постройки
    private static void set(World w, BlockPos p, IBlockState s) {
        Material m = w.getBlockState(p).getMaterial();
        if (w.isAirBlock(p) || m == Material.PLANTS || m == Material.VINE || m == Material.SNOW) {
            w.setBlockState(p, s, 2);
        }
    }

    // Ствол может заменить свою же крону
    private static void trunk(World w, BlockPos p, IBlockState s) {
        Material m = w.getBlockState(p).getMaterial();
        if (m == Material.LEAVES || m == Material.CLOTH) w.setBlockState(p, s, 2);
        else set(w, p, s);
    }
}
