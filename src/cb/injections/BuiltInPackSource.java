package cb.injections;

import cb.ModJarPackResources;
import io.github.freehij.loader.annotation.AdvancedAt;
import io.github.freehij.loader.annotation.EditClass;
import io.github.freehij.loader.annotation.Inject;
import io.github.freehij.loader.constant.At;
import io.github.freehij.loader.util.InjectionHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

@SuppressWarnings("unchecked")
@EditClass("net/minecraft/server/packs/repository/BuiltInPackSource")
public class BuiltInPackSource {
    @Inject(method = "loadPacks", at = At.NONE,
            advancedAt = @AdvancedAt(at = AdvancedAt.At.INVOKE,
                    optional = "net/minecraft/server/packs/repository/BuiltInPackSource;listBundledPacks"))
    public static void loadPacks(InjectionHelper helper) {
        Consumer<Pack> consumer = (Consumer<Pack>) helper.getArgs()[0];
        registerPack(consumer, "customblock", "Custom Block Resources", PackType.CLIENT_RESOURCES);
        registerPack(consumer, "customblock_data", "Custom Block Data", PackType.SERVER_DATA);
    }

    private static void registerPack(Consumer<Pack> consumer, String id, String displayName, PackType type) {
        PackLocationInfo location = new PackLocationInfo(
                id,
                Component.literal(displayName),
                PackSource.BUILT_IN,
                Optional.empty()
        );

        ModJarPackResources resources = new ModJarPackResources(location);

        Pack pack = Pack.readMetaAndCreate(
                location,
                new Pack.ResourcesSupplier() {
                    @Override
                    public PackMetadataResources openMetadata(PackLocationInfo location) {
                        return resources;
                    }

                    @Override
                    public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata metadata) {
                        return Stream.of(resources);
                    }
                },
                type,
                new PackSelectionConfig(true, Pack.Position.TOP, false)
        );

        if (pack != null) consumer.accept(pack);
    }
}