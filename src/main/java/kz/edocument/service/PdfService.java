package kz.edocument.service;

import jakarta.annotation.PostConstruct;
import kz.edocument.dto.VerigramDocumentDto;
import kz.edocument.exception.PdfServiceException;
import kz.edocument.model.Session;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

@Slf4j
@Service
public class PdfService {
    //ToDo Поменять названия файлов на переменные окружения
    private byte[] idBackgroundImageBytes;
    private byte[] frpBackgroundImageBytes;
    private byte[] passportBackgroundImageBytes;
    private static final String FILE_DIR = "images/";
    private final String idBackgroundImagePath = "ID_template.jpg";
    private final String frpBackgroundImagePath = "FRP_template.png";
    private final String passportBackgroundImagePath = "PASS_template.jpg";
    private final int mrzLength = 36;
    private Session session;

    @PostConstruct
    public void loadBackgroundImages() {
        idBackgroundImageBytes = loadImage(FILE_DIR, idBackgroundImagePath);
        frpBackgroundImageBytes = loadImage(FILE_DIR, frpBackgroundImagePath);
        passportBackgroundImageBytes = loadImage(FILE_DIR, passportBackgroundImagePath);
    }
    public byte[] createDocument(VerigramDocumentDto document, Session currentSession) {
        session = currentSession;
        int docType = Integer.parseInt(document.getDocType());
        return switch (docType) {
            case 1 -> {
                log.info("Тип полученного документа - 1");
                yield createPdfId(document);
            }
            case 33 -> {
                log.info("Тип полученного документа - 33");
                yield createPdfFrp(document);
            }
            case 43 -> {
                log.info("Тип полученного документа - 43");
                yield createPdfPassport(document);
            }
            default -> throw new PdfServiceException("Ошибка при определении типа полученного документа", session);
        };
    }

    public byte[] createPdfId(VerigramDocumentDto document) {
        try (PDDocument pdfDocument = new PDDocument()) {
            PDPage page = new PDPage();
            pdfDocument.addPage(page);

            PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page);

            InputStream fontStream = getClass().getClassLoader().getResourceAsStream("fonts/arial.ttf");
            PDType0Font font = PDType0Font.load(pdfDocument, fontStream);

            contentStream.setFont(font, 18);

            PDImageXObject idBackgroundImage = PDImageXObject.createFromByteArray(pdfDocument, idBackgroundImageBytes, "idBackground");
            contentStream.drawImage(idBackgroundImage, 50, 100, (page.getMediaBox().getWidth()-100), page.getMediaBox().getHeight()-150);

            byte[] imageBytes = Base64.getDecoder().decode(document.getFacePicture());
            PDImageXObject pdImage = PDImageXObject.createFromByteArray(pdfDocument, imageBytes, "photo");
            float imageX = 80;
            float imageY = 460;
            float imageWidth = 141;
            float imageHeight = 191;
            contentStream.drawImage(pdImage, imageX, imageY, imageWidth, imageHeight);

            float textStartX = imageX + imageWidth + 20;
            float textStartY = imageY + imageHeight - 40;

            contentStream.beginText();
            contentStream.newLineAtOffset(textStartX, textStartY);

            contentStream.showText(document.getLastName());
            contentStream.newLineAtOffset(0, -44);
            contentStream.showText(document.getFirstName());
            contentStream.newLineAtOffset(0, -44);
            contentStream.showText(document.getPatronymic());
            contentStream.newLineAtOffset(0, -44);
            contentStream.showText(formatDate(document.getBirthDate()));

            contentStream.newLineAtOffset(-120, -40);
            contentStream.showText(document.getIin());

            contentStream.newLineAtOffset(300, -60);
            contentStream.showText(document.getDocNumber());

            contentStream.newLineAtOffset(-225, -40);
            contentStream.showText(document.getBirthPlace());
            contentStream.newLineAtOffset(0, -29);
            contentStream.showText(document.getEthnicity());
            contentStream.newLineAtOffset(0, -29);
            contentStream.showText(document.getIssuer());
            contentStream.newLineAtOffset(0, -29);
            contentStream.showText(formatDate(document.getIssueDate()) + " - " + formatDate(document.getDueDate()));

            String mrzLine1 = "<".repeat(mrzLength);
            String mrzLine2 = formatMrzLine(document.getMrzLastName() + "<<" + document.getMrzFirstName(), mrzLength);
            String mrzLine3 = "<".repeat(mrzLength);
            contentStream.setFont(PDType1Font.COURIER, 21);

            contentStream.newLineAtOffset(-112, -55);
            contentStream.showText(mrzLine1);
            contentStream.newLineAtOffset(0, -25);
            contentStream.showText(mrzLine2);
            contentStream.newLineAtOffset(0, -25);
            contentStream.showText(mrzLine3);

            contentStream.endText();
            contentStream.close();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pdfDocument.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new PdfServiceException("Ошибка при генерации PDF", session);
        }
    }

    public byte[] createPdfFrp(VerigramDocumentDto document) {
        try (PDDocument pdfDocument = new PDDocument()) {
            PDPage page = new PDPage();
            pdfDocument.addPage(page);

            PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page);

            InputStream fontStream = getClass().getClassLoader().getResourceAsStream("fonts/arial.ttf");
            PDType0Font font = PDType0Font.load(pdfDocument, fontStream);

            contentStream.setFont(font, 18);

            PDImageXObject frpBackgroundImage = PDImageXObject.createFromByteArray(pdfDocument, frpBackgroundImageBytes, "frpBackground");
            contentStream.drawImage(frpBackgroundImage, 25, 400, (page.getMediaBox().getWidth()-50), page.getMediaBox().getHeight()-450);

            byte[] imageBytes = Base64.getDecoder().decode(document.getFacePicture());
            PDImageXObject pdImage = PDImageXObject.createFromByteArray(pdfDocument, imageBytes, "photo");
            float imageX = 80;
            float imageY = 460;
            float imageWidth = 110;
            float imageHeight = 147;
            contentStream.drawImage(pdImage, imageX, imageY, imageWidth, imageHeight);

            float textStartX = imageX + imageWidth + 30;
            float textStartY = imageY + imageHeight - 30;

            contentStream.beginText();
            contentStream.newLineAtOffset(textStartX, textStartY);

            contentStream.showText(document.getLastName());
            contentStream.newLineAtOffset(0, -35);
            contentStream.showText(document.getFirstName());
            contentStream.newLineAtOffset(0, -35);
            contentStream.showText(document.getPatronymic());
            contentStream.newLineAtOffset(0, -35);
            contentStream.showText(formatDate(document.getBirthDate()));
            contentStream.newLineAtOffset(150, 0);
            contentStream.showText(document.getIin());

            contentStream.endText();
            contentStream.close();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pdfDocument.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new PdfServiceException("Ошибка при генерации PDF", session);
        }
    }

    public byte[] createPdfPassport(VerigramDocumentDto document) {
        try (PDDocument pdfDocument = new PDDocument()) {
            PDPage page = new PDPage();
            pdfDocument.addPage(page);

            PDPageContentStream contentStream = new PDPageContentStream(pdfDocument, page);

            InputStream fontStream = getClass().getClassLoader().getResourceAsStream("fonts/arialbd.ttf");
            PDType0Font font = PDType0Font.load(pdfDocument, fontStream);

            contentStream.setFont(font, 8);

            PDImageXObject passBackgroundImage = PDImageXObject.createFromByteArray(pdfDocument, passportBackgroundImageBytes, "passportBackground");
            contentStream.drawImage(passBackgroundImage, 25, 400, (page.getMediaBox().getWidth()-50), page.getMediaBox().getHeight()-400);

            byte[] imageBytes = Base64.getDecoder().decode(document.getFacePicture());
            PDImageXObject pdImage = PDImageXObject.createFromByteArray(pdfDocument, imageBytes, "photo");
            float imageX = 70;
            float imageY = 530;
            float imageWidth = 130;
            float imageHeight = 172;
            contentStream.drawImage(pdImage, imageX, imageY, imageWidth, imageHeight);

            float textStartX = imageX + imageWidth + 45;
            float textStartY = imageY + imageHeight + 45;

            contentStream.beginText();
            contentStream.newLineAtOffset(textStartX, textStartY);

            contentStream.showText("P");
            contentStream.newLineAtOffset(80, 0);
            contentStream.showText(document.getMrzCountry());
            contentStream.newLineAtOffset(110, 0);
            contentStream.showText(document.getDocNumber());
            contentStream.newLineAtOffset(-205, -50);

            contentStream.showText(document.getLastName());
            contentStream.newLineAtOffset(0, -8);
            contentStream.showText(document.getMrzLastName());
            contentStream.newLineAtOffset(0, -18);
            contentStream.showText(document.getFirstName());
            contentStream.newLineAtOffset(0, -8);
            contentStream.showText(document.getMrzFirstName());
            contentStream.newLineAtOffset(0, -20);
            contentStream.showText(document.getEthnicity());
            contentStream.newLineAtOffset(155, 0);
            contentStream.showText(document.getGender());
            contentStream.newLineAtOffset(55, 0);
            contentStream.showText(document.getIdNumber());
            contentStream.newLineAtOffset(-210, -25);
            contentStream.showText(formatDate(document.getBirthDate()));
            contentStream.newLineAtOffset(150, 0);
            contentStream.showText(document.getBirthPlace());
            contentStream.newLineAtOffset(-150, -25);
            contentStream.showText(formatDate(document.getIssueDate()));
            contentStream.newLineAtOffset(0, -25);
            contentStream.showText(formatDate(document.getDueDate()));
            contentStream.newLineAtOffset(0, -25);
            contentStream.showText(document.getIssuer());

            String mrzLine1 = "<".repeat(mrzLength);
            String mrzLine2 = formatMrzLine(document.getMrzLastName() + "<<" + document.getMrzFirstName(), mrzLength);
            String mrzLine3 = "<".repeat(mrzLength);
            contentStream.setFont(PDType1Font.COURIER, 21);

            contentStream.newLineAtOffset(-160, -55);
            contentStream.showText(mrzLine1);
            contentStream.newLineAtOffset(0, -25);
            contentStream.showText(mrzLine2);
            contentStream.newLineAtOffset(0, -25);
            contentStream.showText(mrzLine3);

            contentStream.endText();
            contentStream.close();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pdfDocument.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new PdfServiceException("Ошибка при генерации PDF", session);
        }

    }

    private byte[] loadImage(String imagePath, String imageName) {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(imagePath + imageName)) {
            if (stream == null) throw new PdfServiceException("Фоновое изображение " + imageName + " не найдено!", session);
            return stream.readAllBytes();
        } catch (IOException e) {
            throw new PdfServiceException("Ошибка при загрузке фонового изображения " + imageName, session);
        }
    }

    private String formatMrzLine(String name, int length) {
        String formatted = name.replace(" ", "<");
        return (formatted + "<".repeat(length)).substring(0, length);
    }

    private String formatDate(String rawDate) {
        if (rawDate == null || rawDate.length() != 8) {
            throw new PdfServiceException("Некорректный формат даты: " + rawDate, session);
        }
        return rawDate.substring(0, 2) + "." + rawDate.substring(2, 4) + "." + rawDate.substring(4);
    }
}