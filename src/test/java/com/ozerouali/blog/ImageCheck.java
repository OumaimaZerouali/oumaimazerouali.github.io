package com.ozerouali.blog;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

final class ImageCheck {

    private static final long MAX_BYTES = 300_000;
    private static final int MAX_WIDTH = 1600;

    private ImageCheck() {
    }

    static List<String> largeImages(Path folder) {
        return TextFiles.withEnding(folder, ".png", ".jpg", ".jpeg", ".gif", ".webp", ".svg").stream()
                .flatMap(image -> Stream.of(tooHeavy(folder, image), tooWide(folder, image)).flatMap(Optional::stream))
                .toList();
    }

    private static Optional<String> tooHeavy(Path folder, Path image) {
        try {
            long bytes = Files.size(image);
            return bytes <= MAX_BYTES ? Optional.empty() : Optional.of(folder.relativize(image) + ": " + bytes / 1000
                    + " kB, at most " + MAX_BYTES / 1000 + " kB. Make it smaller, for example on squoosh.app");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Optional<String> tooWide(Path folder, Path image) {
        if (image.toString().endsWith(".svg")) {
            return Optional.empty();
        }
        try {
            var pixels = ImageIO.read(image.toFile());
            return pixels == null || pixels.getWidth() <= MAX_WIDTH ? Optional.empty()
                    : Optional.of(folder.relativize(image) + ": " + pixels.getWidth() + " px wide, at most " + MAX_WIDTH);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
