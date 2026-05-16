package com.ubi.pt.LojaComercial.services;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@Service
public class PdfService {
    @Autowired
    private TemplateEngine templateEngine;

    public byte[] generateReceiptPdf(Map<String, Object> data) throws Exception{
        //passar os dados para o thymeleaf
        Context context = new Context();
        context.setVariables(data);

        //processar o template
        String htmlConteudo = templateEngine.process("receipt", context);

        //converter string html para pdf
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFastMode();
        builder.withHtmlContent(htmlConteudo, null);
        builder.toStream(outputStream);
        builder.run();

        return outputStream.toByteArray();
    }
}
