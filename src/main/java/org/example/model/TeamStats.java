package org.example.model;

public record TeamStats(String team, double avgHeight, double avgWeight, double avgAge) {

    @Override
    public String toString() {
        return String.format("%-5s рост %.2f in, вес %.2f lbs, возраст %.2f лет",
                team, avgHeight, avgWeight, avgAge);
    }
}