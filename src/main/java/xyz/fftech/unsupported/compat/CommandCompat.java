package xyz.fftech.unsupported.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Command building blocks that changed between Minecraft 26.1 and 26.4.
 *
 * 26.4 moved Commands.LEVEL_GAMEMASTERS away and turned BlockStateArgument.block(CommandBuildContext)
 * and BlockPosArgument.blockPos() into argument factories returning a plain ArgumentType.
 * Each lookup tries the 26.4 shape first and falls back to the 26.1 to 26.3 shape.
 */
public final class CommandCompat {
    /** Same check as Commands.LEVEL_GAMEMASTERS on every supported version. */
    public static final PermissionCheck GAMEMASTERS = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    private static final MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();
    private static final MethodHandle BLOCK_ARGUMENT = findBlockArgument();
    private static final MethodHandle BLOCK_POS_ARGUMENT = findBlockPosArgument();

    private CommandCompat() {
    }

    /** A block state argument; buildContext is only used before 26.4. */
    @SuppressWarnings("unchecked")
    public static ArgumentType<BlockInput> blockArgument(CommandBuildContext buildContext) {
        try {
            Object argument = BLOCK_ARGUMENT.type().parameterCount() == 0
                ? BLOCK_ARGUMENT.invoke()
                : BLOCK_ARGUMENT.invoke(buildContext);
            return (ArgumentType<BlockInput>) argument;
        } catch (Throwable t) {
            throw new IllegalStateException("Cannot create a block state argument", t);
        }
    }

    @SuppressWarnings("unchecked")
    public static ArgumentType<Coordinates> blockPosArgument() {
        try {
            return (ArgumentType<Coordinates>) BLOCK_POS_ARGUMENT.invoke();
        } catch (Throwable t) {
            throw new IllegalStateException("Cannot create a block position argument", t);
        }
    }

    @VersionGated("26.4: BlockStateArgument.block(); 26.1 to 26.3: BlockStateArgument.block(CommandBuildContext)")
    private static MethodHandle findBlockArgument() {
        try {
            return LOOKUP.findStatic(BlockStateArgument.class, "block", MethodType.methodType(ArgumentType.class));
        } catch (ReflectiveOperationException newest) {
            try {
                return LOOKUP.findStatic(BlockStateArgument.class, "block",
                    MethodType.methodType(BlockStateArgument.class, CommandBuildContext.class));
            } catch (ReflectiveOperationException older) {
                older.addSuppressed(newest);
                throw new IllegalStateException("No known BlockStateArgument.block factory", older);
            }
        }
    }

    @VersionGated("26.4: BlockPosArgument.blockPos() returns ArgumentType; 26.1 to 26.3: returns BlockPosArgument")
    private static MethodHandle findBlockPosArgument() {
        try {
            return LOOKUP.findStatic(BlockPosArgument.class, "blockPos", MethodType.methodType(ArgumentType.class));
        } catch (ReflectiveOperationException newest) {
            try {
                return LOOKUP.findStatic(BlockPosArgument.class, "blockPos", MethodType.methodType(BlockPosArgument.class));
            } catch (ReflectiveOperationException older) {
                older.addSuppressed(newest);
                throw new IllegalStateException("No known BlockPosArgument.blockPos factory", older);
            }
        }
    }
}
