package parser;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class ParserFactory {

    private static final List<Parser> PARSERS = Arrays.asList(
            new JsonParser(),
            new XmlParser(),
            new TxtParser()
    );

    public static Parser getParserForFile(String filePath) {
        String extension = getExtension(filePath).toLowerCase();
        return PARSERS.stream()
                .filter(p -> p.supports(extension))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Неподдерживаемый формат: " + extension));
    }

    private static String getExtension(String filePath) {
        int idx = filePath.lastIndexOf('.');
        return (idx == -1) ? "" : filePath.substring(idx + 1);
    }

    // Валидация существования файла
    public static void validateFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("Файл не найден: " + filePath);
        }
        if (!file.canRead()) {
            throw new IllegalArgumentException("Файл недоступен для чтения: " + filePath);
        }
    }
}