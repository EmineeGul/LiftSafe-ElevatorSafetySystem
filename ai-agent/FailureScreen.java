package com.liftsafe.observation;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** Observe before @AfterEach closes Chrome. Never persist pixels or browser text. */
public final class FailureScreen implements AfterTestExecutionCallback {
    public static String inspect(byte[] png) throws Exception {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(png))) {
            var reader = ImageIO.getImageReadersByFormatName("png").next();
            java.awt.image.BufferedImage image;
            try {
                reader.setInput(input);
                image = reader.read(0);
            } finally {
                reader.dispose();
            }
            if (image == null) return "UNAVAILABLE";
            int first = image.getRGB(0, 0);
            for (int y=0; y<image.getHeight(); y+=4)
                for (int x=0; x<image.getWidth(); x+=4)
                    if (image.getRGB(x, y) != first) return "NON_UNIFORM";
            return "UNIFORM";
        }
    }

    public void afterTestExecution(ExtensionContext ctx) {
        if (ctx.getExecutionException().isEmpty()) return;
        try {
            var type = ctx.getRequiredTestClass();
            var field = type.getSuperclass().getDeclaredField("browser");
            if (!field.trySetAccessible()) return;
            var driver = (TakesScreenshot)field.get(ctx.getRequiredTestInstance());
            if (driver == null) return;
            String signal = inspect(driver.getScreenshotAs(OutputType.BYTES));
            var dir = Files.createDirectories(Path.of("target", "failure-screens"));
            Files.writeString(dir.resolve(type.getName()+"."+ctx.getRequiredTestMethod().getName()+".screen"), signal);
        } catch (Exception ignored) {
            // Evidence collection must never replace the original failure.
        }
    }
}
