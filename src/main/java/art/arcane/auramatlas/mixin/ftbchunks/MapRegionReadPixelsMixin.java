package art.arcane.auramatlas.mixin.ftbchunks;

import art.arcane.auramatlas.client.RegionPixels;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ftb.mods.ftbchunks.client.map.MapRegionData;
import java.awt.image.BufferedImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MapRegionData.class, remap = false)
abstract class MapRegionReadPixelsMixin {
    @ModifyExpressionValue(method = "read()V", at = @At(value = "INVOKE",
            target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"), require = 0)
    private BufferedImage auram$readPackedPixels(BufferedImage image) {
        return RegionPixels.view(image);
    }
}
