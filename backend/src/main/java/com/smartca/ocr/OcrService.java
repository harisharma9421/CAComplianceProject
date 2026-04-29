package com.smartca.ocr;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;

/**
 * Public OCR entry point. Route file → strategy → parser → structured result.
 *
 * <p>The {@link #extractAsync(OcrRequest)} variant runs on the Spring async
 * executor and is what the document pipeline uses so HTTP threads aren't
 * blocked while Tesseract chews through an image.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OcrService {

    private final OcrFactory factory;
    private final OcrParser parser;

    public OcrResult extract(OcrRequest req) {
        Path path = Paths.get(req.getStoragePath());
        OcrStrategy strategy = factory.resolve(req.getContentType(), req.getFilename());
        log.debug("OCR: running {} on {}", strategy.getClass().getSimpleName(), path);
        String raw = strategy.extract(path);
        OcrParser.ParsedFields parsed = parser.parse(raw);
        OcrResult result = new OcrResult();
        result.setRawText(parsed.getRawText());
        result.setName(parsed.getName());
        result.setPan(parsed.getPan());
        result.setGstin(parsed.getGstin());
        result.setAmount(parsed.getAmount());
        result.setConfidence(parsed.getConfidence());
        result.setStrategy(strategy.getClass().getSimpleName());
        return result;
    }

    @Async
    public CompletableFuture<OcrResult> extractAsync(OcrRequest req) {
        try {
            return CompletableFuture.completedFuture(extract(req));
        } catch (OcrException ex) {
            CompletableFuture<OcrResult> f = new CompletableFuture<>();
            f.completeExceptionally(ex);
            return f;
        } catch (Throwable t) {
            log.warn("Unexpected OCR error for {}", req.getStoragePath(), t);
            CompletableFuture<OcrResult> f = new CompletableFuture<>();
            f.completeExceptionally(new OcrException("OCR failed: " + t.getMessage(), t));
            return f;
        }
    }

    @Data
    public static class OcrRequest {
        private String storagePath;
        private String filename;
        private String contentType;
    }

    @Data
    public static class OcrResult {
        private String rawText;
        private String name;
        private String pan;
        private String gstin;
        private Double amount;
        private Double confidence;
        private String strategy;
    }
}
