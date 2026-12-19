package art.arcane.auram.map;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class AtlasConfig {
    private static AtlasConfig server;

    public static void define(ForgeConfigSpec.Builder builder) {
        server = new AtlasConfig(builder);
    }

    static AtlasConfig server() {
        return server;
    }

    final ForgeConfigSpec.ConfigValue<List<? extends String>> blockedMapDimensions;
    final ForgeConfigSpec.BooleanValue surfaceMapEnabled;
    final ForgeConfigSpec.IntValue nearbyTilesPerSecond;
    final ForgeConfigSpec.DoubleValue backgroundTilesPerSecond;

    private AtlasConfig(ForgeConfigSpec.Builder builder) {
        builder.push("dimensionMaps");
        blockedMapDimensions = builder
                .comment("Dimensions where maps, new FTB Chunks claims and distant terrain generation are disabled.",
                        "Use namespace:path for one dimension or namespace:* for all its dimensions.",
                        "An empty list disables the Auram dimension restrictions.")
                .defineListAllowEmpty("blockedDimensions", DimensionMapPolicy.DEFAULT_BLOCKED, DimensionMapPolicy::validRule);
        builder.pop();

        builder.push("surfaceMap");
        surfaceMapEnabled = builder.comment("Build and serve shared surface map tiles.")
                .define("enabled", true);
        nearbyTilesPerSecond = builder.comment("Per-player tile uploads per second for the visible map.")
                .defineInRange("nearbyTilesPerSecond", 10, 1, 20);
        backgroundTilesPerSecond = builder.comment("Per-player tile uploads per second outside the visible map.")
                .defineInRange("backgroundTilesPerSecond", 1.0, 0.05, 20.0);
        builder.pop();
    }
}
