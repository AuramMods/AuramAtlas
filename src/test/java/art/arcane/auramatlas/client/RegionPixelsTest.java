package art.arcane.auramatlas.client;

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.awt.image.Raster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class RegionPixelsTest {
    @Test
    public void decodedRegionPixelsPreserveAllChannelsAndShareStorage() throws IOException {
        for (int type : new int[]{BufferedImage.TYPE_INT_RGB, BufferedImage.TYPE_INT_ARGB}) {
            var source = new BufferedImage(512, 512, type);
            var random = new Random(810);
            for (int row = 0; row < 512; row++) {
                for (int column = 0; column < 512; column++) source.setRGB(column, row, random.nextInt());
            }
            source.setRGB(511, 511, 0x00A1B2C3);
            var stream = new ByteArrayOutputStream();
            assertTrue(ImageIO.write(source, "png", stream));
            var decoded = ImageIO.read(new ByteArrayInputStream(stream.toByteArray()));
            var view = RegionPixels.view(decoded);
            assertNotSame(decoded, view);
            assertSame(decoded.getRaster(), view.getRaster());
            for (int row = 0; row < 512; row++) {
                for (int column = 0; column < 512; column++) {
                    assertEquals(decoded.getRGB(column, row), view.getRGB(column, row));
                }
            }
            assertEquals(source.getRGB(511, 511), view.getRGB(511, 511));
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> view.getRGB(-1, 1));
            assertThrows(ArrayIndexOutOfBoundsException.class, () -> view.getRGB(512, 0));
        }
    }

    @Test
    public void keepsUnsupportedDecodersAndLayoutsUntouched() {
        assertNull(RegionPixels.view(null));
        for (int type : new int[]{BufferedImage.TYPE_INT_ARGB, BufferedImage.TYPE_4BYTE_ABGR_PRE,
                BufferedImage.TYPE_BYTE_GRAY, BufferedImage.TYPE_BYTE_INDEXED, BufferedImage.TYPE_USHORT_GRAY}) {
            original(new BufferedImage(512, 512, type));
        }
        int type = BufferedImage.TYPE_3BYTE_BGR;
        original(new BufferedImage(511, 512, type));
        original(new BufferedImage(512, 513, type));
        original(new BufferedImage(512, 512, type) {});
        var large = new BufferedImage(513, 513, type);
        original(large.getSubimage(1, 1, 512, 512));
        original(large.getSubimage(0, 0, 512, 512));
        int size = 512 * 512 * 3;
        var offset = new DataBufferByte(new byte[size + 7], size, 7);
        var raster = Raster.createInterleavedRaster(offset, 512, 512, 1536, 3, new int[]{2, 1, 0}, new Point());
        original(new BufferedImage(large.getColorModel(), raster, false, null));
    }

    private static void original(BufferedImage image) {
        assertSame(image, RegionPixels.view(image));
    }
}
