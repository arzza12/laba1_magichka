package model;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
@JacksonXmlRootElement(localName = "mission")
    public class Mission {
        private String id;
        private String targetCurse;
        private String outcome;
        private List<String> participants;
        private List<String> techniques;

        // Конструктор по умолчанию (нужен для некоторых библиотек)
        public Mission() {
            this.participants = new ArrayList<>();
            this.techniques = new ArrayList<>();
        }

        // Конструктор с параметрами (для удобства создания)
        public Mission(String id, String targetCurse, String outcome) {
            this.id = id;
            this.targetCurse = targetCurse;
            this.outcome = outcome;
            this.participants = new ArrayList<>();
            this.techniques = new ArrayList<>();
        }

        // Геттеры и Сеттеры (нажмите Alt+Insert в IntelliJ для автогенерации)
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getTargetCurse() { return targetCurse; }
        public void setTargetCurse(String targetCurse) { this.targetCurse = targetCurse; }

        public String getOutcome() { return outcome; }
        public void setOutcome(String outcome) { this.outcome = outcome; }

        public List<String> getParticipants() { return participants; }
        public void setParticipants(List<String> participants) { this.participants = participants; }

        public List<String> getTechniques() { return techniques; }
        public void setTechniques(List<String> techniques) { this.techniques = techniques; }

        // Метод для красивого вывода (поможет на этапе тестирования)
        @Override
        public String toString() {
            return "Mission{" +
                    "id='" + id + '\'' +
                    ", targetCurse='" + targetCurse + '\'' +
                    ", outcome='" + outcome + '\'' +
                    ", participants=" + participants +
                    ", techniques=" + techniques +
                    '}';
        }
    }
