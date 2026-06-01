package com.example.demo;

import com.example.demo.util.PhotoProcessor;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhotoProcessorTests {

    @Test
    void shouldConvertSmallImageToJpeg() throws Exception {
        BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.GREEN);
        g.fillRect(0, 0, 200, 200);
        g.dispose();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);

        byte[] processed = PhotoProcessor.toBlobSafePhoto(output.toByteArray());
        assertNotNull(processed);
        assertTrue(processed.length > 0);
        assertTrue(processed.length <= PhotoProcessor.MAX_BLOB_BYTES);
    }

    @Test
    void shouldShrinkLargeImageToBlobLimit() throws Exception {
        BufferedImage image = new BufferedImage(2200, 2200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.ORANGE);
        g.fillRect(0, 0, 2200, 2200);
        g.setColor(Color.BLUE);
        for (int i = 0; i < 2200; i += 10) {
            g.drawLine(i, 0, 2200 - i, 2200);
        }
        g.dispose();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);

        byte[] processed = PhotoProcessor.toBlobSafePhoto(output.toByteArray());
        assertTrue(processed.length <= PhotoProcessor.MAX_BLOB_BYTES);
    }

    @Test
    void shouldRejectInvalidImageDataWhenTooLarge() {
        byte[] invalid = new byte[PhotoProcessor.MAX_BLOB_BYTES + 10_000];
        assertThrows(IllegalArgumentException.class, () -> PhotoProcessor.toBlobSafePhoto(invalid));
    }
}

