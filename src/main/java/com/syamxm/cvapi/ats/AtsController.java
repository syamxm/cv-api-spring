package com.syamxm.cvapi.ats;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cv/ats")
@Tag(name = "ATS", description = "Applicant-tracking-friendly resume in three representations")
public class AtsController {

    private final AtsService atsService;
    private final PdfRenderer pdfRenderer;

    public AtsController(AtsService atsService, PdfRenderer pdfRenderer) {
        this.atsService = atsService;
        this.pdfRenderer = pdfRenderer;
    }

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Single-column ATS-safe resume as HTML")
    public ResponseEntity<String> getHtml() {
        return ResponseEntity.ok()
                .contentType(new MediaType(MediaType.TEXT_HTML, StandardCharsets.UTF_8))
                .body(atsService.renderHtml());
    }

    @GetMapping(produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "The same rendered HTML as a downloadable PDF")
    public ResponseEntity<byte[]> getPdf() {
        AtsDocument document = atsService.buildDocument();
        byte[] pdf = pdfRenderer.render(atsService.renderHtml());

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(fileName(document.name()))
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(pdf);
    }

    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Plain text for pasting into application forms")
    public ResponseEntity<String> getText() {
        return ResponseEntity.ok()
                .contentType(new MediaType(MediaType.TEXT_PLAIN, StandardCharsets.UTF_8))
                .body(atsService.renderText());
    }

    private static String fileName(String name) {
        String slug = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        return slug + "-resume.pdf";
    }
}
