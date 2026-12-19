package art.arcane.auramatlas;

import art.arcane.auram.map.SurfaceMapNetwork;
import art.arcane.auram.waystone.DestinationMapNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(AuramAtlas.MOD_ID)
public final class AuramAtlas {
    public static final String MOD_ID = "auramatlas";

    public AuramAtlas() {
        SurfaceMapNetwork.register();
        DestinationMapNetwork.register();
    }
}
