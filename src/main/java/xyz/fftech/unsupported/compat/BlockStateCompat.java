package xyz.fftech.unsupported.compat;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;

/**
 * "Does this block state stop movement?" across Minecraft 26.1 to 26.4.
 *
 * 26.3 removed BlockState.blocksMotion() and replaced it with the #minecraft:blocks_motion
 * block tag (BlockTags.BLOCKS_MOTION). The tag is looked up first; older versions fall back
 * to calling blocksMotion() through a cached MethodHandle.
 */
public final class BlockStateCompat {
    private static final TagKey<Block> BLOCKS_MOTION_TAG = findBlocksMotionTag();
    private static final MethodHandle BLOCKS_MOTION_METHOD = BLOCKS_MOTION_TAG == null ? findBlocksMotionMethod() : null;

    private BlockStateCompat() {
    }

    public static boolean blocksMotion(BlockState state) {
        if (BLOCKS_MOTION_TAG != null) {
            return state.is(BLOCKS_MOTION_TAG);
        }
        try {
            return (boolean) BLOCKS_MOTION_METHOD.invokeExact(state);
        } catch (Throwable t) {
            throw new IllegalStateException("BlockState.blocksMotion() failed", t);
        }
    }

    @VersionGated("26.3+: BlockTags.BLOCKS_MOTION")
    @SuppressWarnings("unchecked")
    private static TagKey<Block> findBlocksMotionTag() {
        try {
            Field field = BlockTags.class.getField("BLOCKS_MOTION");
            return (TagKey<Block>) field.get(null);
        } catch (NoSuchFieldException e) {
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read BlockTags.BLOCKS_MOTION", e);
        }
    }

    @VersionGated("26.1 to 26.2: BlockState.blocksMotion()")
    private static MethodHandle findBlocksMotionMethod() {
        try {
            return MethodHandles.publicLookup().findVirtual(BlockState.class, "blocksMotion", MethodType.methodType(boolean.class));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Neither BlockTags.BLOCKS_MOTION nor BlockState.blocksMotion() exists", e);
        }
    }
}
