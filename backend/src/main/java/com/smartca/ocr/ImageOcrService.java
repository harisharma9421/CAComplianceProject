package com.smartca.ocr;

import com.smartca.config.AppProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * OCR for raster images. Tess4J is a thin wrapper around the native Tesseract
 * binary; if the binary or tessdata is missing, we degrade gracefully with a
 * clear error message instead of crashing the pipeline.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ImageOcrService implements OcrStrategy {

    private final AppProperties appProperties;
    private ITesseract tesseract;
    private boolean available;

    @PostConstruct
    void init() {
        AppProperties.Ocr.Tesseract cfg = appProperties.getOcr().getTesseract();
        if (!cfg.isEnabled()) {
            log.warn("Tesseract OCR disabled via config — image OCR will return errors");
            return;
        }
        try {
            ITesseract t = new Tesseract();
            if (cfg.getDatapath() != null && !cfg.getDatapath().isBlank()) {
                t.setDatapath(cfg.getDatapath());
            }
            t.setLanguage(cfg.getLanguage() != null ? cfg.getLanguage() : "eng");
            this.tesseract = t;
            this.available = true;
            log.info("Tesseract initialised: datapath={} lang={}", cfg.getDatapath(), cfg.getLanguage());
        } catch (Throwable ex) {
            log.warn("Tesseract unavailable — image OCR will be skipped. Install native tesseract to enable. ({})",
                    ex.getMessage());
        }
    }

    @Override
    public boolean supports(String contentType, String filename) {
        if (contentType != null && contentType.toLowerCase().startsWith("image/")) return true;
        if (filename != null) {
            String n = filename.toLowerCase();
            return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg")
                    || n.endsWith(".tif") || n.endsWith(".tiff") || n.endsWith(".bmp");
        }
        return false;
    }

    @Override
    public String extract(Path path) throws OcrException {
        if (!available || tesseract == null) {
            throw new OcrException("Tesseract OCR is not configured on this host. "
                    + "Install tesseract and set OCR_TESSERACT_DATAPATH.");
        }
        File file = path.toFile();
        if (!Files.exists(path) || !file.canRead()) {
            throw new OcrException("Image file is unreadable: " + path);
        }
        try {
            return tesseract.doOCR(file);
        } catch (TesseractException e) {
            log.warn("Image OCR failed for {}", path, e);
            throw new OcrException("Image OCR failed: " + e.getMessage(), e);
        }
    }
}
