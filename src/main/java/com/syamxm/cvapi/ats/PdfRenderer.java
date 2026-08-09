package com.syamxm.cvapi.ats;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
import com.openhtmltopdf.util.XRLog;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class PdfRenderer {

    private static final String FONT_FAMILY = "Liberation Serif";

    private record EmbeddedFont(String resource, int weight, boolean italic) {
    }

    /**
     * Liberation Serif is metric-compatible with Times New Roman and is embedded rather than
     * relied upon: base-14 fonts are never embedded, so every viewer substitutes its own and the
     * on-screen preview would not match the downloaded file.
     */
    private static final List<EmbeddedFont> FONTS = List.of(
            new EmbeddedFont("fonts/LiberationSerif-Regular.ttf", 400, false),
            new EmbeddedFont("fonts/LiberationSerif-Bold.ttf", 700, false),
            new EmbeddedFont("fonts/LiberationSerif-Italic.ttf", 400, true));

    static {
        XRLog.setLoggingEnabled(false);
    }

    public byte[] render(String html) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            for (EmbeddedFont font : FONTS) {
                builder.useFont(
                        () -> openFont(font.resource()),
                        FONT_FAMILY,
                        font.weight(),
                        font.italic()
                                ? BaseRendererBuilder.FontStyle.ITALIC
                                : BaseRendererBuilder.FontStyle.NORMAL,
                        true);
            }
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to render CV as PDF", ex);
        }
        return out.toByteArray();
    }

    private static InputStream openFont(String resource) {
        try {
            return new ClassPathResource(resource).getInputStream();
        } catch (IOException ex) {
            throw new UncheckedIOException("Missing embedded font: " + resource, ex);
        }
    }
}
