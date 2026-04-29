package com.smartca.ocr;

import java.nio.file.Path;

/**
 * One strategy per input type. Implementations return raw text or throw
 * {@link OcrException} with a human-readable message.
 */
public interface OcrStrategy {

    /** Case-insensitive Tika-style content type this strategy handles. */
    boolean supports(String contentType, String filename);

    /** Extract raw text from the file at {@code path}. */
    String extract(Path path) throws OcrException;
}
