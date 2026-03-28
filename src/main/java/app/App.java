package app;

import model.Mission;
import parser.Parser;
import parser.ParserFactory;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("🔮 Анализатор миссий запущен!\n");

        Scanner scanner = new Scanner(System.in);
        System.out.print("Путь к файлу: ");
        String path = scanner.nextLine().trim();

        try {
            ParserFactory.validateFile(path);
            Parser parser = ParserFactory.getParserForFile(path);
            Mission mission = parser.parse(path);
            printMission(mission);
        } catch (IllegalArgumentException e) {
            System.err.println("❌ " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Ошибка парсинга: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private static void printMission(Mission m) {
        System.out.println("\n📋 МИССИЯ: " + m.getId());
        System.out.println("─".repeat(40));
        System.out.println("Цель: " + m.getTargetCurse());
        System.out.println("Итог: " + m.getOutcome());
        if (!m.getParticipants().isEmpty())
            System.out.println("Участники: " + String.join(", ", m.getParticipants()));
        if (!m.getTechniques().isEmpty())
            System.out.println("Техники: " + String.join(", ", m.getTechniques()));
        System.out.println("─".repeat(40));
    }
}