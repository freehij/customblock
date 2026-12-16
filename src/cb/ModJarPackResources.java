package cb;

import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.IoSupplier;

import java.io.InputStream;
import java.util.Map;
import java.util.Set;

public class ModJarPackResources implements PackResources {
    private static final String NAMESPACE = "customblock";
    private static final Set<String> NAMESPACES = Set.of(NAMESPACE);
    private static final String DESCRIPTION = "Custom Block resources";

    private static final Map<PackType, String[]> FILES = Map.of(
            PackType.CLIENT_RESOURCES, new String[]{
                    "blockstates/customblock.json",
                    "models/block/customblock.json",
                    "textures/block/customblock.png",
                    "items/customblock.json"
            },
            PackType.SERVER_DATA, new String[]{
                    "loot_table/blocks/customblock.json",
            }
    );

    private final PackLocationInfo location;
    private final ClassLoader loader = ModJarPackResources.class.getClassLoader();

    public ModJarPackResources(PackLocationInfo location) {
        this.location = location;
    }

    private IoSupplier<InputStream> open(String path) {
        if (loader.getResource(path) == null) return null;
        return () -> loader.getResourceAsStream(path);
    }

    @Override
    public IoSupplier<InputStream> getRootResource(String... pathSegments) {
        return open(String.join("/", pathSegments));
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType type, Identifier id) {
        return open(type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath());
    }

    @Override
    public void listResources(PackType type, String namespace, String path, ResourceOutput visitor) {
        if (!NAMESPACE.equals(namespace)) return;

        String[] files = FILES.get(type);
        if (files == null) return;

        for (String file : files) {
            if (!file.startsWith(path)) continue;

            Identifier id = Identifier.tryBuild(namespace, file);
            if (id == null) continue;

            IoSupplier<InputStream> supplier = open(type.getDirectory() + "/" + namespace + "/" + file);
            if (supplier != null) visitor.accept(id, supplier);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        // Namespace is claimed only for types that actually ship files.
        return FILES.containsKey(type) ? NAMESPACES : Set.of();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getMetadataSection(MetadataSectionType<T> metaReader) {
        if (metaReader == PackMetadataSection.CLIENT_TYPE
                || metaReader == PackMetadataSection.SERVER_TYPE
                || metaReader == PackMetadataSection.FALLBACK_TYPE) {
            return (T) new PackMetadataSection(
                    Component.literal(DESCRIPTION),
                    PackFormat.of(SharedConstants.RESOURCE_PACK_FORMAT_MAJOR).minorRange()
            );
        }
        return null;
    }

    @Override
    public PackLocationInfo location() {
        return location;
    }

    @Override
    public void close() {}
}