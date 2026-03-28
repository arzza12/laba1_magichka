package parser;

import model.Mission;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class XmlParser implements Parser {

    @Override
    public Mission parse(String filePath) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new File(filePath));
            doc.getDocumentElement().normalize();

            Mission mission = new Mission();

            // Простые поля
            mission.setId(getTextContent(doc, "missionId"));
            if (mission.getId().isEmpty()) {
                mission.setId(getTextContent(doc, "id"));
            }

            mission.setOutcome(getTextContent(doc, "outcome"));

            // Вложенный объект curse
            String targetCurse = getTextContent(doc, "curse/name");
            if (targetCurse.isEmpty()) {
                targetCurse = getTextContent(doc, "targetCurse");
            }
            mission.setTargetCurse(targetCurse);

            // Массив sorcerers → participants
            List<String> participants = extractElements(doc, "sorcerers/sorcerer", "name");
            if (participants.isEmpty()) {
                participants = extractElements(doc, "participants/participant", null);
            }
            mission.setParticipants(participants);

            // Массив techniques → названия техник
            List<String> techniques = extractElements(doc, "techniques/technique", "name");
            if (techniques.isEmpty()) {
                techniques = extractElements(doc, "techniques/technique", null);
            }
            mission.setTechniques(techniques);

            return mission;

        } catch (Exception e) {
            throw new IOException("Ошибка парсинга XML: " + e.getMessage(), e);
        }
    }

    /**
     * Получает текстовое содержимое элемента по пути (поддерживает вложенность через /)
     */
    private String getTextContent(Document doc, String path) {
        String[] parts = path.split("/");
        NodeList nodes = doc.getElementsByTagName(parts[0]);

        if (nodes.getLength() == 0) {
            return "";
        }

        Element current = (Element) nodes.item(0);

        for (int i = 1; i < parts.length; i++) {
            NodeList childNodes = current.getElementsByTagName(parts[i]);
            if (childNodes.getLength() == 0) {
                return "";
            }
            current = (Element) childNodes.item(0);
        }

        return current.getTextContent().trim();
    }

    /**
     * Извлекает список элементов по пути к родительскому узлу
     * Если childTag != null извлекает содержимое дочернего тега
     * Если childTag == null  текстовое содержимое самого элемента
     */
    private List<String> extractElements(Document doc, String parentPath, String childTag) {
        List<String> result = new ArrayList<>();

        String[] parts = parentPath.split("/");
        NodeList parentNodes = doc.getElementsByTagName(parts[0]);

        if (parentNodes.getLength() == 0) {
            return result;
        }

        Element parent = (Element) parentNodes.item(0);
        String childName = parts[1];

        NodeList items = parent.getElementsByTagName(childName);

        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);

            if (childTag != null) {
                NodeList childNodes = item.getElementsByTagName(childTag);
                if (childNodes.getLength() > 0) {
                    result.add(childNodes.item(0).getTextContent().trim());
                }
            } else {
                result.add(item.getTextContent().trim());
            }
        }

        return result;
    }

    @Override
    public boolean supports(String extension) {
        return "xml".equals(extension);
    }
}