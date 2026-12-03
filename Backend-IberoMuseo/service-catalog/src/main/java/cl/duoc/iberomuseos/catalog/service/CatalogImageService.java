// @pca:start
// @id(backend.catalog.imageservice)
// @kind(service)
// @limit(lines: 120)
// @contract(saveFromMultipart, downloadAndOptimizeFromUrl, loadImage)
// @desc(Servicio de optimización de imágenes: acepta archivo o URL y convierte a JPEG ligero máx 600px para móvil)
// @pca:end
package cl.duoc.iberomuseos.catalog.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Iterator;

@Service
public class CatalogImageService {

    private static final int MAX_WIDTH = 600;
    private static final float JPEG_QUALITY = 0.75f;
    private final Path storageDir = Path.of("uploads", "catalog");
    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public String saveFromMultipart(String code, MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return optimizeAndStore(code, in.readAllBytes());
        }
    }

    public String downloadAndOptimizeFromUrl(String code, String imageUrl) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(imageUrl.trim()))
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", "IberoMuseos-Catalog/1.0")
                .GET()
                .build();
        HttpResponse<byte[]> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300 || resp.body() == null || resp.body().length == 0) {
            throw new IOException("Error descargando imagen HTTP " + resp.statusCode());
        }
        return optimizeAndStore(code, resp.body());
    }

    public byte[] loadImage(String filename) throws IOException {
        Path safePath = storageDir.resolve(Path.of(filename).getFileName().toString());
        if (!Files.exists(safePath)) return null;
        return Files.readAllBytes(safePath);
    }

    private String optimizeAndStore(String code, byte[] rawBytes) throws IOException {
        BufferedImage original = ImageIO.read(new ByteArrayInputStream(rawBytes));
        if (original == null) {
            throw new IOException("Formato de imagen no soportado");
        }
        int targetW = Math.min(original.getWidth(), MAX_WIDTH);
        int targetH = (int) Math.round((double) original.getHeight() * targetW / original.getWidth());

        BufferedImage rgb = new BufferedImage(targetW, Math.max(1, targetH), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = rgb.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, targetW, Math.max(1, targetH));
        g.drawImage(original, 0, 0, targetW, Math.max(1, targetH), null);
        g.dispose();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        ImageWriter writer = writers.next();
        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(JPEG_QUALITY);
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(out)) {
            writer.setOutput(ios);
            writer.write(null, new IIOImage(rgb, null, null), param);
        } finally {
            writer.dispose();
        }

        Files.createDirectories(storageDir);
        String safeCode = code.replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase();
        String filename = safeCode + ".jpg";
        Files.write(storageDir.resolve(filename), out.toByteArray());
        return "/api/v1/catalog/images/" + filename;
    }
}
