package org.example.db;
import org.example.model.Player;
import org.example.model.Position;
import org.example.model.Team;
import org.example.model.TeamStats;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.Collection;
import java.util.List;
public class DataRepository {

    public void saveAll(Collection<Team> teams, Collection<Position> positions, Collection<Player> players) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            teams.forEach(session::persist);
            positions.forEach(session::persist);
            players.forEach(session::persist);
            tx.commit();
        }
    }

    public List<TeamStats> getTeamStats() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select new org.example.model.TeamStats(t.code, avg(p.height), avg(p.weight), avg(p.age)) " +
                            "from Player p join p.team t " + "group by t.code " + "order by t.code", TeamStats.class).list();
        }
    }

    public List<Object[]> getAverageAgeByTeam() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createNativeQuery(
                    "SELECT t.code, ROUND(AVG(p.age), 2) AS avg_age " + "FROM players p JOIN teams t ON p.team_id = t.id " + "GROUP BY t.code " +
                            "ORDER BY avg_age DESC", Object[].class).list();
        }
    }

    public TeamStats getTallestTeam() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select new org.example.model.TeamStats(t.code, avg(p.height), avg(p.weight), avg(p.age)) " +
                                    "from Player p join p.team t " + "group by t.code " + "order by avg(p.height) desc", TeamStats.class)
                    .setMaxResults(1)
                    .uniqueResult();
        }
    }

    public List<Player> getTopTallestPlayers(String teamCode, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Player p join fetch p.team t join fetch p.position " + "where t.code = :code " + "order by p.height desc, p.weight desc, p.name", Player.class)
                    .setParameter("code", teamCode).setMaxResults(limit).list();
        }
    }

    public List<TeamStats> getTeamsByHeightAndWeight(double minHeight, double maxHeight,
                                                     double minWeight, double maxWeight) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select new org.example.model.TeamStats(t.code, avg(p.height), avg(p.weight), avg(p.age)) " +
                                    "from Player p join p.team t " + "group by t.code " + "having avg(p.height) between :minH and :maxH " +
                                    "and avg(p.weight) between :minW and :maxW " + "order by avg(p.age) desc", TeamStats.class)
                    .setParameter("minH", minHeight).setParameter("maxH", maxHeight)
                    .setParameter("minW", minWeight).setParameter("maxW", maxWeight).list();
        }
    }
}