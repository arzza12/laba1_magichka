package parser;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import model.Mission;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class JsonParser implements Parser {

    private static final Gson gson = new Gson();

    @Override
    public Mission parse(String filePath) throws IOException {
        String content = Files.readString(Paths.get(filePath));
        JsonObject json = gson.fromJson(content, JsonObject.class);

        Mission mission = new Mission();

        // Извлекаем id (может быть "missionId" или "id")
        mission.setId(getAsString(json, "missionId"));
        if (mission.getId().isEmpty()) {
            mission.setId(getAsString(json, "id"));
        }

        // Извлекаем targetCurse (может быть просто строкой или объектом curse.name)
        String targetCurse = getAsString(json, "targetCurse");
        if (targetCurse.isEmpty() && json.has("curse")) {
            JsonObject curseObj = json.getAsJsonObject("curse");
            targetCurse = curseObj.has("name") ? curseObj.get("name").getAsString() : "";
        }
        mission.setTargetCurse(targetCurse);

        // Извлекаем outcome (может быть "outcome" или "result")
        String outcome = getAsString(json, "outcome");
        if (outcome.isEmpty()) {
            outcome = getAsString(json, "result");
        }
        mission.setOutcome(outcome);

        // Извлекаем participants (может быть "participants" или "sorcerers")
        List<String> participants = new ArrayList<>();
        if (json.has("participants")) {
            participants = parseStringArray(json, "participants");
        } else if (json.has("sorcerers")) {
            participants = parseObjectArray(json, "sorcerers", "name");
        }
        mission.setParticipants(participants);

        // Извлекаем techniques (массив объектов или строк)
        List<String> techniques = new ArrayList<>();
        if (json.has("techniques")) {
            if (json.get("techniques").isJsonArray()) {
                JsonArray arr = json.getAsJsonArray("techniques");
                if (arr.size() > 0 && arr.get(0).isJsonObject()) {
                    // Массив объектов - берем поле "name"
                    techniques = parseObjectArray(json, "techniques", "name");
                } else {
                    // Массив строк
                    techniques = parseStringArray(json, "techniques");
                }
            }
        }
        mission.setTechniques(techniques);

        return mission;
    }

    private String getAsString(JsonObject json, String field) {
        if (json.has(field) && !json.get(field).isJsonNull()) {
            try {
                return json.get(field).getAsString();
            } catch (Exception e) {
                return "";
            }
        }
        return "";
    }

    // Для массива строк
    private List<String> parseStringArray(JsonObject json, String field) {
        List<String> result = new ArrayList<>();
        if (json.has(field) && json.get(field).isJsonArray()) {
            JsonArray arr = json.getAsJsonArray(field);
            for (var elem : arr) {
                try {
                    result.add(elem.getAsString());
                } catch (Exception e) {
                    // Пропускаем элементы, которые не строки
                }
            }
        }
        return result;
    }

    // Для массива объектов (извлекаем указанное поле)
    private List<String> parseObjectArray(JsonObject json, String field, String subField) {
        List<String> result = new ArrayList<>();
        if (json.has(field) && json.get(field).isJsonArray()) {
            JsonArray arr = json.getAsJsonArray(field);
            for (var elem : arr) {
                if (elem.isJsonObject()) {
                    JsonObject obj = elem.getAsJsonObject();
                    if (obj.has(subField)) {
                        try {
                            result.add(obj.get(subField).getAsString());
                        } catch (Exception e) {
                            // Пропускаем
                        }
                    }
                }
            }
        }
        return result;
    }

    @Override
    public boolean supports(String extension) {
        return "json".equals(extension);
    }
}