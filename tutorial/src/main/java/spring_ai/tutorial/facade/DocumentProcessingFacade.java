package spring_ai.tutorial.facade;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.fixup.processor.PDDocumentProcessor;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

@Component
@Slf4j
public class DocumentProcessingFacade {

    public String extractTextFromPdf(File pdfFile) {
        validatePdfFile(pdfFile);

        log.debug("PDF 텍스트 추출 시작: {}", pdfFile.getName());

        try (PDDocument document = PDDocument.load(pdfFile)) {
            log.debug("PDF 문서 로드 성공: {}페이지", document.getNumberOfPages());

            String extractedText = new PDFTextStripper().getText(document);

            log.debug("PDF 텍스트 추출 완료: {} 문자", extractedText.length());
            return extractedText;
        } catch (Exception e) {
            log.error("PDF 텍스트 추출 실패", e);
            throw new RuntimeException("PDF에서 텍스트 추출 실패",e);
        }
    }

    private void validatePdfFile(File pdfFile) {
        if (pdfFile == null) {
            throw new IllegalArgumentException("PDF 파일이 null입니다.");
        }

        if (!pdfFile.exists()) {
            throw new IllegalArgumentException("PDF 파일이 존재하지 않습니다: " + pdfFile.getAbsolutePath());
        }

        if (!pdfFile.isFile()) {
            throw new IllegalArgumentException("유효한 파일이 아닙니다: " + pdfFile.getAbsolutePath());
        }
    }
}
