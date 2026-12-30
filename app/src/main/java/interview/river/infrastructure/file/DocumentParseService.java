package interview.river.infrastructure.file;

import interview.river.common.exception.BusinessException;
import interview.river.common.exception.ErrorCode;
import interview.river.common.log.ErrorLogSanitizer;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.apache.tika.extractor.EmbeddedDocumentExtractor;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.parser.pdf.PDFParserConfig;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @author River
 */
@Slf4j
@Service
public class DocumentParseService {

    private static final int MAX_TEXT_LENGTH = 5 * 1024 * 1024;

    private final TextCleaningService textCleaningService;
    private final ThreadPoolExecutor parseExecutor;
    private final DocumentParseProperties properties;

    public DocumentParseService(
            TextCleaningService textCleaningService,
            @Qualifier("documentParseExecutor") ThreadPoolExecutor parseExecutor,
            DocumentParseProperties properties
    ) {
        this.textCleaningService = textCleaningService;
        this.parseExecutor = parseExecutor;
        this.properties = properties;
    }

    public String parseContent(MultipartFile file) {
        if (file.isEmpty() || file.getSize() == 0) {
            return "";
        }
        try {
            // 1: Tika 第一次文本解析
            String content = parseWithTimeout(file.getBytes());

            // 2: 自定义方法 第二次文本解析
            String textCleaningResponse = textCleaningService.cleanText(content);
            return textCleaningResponse;
        } catch (BusinessException e) {
            throw e;
        } catch (IOException e) {
            log.error("文件读取失败: {}", ErrorLogSanitizer.summarize(e), ErrorLogSanitizer.forLogging(e));
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件读取失败");
        }
    }

    private String parseWithTimeout(byte[] fileBytes) {
        var future = parseExecutor.submit(() -> {
            try (InputStream inputStream = new ByteArrayInputStream(fileBytes)) {
                return parseContent(inputStream);
            }
        });
        try {
            return future.get(properties.getTimeout().toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件解析超时，请检查文件内容");
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件解析被中断");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("文件解析失败: {}", ErrorLogSanitizer.summarize(cause), ErrorLogSanitizer.forLogging(cause));
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "文件解析失败");
        }
    }

    private String parseContent(InputStream inputStream) throws IOException, TikaException, SAXException {
        // 1. 自动检测解析器——根据文件内容选择 PDFBox、POI 等
        AutoDetectParser parser = new AutoDetectParser();

        // 2. 限制最大文本长度（5MB），防止 OOM
        BodyContentHandler handler = new BodyContentHandler(MAX_TEXT_LENGTH);
        Metadata metadata = new Metadata();
        ParseContext context = new ParseContext();

        // 3. 禁用嵌入文档提取——跳过图片、附件
        context.set(Parser.class, parser);
        context.set(EmbeddedDocumentExtractor.class, new NoOpEmbeddedDocumentExtractor());

        // 4. PDF 专用配置：关闭内嵌图片提取，按坐标排序
        PDFParserConfig pdfConfig = new PDFParserConfig();
        pdfConfig.setExtractInlineImages(false);
        pdfConfig.setSortByPosition(true);
        context.set(PDFParserConfig.class, pdfConfig);
        parser.parse(inputStream, handler, metadata, context);

        return handler.toString();
    }
}
