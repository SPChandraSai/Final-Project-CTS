package com.example.demo.util;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

public final class PhotoProcessor {

    // MySQL BLOB max payload is 65,535 bytes. Keep a small safety margin.
    public static final int MAX_BLOB_BYTES = 60 * 1024;

    private PhotoProcessor() {
    }

    public static byte[] toBlobSafePhoto(byte[] inputBytes) {
        if (inputBytes == null || inputBytes.length == 0) {
            throw new IllegalArgumentException("Passport photo is required.");
        }


        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(inputBytes));
            if (source == null) {
                throw new IllegalArgumentException("Uploaded file is not a valid image.");
            }

            BufferedImage current = toRgb(source);
            float quality = 0.9f;

            for (int attempt = 0; attempt < 8; attempt++) {
                byte[] jpeg = writeJpeg(current, quality);
                if (jpeg.length <= MAX_BLOB_BYTES) {
                    return jpeg;
                }

                quality = Math.max(0.35f, quality - 0.1f);
                current = downscale(current, 0.82d);
            }
        } catch (IOException ex) {
            throw new IllegalArgumentException("Unable to process passport photo.");
        }

        throw new IllegalArgumentException("Photo is too large for MySQL BLOB. Please upload a smaller image.");
    }

    private static BufferedImage toRgb(BufferedImage source) {
        BufferedImage rgb = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = rgb.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.drawImage(source, 0, 0, null);
        graphics.dispose();
        return rgb;
    }

    private static BufferedImage downscale(BufferedImage source, double factor) {
        int newWidth = Math.max(120, (int) Math.round(source.getWidth() * factor));
        int newHeight = Math.max(140, (int) Math.round(source.getHeight() * factor));

        Image scaled = source.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        BufferedImage output = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics = output.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.drawImage(scaled, 0, 0, null);
        graphics.dispose();

        return output;
    }

    private static byte[] writeJpeg(BufferedImage image, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IOException("No JPEG writer available.");
        }

        ImageWriter writer = writers.next();
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             MemoryCacheImageOutputStream imageOutput = new MemoryCacheImageOutputStream(outputStream)) {

            ImageWriteParam params = writer.getDefaultWriteParam();
            if (params.canWriteCompressed()) {
                params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                params.setCompressionQuality(quality);
            }

            writer.setOutput(imageOutput);
            writer.write(null, new IIOImage(image, null, null), params);
            writer.dispose();
            return outputStream.toByteArray();
        }
    }
}

