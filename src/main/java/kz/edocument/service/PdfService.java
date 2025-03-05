package kz.edocument.service;

import jakarta.annotation.PostConstruct;
import kz.edocument.dto.VerigramDocumentDto;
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
    //ToDo Разветвить метод в зависимости от типа документа, подставлять базу документа
    //ToDo Поменять выбрасываемые исключения на свои и добавить обработчик
    //ToDo Поменять названия файлов на переменные окружения
    private byte[] idBackgroundImageBytes;
    private PDImageXObject frpBackgroundImage;
    private PDImageXObject passportBackgroundImage;
    private static final String FILE_DIR = "images/";
    private final String idBackgroundImagePath = "ID_template.jpg";
    private final String frpBackgroundImagePath = "FRP_template.png";
    private final String passportBackgroundImagePath = "";
    private final int mrzLength = 36;

    @PostConstruct
    public void loadBackgroundImages() {
        try (InputStream idImageStream = getClass().getClassLoader().getResourceAsStream(FILE_DIR + idBackgroundImagePath)) {
            if (idImageStream == null) {
                throw new RuntimeException("Фоновое изображение для ID не найдено!");
            }
            this.idBackgroundImageBytes = idImageStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке фонового изображения для ID", e);
        }
    }
    public byte[] createDocument(VerigramDocumentDto document) {
        int docType = Integer.parseInt(document.getDocType());
        switch (docType) {
            case 1:
                log.info("Тип полученного документа - 1");
                return createPdfId(document);
            case 33:
                //ToDo получение фона FRP
                log.info("Тип полученного документа - 33");
                return createPdfFrp(document);
            case 43:
                //ToDo получение фона PASSPORT
                log.info("Тип полученного документа - 43");
                return createPdfPassport(document);
            default:
                throw new RuntimeException("Ошибка при определении типа документа");
        }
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
            throw new RuntimeException("Ошибка при генерации PDF", e);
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
            throw new RuntimeException("Ошибка при генерации PDF", e);
        }
    }

    public byte[] createPdfPassport(VerigramDocumentDto document) {
        try (PDDocument pdfDocument = new PDDocument()) {
            //ToDo Дописать подбор картинки passport и наложение инфы

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pdfDocument.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при генерации PDF", e);
        }

    }

    private byte[] loadImage(String imagePath, String imageName) {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(FILE_DIR + imagePath)) {
            if (stream == null) throw new RuntimeException("Фоновое изображение " + imageName + " не найдено!");
            return stream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке фонового изображения " + imageName, e);
        }
    }

    private String formatMrzLine(String name, int length) {
        String formatted = name.replace(" ", "<"); // Пробелы меняем на `<`
        return (formatted + "<".repeat(length)).substring(0, length); // Обрезаем до нужной длины
    }

    public static String formatDate(String rawDate) {
        if (rawDate == null || rawDate.length() != 8) {
            throw new IllegalArgumentException("Некорректный формат даты: " + rawDate);
        }
        return rawDate.substring(0, 2) + "." + rawDate.substring(2, 4) + "." + rawDate.substring(4);
    }
}