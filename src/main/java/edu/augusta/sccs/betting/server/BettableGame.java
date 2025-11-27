package edu.augusta.sccs.betting.server;

/**
 * Simple value object representing a game you can bet on.
 * You can adjust fields to match your protobuf messages.
 */
public class BettableGame {
    private final String id;
    private final String sportKey;
    private final String homeTeam;
    private final String awayTeam;
    private final String commenceTime;
    private final String rawJson; // full JSON for this game (optional)

    public BettableGame(
            String id,
            String sportKey,
            String homeTeam,
            String awayTeam,
            String commenceTime,
            String rawJson
    ) {
        this.id = id;
        this.sportKey = sportKey;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.commenceTime = commenceTime;
        this.rawJson = rawJson;
    }

    public String getId() {
        return id;
    }

    public String getSportKey() {
        return sportKey;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public String getCommenceTime() {
        return commenceTime;
    }

    public String getRawJson() {
        return rawJson;
    }

    @Override
    public String toString() {
        return "BettableGame{" +
                "id='" + id + '\'' +
                ", sportKey='" + sportKey + '\'' +
                ", homeTeam='" + homeTeam + '\'' +
                ", awayTeam='" + awayTeam + '\'' +
                ", commenceTime='" + commenceTime + '\'' +
                '}';
    }
}
