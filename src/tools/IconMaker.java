package tools;

import client.AppLogo;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/** Run once: creates resources/logo.png and resources/icon.ico from AppLogo. */
public class IconMaker {

    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get("resources"));

            // 1. logo.png (512 x 512)
            ImageIO.write(AppLogo.create(512), "png", new File("resources/logo.png"));

            // 2. icon.ico: header + one entry per size + the PNG data of each size
            int[] sizes = {16, 32, 48, 64, 128, 256};
            List<byte[]> pngs = new ArrayList<>();
            int total = 0;
            for (int s : sizes) {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageIO.write(AppLogo.create(s), "png", bytes);
                pngs.add(bytes.toByteArray());
                total += bytes.size();
            }

            int n = sizes.length;
            ByteBuffer buf = ByteBuffer.allocate(6 + 16 * n + total);
            buf.order(ByteOrder.LITTLE_ENDIAN);          // .ico files use little-endian numbers
            buf.putShort((short) 0);                     // reserved
            buf.putShort((short) 1);                     // type 1 = icon
            buf.putShort((short) n);                     // number of images

            int offset = 6 + 16 * n;
            for (int i = 0; i < n; i++) {
                byte dim = (byte) (sizes[i] >= 256 ? 0 : sizes[i]);   // 0 means 256
                buf.put(dim);                            // width
                buf.put(dim);                            // height
                buf.put((byte) 0);                       // colours (0 = more than 256)
                buf.put((byte) 0);                       // reserved
                buf.putShort((short) 1);                 // colour planes
                buf.putShort((short) 32);                // bits per pixel
                buf.putInt(pngs.get(i).length);          // size of image data
                buf.putInt(offset);                      // where the image data starts
                offset += pngs.get(i).length;
            }
            for (byte[] png : pngs) {
                buf.put(png);
            }
            Files.write(Paths.get("resources/icon.ico"), buf.array());

            System.out.println("Created resources/logo.png and resources/icon.ico");
        } catch (IOException e) {
            System.out.println("Could not create the files: " + e.getMessage());
        }
    }
}