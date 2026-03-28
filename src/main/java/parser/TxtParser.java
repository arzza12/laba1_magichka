package parser;

import model.Mission;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

public class TxtParser implements Parser {

    @Override
    public Mission parse(String filePath) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filePath));
        Mission mission = new Mission();

        // Временные структуры для сбора данных
        Map<Integer, Map<String, String>> sorcerers = new HashMap<>();
        Map<Integer, Map<String, String>> techniques = new HashMap<>();
        Map<String, String> curse = new HashMap<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || !line.contains(":")) continue;

            String[] parts = line.split(":", 2);
            String key = parts[0].trim();
            String value = parts[1].trim();


            if (key.equals("missionId")) {
                mission.setId(value);
            } else if (key.equals("outcome")) {
                mission.setOutcome(value);
            }

            else if (key.startsWith("curse.")) {
                String field = key.substring(6);
                if (field.equals("name")) {
                    mission.setTargetCurse(value);
                }
                curse.put(field, value);
            }
            // Массив
            else if (key.startsWith("sorcerer[")) {
                parseArrayField(key, value, sorcerers);
            }
            // Массив techniques
            else if (key.startsWith("technique[")) {
                parseArrayField(key, value, techniques);
            }
        }

        // Извлекаем имена магов
        List<String> participants = sorcerers.values().stream()
                .map(m -> m.get("name"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        mission.setParticipants(participants);

        // названия техник
        List<String> techniqueNames = techniques.values().stream()
                .map(m -> m.get("name"))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        mission.setTechniques(techniqueNames);

        return mission;
    }


    private void parseArrayField(String key, String value, Map<Integer, Map<String, String>> collection) {
        Pattern pattern = Pattern.compile("\\w+\\[(\\d+)\\]\\.(.+)");
        Matcher matcher = pattern.matcher(key);

        if (matcher.matches()) {
            int index = Integer.parseInt(matcher.group(1));
            String field = matcher.group(2);

            collection.computeIfAbsent(index, k -> new HashMap<>())
                    .put(field, value);
        }
    }

    @Override
    public boolean supports(String extension) {
        return "txt".equals(extension);
    }
}