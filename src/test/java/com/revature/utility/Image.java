package com.revature.utility;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;

public class Image {
    private static final String imageRoot = "src/test/resources/images/";

    /**
     * This static method takes an image stored in src/test/resources/images
     * and returns a Base64-encoded String of that image
     * @param filename The name of the file
     * @return The Base64-encoded image string
     * @throws IOException In case the image cannot be found or something else goes wrong
     */
    public static String convertImageToBase64String(String filename) throws IOException {
        String path = imageRoot + filename;
        byte[] imageBytes = Files.readAllBytes(Path.of(path));

        // Encode bytes into Base64
        return Base64.getEncoder().encodeToString(imageBytes);
    }
}
