package parser;
import model.Mission;
import java.io.IOException;

public interface Parser {
    Mission parse(String filePath) throws IOException;
    boolean supports(String extension);
}