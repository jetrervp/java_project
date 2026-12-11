package org.example;
import org.example.chart.ChartBuilder;
import org.example.db.DataRepository;
import org.example.db.HibernateUtil;
import org.example.model.Player;
import org.example.model.TeamStats;
import org.example.parser.CsvPlayerParser;
import org.jfree.chart.JFreeChart;
import java.awt.*;
import java.util.List;

public class Main {

    public static void main(String[] args) throws Exception {
        String csvPath = args.length > 0 ? args[0] : "data/players.csv";

        CsvPlayerParser parser = new CsvPlayerParser();
        parser.parse(csvPath);
        System.out.println("Прочитано из CSV: игроков " + parser.getPlayers().size()
                + ", команд " + parser.getTeams().size()
                + ", позиций " + parser.getPositions().size());

        DataRepository repository = new DataRepository();
        repository.saveAll(parser.getTeams(), parser.getPositions(), parser.getPlayers());
        System.out.println("Данные сохранены в базу baseball.db");

        System.out.println();
        System.out.println("Средние показатели по командам");
        repository.getTeamStats().forEach(System.out::println);

        System.out.println();
        System.out.println("Средний возраст в командах");
        List<Object[]> avgAge = repository.getAverageAgeByTeam();
        for (Object[] row : avgAge) {
            System.out.printf("%-5s %.2f лет%n", row[0], ((Number) row[1]).doubleValue());
        }

        ChartBuilder chartBuilder = new ChartBuilder();
        JFreeChart chart = chartBuilder.buildBarChart(
                "Средний возраст игроков по командам", "Команда", "Средний возраст, лет",
                "Средний возраст", avgAge, 25);
        chartBuilder.saveAsPng(chart, "screenshots/average_age_chart.png");
        System.out.println("График сохранён: screenshots/average_age_chart.png");

        System.out.println();
        System.out.println("Команда с самым высоким средним ростом ");
        TeamStats tallest = repository.getTallestTeam();
        System.out.println(tallest);
        System.out.println("5 самых высоких игроков команды " + tallest.team() + ":");
        List<Player> top5 = repository.getTopTallestPlayers(tallest.team(), 5);
        for (int i = 0; i < top5.size(); i++) {
            System.out.println((i + 1) + ". " + top5.get(i));
        }

        System.out.println();
        System.out.println("Рост 74-78 in, вес 190-210 lbs, самый высокий средний возраст");
        List<TeamStats> filtered = repository.getTeamsByHeightAndWeight(74, 78, 190, 210);
        if (filtered.isEmpty()) {
            System.out.println("Подходящих команд нет");
        } else {
            System.out.println("Подходящие команды (по убыванию возраста):");
            filtered.forEach(t -> System.out.println("  " + t));
            System.out.println("Ответ: " + filtered.get(0).team()
                    + String.format(" (средний возраст %.2f лет)", filtered.get(0).avgAge()));
        }

        HibernateUtil.shutdown();

        if (!GraphicsEnvironment.isHeadless()) {
            chartBuilder.show(chart, "Средний возраст по командам");
        }
    }
}