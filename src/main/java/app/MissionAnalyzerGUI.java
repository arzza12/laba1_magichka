package app;

import model.Mission;
import parser.Parser;
import parser.ParserFactory;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class MissionAnalyzerGUI extends JFrame {

    private JTextField idField;
    private JTextField targetCurseField;
    private JTextField outcomeField;
    private JTextArea participantsArea;
    private JTextArea techniquesArea;

    public MissionAnalyzerGUI() {
        super("Анализатор миссий магов");
        initComponents();
    }

    private void initComponents() {
        // Настройки окна
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null); // По центру экрана
        setResizable(false);

        // Главная панель
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Заголовок
        JLabel title = new JLabel("Анализ миссии");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(20));

        // Кнопка открытия файла
        JButton openButton = new JButton("Открыть файл миссии");
        openButton.setFont(new Font("Arial", Font.PLAIN, 14));
        openButton.setMaximumSize(new Dimension(300, 40));
        openButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        openButton.addActionListener(e -> openFile());
        mainPanel.add(openButton);
        mainPanel.add(Box.createVerticalStrut(20));

        // Панель с полями
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new GridLayout(5, 2, 10, 10));
        fieldsPanel.setMaximumSize(new Dimension(500, 300));

        // ID миссии
        fieldsPanel.add(new JLabel("ID миссии:"));
        idField = new JTextField();
        idField.setEditable(false);
        fieldsPanel.add(idField);

        // Цель (проклятие)
        fieldsPanel.add(new JLabel("Цель (проклятие):"));
        targetCurseField = new JTextField();
        targetCurseField.setEditable(false);
        fieldsPanel.add(targetCurseField);

        // Итог
        fieldsPanel.add(new JLabel("Итог:"));
        outcomeField = new JTextField();
        outcomeField.setEditable(false);
        fieldsPanel.add(outcomeField);

        // Участники
        fieldsPanel.add(new JLabel("Участники:"));
        participantsArea = new JTextArea(3, 20);
        participantsArea.setEditable(false);
        participantsArea.setLineWrap(true);
        participantsArea.setWrapStyleWord(true);
        fieldsPanel.add(new JScrollPane(participantsArea));

        // Техники
        fieldsPanel.add(new JLabel("Техники:"));
        techniquesArea = new JTextArea(3, 20);
        techniquesArea.setEditable(false);
        techniquesArea.setLineWrap(true);
        techniquesArea.setWrapStyleWord(true);
        fieldsPanel.add(new JScrollPane(techniquesArea));

        mainPanel.add(fieldsPanel);

        add(mainPanel);
    }

    private void openFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Выберите файл миссии");

        // Фильтр файлов
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Файлы миссий (JSON, XML, TXT)", "json", "xml", "txt");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            loadMission(selectedFile.getAbsolutePath());
        }
    }

    private void loadMission(String filePath) {
        try {
            // Валидация
            ParserFactory.validateFile(filePath);

            // Выбор парсера
            Parser parser = ParserFactory.getParserForFile(filePath);

            // Парсинг
            Mission mission = parser.parse(filePath);

            // Отображение данных
            displayMission(mission);

            JOptionPane.showMessageDialog(this,
                    "✅ Миссия загружена успешно!",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException e) {
            showError("Ошибка: " + e.getMessage());
        } catch (Exception e) {
            showError("Ошибка парсинга: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayMission(Mission mission) {
        idField.setText(mission.getId());
        targetCurseField.setText(mission.getTargetCurse());
        outcomeField.setText(mission.getOutcome());

        participantsArea.setText(mission.getParticipants().isEmpty()
                ? "Нет данных"
                : String.join(", ", mission.getParticipants()));

        techniquesArea.setText(mission.getTechniques().isEmpty()
                ? "Нет данных"
                : String.join(", ", mission.getTechniques()));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "❌ Ошибка",
                JOptionPane.ERROR_MESSAGE);
    }

    // Точка входа для GUI
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MissionAnalyzerGUI gui = new MissionAnalyzerGUI();
            gui.setVisible(true);
        });
    }
}