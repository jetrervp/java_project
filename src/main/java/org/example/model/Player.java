package org.example.model;
import jakarta.persistence.*;
@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "team_id")
    private Team team;

    @ManyToOne(optional = false)
    @JoinColumn(name = "position_id")
    private Position position;

    @Column(name = "height_inches")
    private int height;

    @Column(name = "weight_lbs")
    private int weight;

    @Column(name = "age")
    private double age;

    public Player() {
    }
    public Player(String name, Team team, Position position, int height, int weight, double age) {
        this.name = name;
        this.team = team;
        this.position = position;
        this.height = height;
        this.weight = weight;
        this.age = age;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Team getTeam() {
        return team;
    }
    public Position getPosition() {
        return position;
    }
    public int getHeight() {
        return height;
    }
    public int getWeight() {
        return weight;
    }
    public double getAge() {
        return age;
    }
    @Override
    public String toString() {
        return String.format("%-22s %-5s %-18s %3d in  %3d lbs  %5.2f лет",
                name, team.getCode(), position.getName(), height, weight, age);
    }
}