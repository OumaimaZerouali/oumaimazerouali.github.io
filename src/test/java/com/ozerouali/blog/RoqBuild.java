package com.ozerouali.blog;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

final class RoqBuild {

    private RoqBuild() {
    }

    static Path generate(Path project) throws IOException, InterruptedException {
        Path log = project.resolve("build.log");
        Process build = start(project, log);
        if (!build.waitFor(5, TimeUnit.MINUTES) || build.exitValue() != 0) {
            build.destroyForcibly();
            throw new IllegalStateException("The test blog did not build, see " + log);
        }
        return project.resolve("target/roq");
    }

    private static Process start(Path project, Path log) throws IOException {
        return new ProcessBuilder(maven(),
                "-B", "package", "quarkus:run", "-DskipTests", "-Dquarkus.roq.generator.batch=true", "-Dquarkus.http.port=9125")
                .directory(project.toFile())
                .redirectErrorStream(true)
                .redirectOutput(log.toFile())
                .start();
    }

    private static String maven() {
        String command = System.getProperty("os.name").startsWith("Windows") ? "mvn.cmd" : "mvn";
        return Path.of(System.getProperty("maven.home"), "bin", command).toString();
    }
}
