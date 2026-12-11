package org.example.parser;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.example.model.Player;
import org.example.model.Position;
import org.example.model.Team;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class CsvPlayerParser {

    private final Map<String, Team> teams = new LinkedHashMap<>();
    private final Map<String, Position> positions = new LinkedHashMap<>();
    private final List<Player> players = new ArrayList<>();

    public void parse(String path) throws IOException, CsvValidationException {
        try (CSVReader reader = new CSVReader(new FileReader(path, StandardCharsets.UTF_8))) {
            reader.readNext();
            String[] row;
            while ((row = reader.readNext()) != null) {
                if (row.length < 6) {
                    continue;
                }
                String name = clean(row[0]);
                String teamCode = clean(row[1]);
                String positionName = clean(row[2]);
                int height = Integer.parseInt(clean(row[3]));
                int weight = Integer.parseInt(clean(row[4]));
                double age = Double.parseDouble(clean(row[5]));

                Team team = teams.computeIfAbsent(teamCode, Team::new);
                Position position = positions.computeIfAbsent(positionName, Position::new);

                Player player = new Player(name, team, position, height, weight, age);
                team.getPlayers().add(player);
                position.getPlayers().add(player);
                players.add(player);
            }
        }
    }

    private String clean(String value) {
        return value.replace("\"", "").trim();
    }

    public Collection<Team> getTeams() {
        return teams.values();
    }

    public Collection<Position> getPositions() {
        return positions.values();
    }

    public List<Player> getPlayers() {
        return players;
    }
}