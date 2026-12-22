package art.arcane.auramatlas.mixin;

import net.minecraftforge.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public final class AtlasMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.equals("art.arcane.auramatlas.mixin.ftbchunks.MapRegionReadPixelsMixin")) {
            return FMLLoader.getLoadingModList().getMods().stream()
                    .anyMatch(mod -> mod.getModId().equals("ftbchunks") && mod.getVersion().toString().equals("2001.3.6"));
        }
        String optionalTarget = optionalTarget(mixinClassName);
        if (optionalTarget == null) return true;
        try {
            var provider = MixinService.getService().getBytecodeProvider();
            if (isWaystoneBridge(mixinClassName) && !optionalTarget.equals(targetClassName)) {
                provider.getClassNode(targetClassName);
            }
            provider.getClassNode(optionalTarget);
            return true;
        } catch (ClassNotFoundException missing) {
            return false;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read " + optionalTarget, failure);
        }
    }

    private static boolean isWaystoneBridge(String mixinClassName) {
        return mixinClassName.startsWith("art.arcane.auramatlas.mixin.waystones.")
                || mixinClassName.startsWith("art.arcane.auramatlas.mixin.ftbessentials.Waystone")
                || mixinClassName.equals("art.arcane.auramatlas.mixin.ftbchunks.WaystoneMapIconsMixin");
    }

    private static String optionalTarget(String mixinClassName) {
        if (mixinClassName.startsWith("art.arcane.auramatlas.mixin.journeymap.")) {
            return "journeymap.client.JourneymapClient";
        }
        if (mixinClassName.equals("art.arcane.auramatlas.mixin.ftbchunks.RestrictedClaimMixin")) {
            return "dev.ftb.mods.ftbchunks.data.ChunkTeamDataImpl";
        }
        if (mixinClassName.startsWith("art.arcane.auramatlas.mixin.ftbchunks.")) {
            return "dev.ftb.mods.ftbchunks.client.FTBChunksClient";
        }
        if (mixinClassName.startsWith("art.arcane.auramatlas.mixin.waystones.")) {
            return "dev.ftb.mods.ftbessentials.util.SavedTeleportManager";
        }
        if (mixinClassName.startsWith("art.arcane.auramatlas.mixin.ftbessentials.Waystone")) {
            return "net.blay09.mods.waystones.core.WaystoneManager";
        }
        return switch (mixinClassName) {
            case "art.arcane.auramatlas.mixin.ftbessentials.HomeManagerAccess" ->
                    "dev.ftb.mods.ftbessentials.util.SavedTeleportManager$HomeManager";
            case "art.arcane.auramatlas.mixin.ftbessentials.SavedTeleportManagerAccess",
                    "art.arcane.auramatlas.mixin.ftbessentials.SavedTeleportManagerSyncMixin" ->
                    "dev.ftb.mods.ftbessentials.util.SavedTeleportManager";
            case "art.arcane.auramatlas.mixin.ftbessentials.RtpBiomeWaitMixin" -> "dev.ftb.mods.ftbessentials.command.TeleportCommands";
            default -> null;
        };
    }

    @Override public void onLoad(String mixinPackage) { }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) { }
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) { }
}
