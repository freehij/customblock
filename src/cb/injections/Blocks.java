package cb.injections;

import io.github.freehij.loader.annotation.EditClass;
import io.github.freehij.loader.annotation.Inject;
import io.github.freehij.loader.util.InjectionHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

@EditClass("net/minecraft/world/level/block/Blocks")
public class Blocks {
    @Inject(method = "<clinit>")
    public static void clinit(InjectionHelper helper) {
        Identifier identifier = Identifier.fromNamespaceAndPath("customblock", "customblock");
        BlockItemId blockItemId = BlockItemId.create(identifier, identifier);
        Block block = (Block) helper.getReflector().invokeRaw("register", new Class[]{BlockItemId.class, BlockBehaviour.Properties.class},
                BlockItemId.create(identifier, identifier),
                BlockBehaviour.Properties.of().setId(blockItemId.block())
        ).get();
        Registry.register(
                BuiltInRegistries.ITEM,
                identifier,
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(blockItemId.item()))
        );
    }
}
