package com.syamxm.cvapi.ats;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Rasterises the generated PDF so the browser can show real A4 pages. Rendering the PDF rather
 * than restyling the HTML keeps the preview identical to the downloaded file, including page
 * breaks, which the browser could not reproduce on its own.
 */
@Service
public class AtsPageImageService {

    static final String CACHE_NAME = "atsPages";

    private static final int RENDER_DPI = 144;

    private final AtsService atsService;
    private final PdfRenderer pdfRenderer;

    public AtsPageImageService(AtsService atsService, PdfRenderer pdfRenderer) {
        this.atsService = atsService;
        this.pdfRenderer = pdfRenderer;
    }

    @Cacheable(CACHE_NAME)
    public List<byte[]> renderPages() {
        byte[] pdf = pdfRenderer.render(atsService.renderHtml());
        List<byte[]> pages = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdf)) {
            PDFRenderer renderer = new PDFRenderer(document);
            for (int index = 0; index < document.getNumberOfPages(); index++) {
                BufferedImage image = renderer.renderImageWithDPI(index, RENDER_DPI, ImageType.RGB);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                ImageIO.write(image, "png", out);
                pages.add(out.toByteArray());
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to rasterise the ATS resume", ex);
        }

        return List.copyOf(pages);
    }

    public int pageCount() {
        return renderPages().size();
    }

    public byte[] page(int oneBasedPage) {
        List<byte[]> pages = renderPages();
        if (oneBasedPage < 1 || oneBasedPage > pages.size()) {
            throw new AtsPageNotFoundException(oneBasedPage);
        }
        return pages.get(oneBasedPage - 1);
    }
}
