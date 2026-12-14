package com.ozerouali.blog;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

final class FixtureSite {

    private static Path site;

    private FixtureSite() {
    }

    static synchronized Path get() {
        if (site == null) {
            site = build();
        }
        return site;
    }

    private static Path build() {
        try {
            Path project = Path.of("target", "fixture-project").toAbsolutePath();
            copyBlogWithoutPosts(project);
            TestPosts.writeTo(project.resolve("content/blog"));
            return RoqBuild.generate(project);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static void copyBlogWithoutPosts(Path project) throws IOException {
        Folders.delete(project);
        for (String folder : List.of("src/main", "content", "templates", "config", "public")) {
            Folders.copy(Path.of(folder), project.resolve(folder));
        }
        Files.copy(Path.of("pom.xml"), project.resolve("pom.xml"));
        Path posts = project.resolve("content/blog");
        Folders.delete(posts);
        Files.createDirectories(posts);
    }
}
