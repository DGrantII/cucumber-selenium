package com.revature.utility;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class Image {
    private static final String imageRoot = "src/test/resources/images/";

    public static byte[] convertImageToByteArray(String filename, String imageType) throws IOException {
        String path = imageRoot + filename;
        BufferedImage bufferedImage = ImageIO.read(new File(path));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        ImageIO.write(bufferedImage, imageType.toLowerCase(Locale.ROOT), baos);

        return baos.toByteArray();
    }

    public static void main(String[] args) {
        try {
            byte[] array = convertImageToByteArray("JPG-Planet.jpg", "jpg");
            System.out.println(Arrays.toString(array));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
