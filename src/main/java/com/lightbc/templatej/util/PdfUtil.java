package com.lightbc.templatej.util;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.font.FontProvider;
import lombok.extern.slf4j.Slf4j;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * PDF转换工具类
 */
@Slf4j
public class PdfUtil {

    /**
     * html内容转换成pdf
     *
     * @param savePath    pdf保存位置
     * @param htmlContent html文本内容
     * @return Boolean true-转换成功，false-转换失败
     */
    public static boolean htmlToPdf(String savePath, String htmlContent) {
        boolean b = false;
        PdfWriter writer = null;
        PdfDocument document = null;
        try {
            if (!FileUtil.exist(savePath)) {
                FileUtil.createFile(savePath);
            }
            writer = new PdfWriter(new FileOutputStream(savePath));
            document = new PdfDocument(writer);
            /*// 设置A4大小
            document.setDefaultPageSize(PageSize.A4);*/

            // 设置中文字体支持
            ConverterProperties prop = new ConverterProperties();
            FontProvider provider = new FontProvider();
            // 字体目录路径
            String fontDir = OsUtil.getFontsDir();
            if (StringUtil.isNotEmpty(fontDir)) {
                provider.addDirectory(fontDir);
            }
            prop.setFontProvider(provider);
            prop.setCharset(StringUtil.getDefaultCharset());

            // 转换成pdf
            HtmlConverter.convertToPdf(htmlContent, document, prop);
            b = true;
        } catch (Exception e) {
            log.error("Class:{},Html to Pdf error:{}" , PdfUtil.class.getName(), e.getMessage());
        } finally {
            try {
                if (document != null) {
                    document.close();
                }
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                log.error("Class:{},I/0 close error:{}" , PdfUtil.class.getName(), e.getMessage());
            }
            return b;
        }
    }

}
