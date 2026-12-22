package art.arcane.auramatlas.client;

import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBufferByte;
import java.awt.image.PixelInterleavedSampleModel;
import java.util.Arrays;

public final class RegionPixels extends BufferedImage {
    private static final int[] BGR = {2, 1, 0};
    private static final int[] ABGR = {3, 2, 1, 0};
    private final byte[] bytes;
    private final int stride;

    private RegionPixels(BufferedImage image, byte[] bytes, int stride) {
        super(image.getColorModel(), image.getRaster(), false, null);
        this.bytes = bytes;
        this.stride = stride;
    }

    public static BufferedImage view(BufferedImage image) {
        if (image == null || image.getClass() != BufferedImage.class
                || image.getWidth() != 512 || image.getHeight() != 512) return image;
        int[] offsets = switch (image.getType()) {
            case TYPE_3BYTE_BGR -> BGR;
            case TYPE_4BYTE_ABGR -> ABGR;
            default -> null;
        };
        var raster = image.getRaster();
        if (offsets == null || image.getColorModel().getClass() != ComponentColorModel.class
                || image.getColorModel().getColorSpace() != ColorSpace.getInstance(ColorSpace.CS_sRGB)
                || image.isAlphaPremultiplied() || raster.getParent() != null
                || raster.getSampleModelTranslateX() != 0 || raster.getSampleModelTranslateY() != 0
                || !(raster.getSampleModel() instanceof PixelInterleavedSampleModel layout)
                || layout.getPixelStride() != offsets.length || layout.getScanlineStride() != 512 * offsets.length
                || !Arrays.equals(layout.getBandOffsets(), offsets)
                || !(raster.getDataBuffer() instanceof DataBufferByte buffer)
                || buffer.getNumBanks() != 1 || buffer.getOffset() != 0) return image;
        return new RegionPixels(image, buffer.getData(), offsets.length);
    }

    @Override
    public int getRGB(int column, int row) {
        if ((column | row) >>> 9 != 0) return super.getRGB(column, row);
        int red = (row * 512 + column + 1) * stride - 1;
        int alpha = stride == 4 ? bytes[red - 3] << 24 : 0xFF000000;
        return alpha | (bytes[red] & 255) << 16 | (bytes[red - 1] & 255) << 8 | (bytes[red - 2] & 255);
    }
}
