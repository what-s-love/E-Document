package kz.edocument.service;

import kz.edocument.dto.VerigramDocumentDto;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

@Service
public class PdfService {
    //ToDo Разветвить метод в зависимости от типа документа, подставлять базу документа
    public byte[] createPdf(VerigramDocumentDto document) {
        try (PDDocument pdfDocument = new PDDocument()) {
            PDPage page = new PDPage();
            pdfDocument.addPage(page);

            PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page);

            InputStream fontStream = getClass().getClassLoader().getResourceAsStream("fonts/arial.ttf");
            PDType0Font font = PDType0Font.load(pdfDocument, fontStream);

            contentStream.setFont(font, 14);

            byte[] imageBytes = Base64.getDecoder().decode(document.getFacePicture());
            PDImageXObject pdImage = PDImageXObject.createFromByteArray(pdfDocument, imageBytes, "photo");
            float imageX = 50;
            float imageY = 550;
            float imageWidth = 150;
            float imageHeight = 200;
            contentStream.drawImage(pdImage, imageX, imageY, imageWidth, imageHeight);

            float textStartX = 50;
            float textStartY = imageY - 30;

            contentStream.beginText();
            contentStream.newLineAtOffset(textStartX, textStartY);

            contentStream.showText("ФИО: " + document.getLastName() + " " + document.getFirstName() + " " + document.getPatronymic());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("Документ №: " + document.getDocNumber());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("Дата рождения: " + document.getBirthDate());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("Место рождения: " + document.getBirthPlace());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("Национальность: " + document.getEthnicity());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("Выдан кем: " + document.getIssuer());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("Дата выдачи - срок действия: " + document.getIssueDate() + " - " + document.getDueDate());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText("ИИН: " + document.getIin());

            contentStream.endText();
            contentStream.close();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pdfDocument.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при генерации PDF", e);
        }
    }
}
