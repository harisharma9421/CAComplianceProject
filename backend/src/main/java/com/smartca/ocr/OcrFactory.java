package com.smartca.ocr;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Routes a file to the appropriate {@link OcrStrategy}. The order in which
 * strategies are evaluated matters: PDF first, then image, then text as
 * fallback (Tika can technically read PDFs too, but we want the structured
 * PDFBox path when the PDF has a text layer).
 */
@Component
@RequiredArgsConstructor
public class OcrFactory {

    private final PdfOcrService pdfOcrService;
    private final ImageOcrService imageOcrService;
    private final TextOcrService textOcrService;

    public OcrStrategy resolve(String contentType, String filename) {
        List<OcrStrategy> ordered = List.of(pdfOcrService, imageOcrService, textOcrService);
        for (OcrStrategy s : ordered) {
            if (s.supports(contentType, filename)) return s;
        }
        return textOcrService; // last-resort fallback via Tika
    }
}
