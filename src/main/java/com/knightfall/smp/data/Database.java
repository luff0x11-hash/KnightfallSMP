package com.knightfall.smp.data;

import com.knightfall.smp.essence.Essence;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Stockage SQLite (database.db). Toutes les méthodes sont synchronisées sur une seule connexion. */
public final class Database {
    private final Connection conn;

    public Database(File file) throws SQLException, ClassNotFoundException {
        Class.forName("org.sqlite.JDBC");
        conn = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
        try (Statement s = conn.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS players(uuid TEXT PRIMARY KEY, name TEXT, essence TEXT,"
                    + " level INTEGER, energy INTEGER, kills INTEGER, deaths INTEGER, power INTEGER)");
        }
    }

    public synchronized PlayerData load(UUID uuid, String name, int startEnergy) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM players WHERE uuid=?")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                PlayerData d = new PlayerData(uuid, name, startEnergy);
                if (rs.next()) fill(d, rs);
                return d;
            }
        }
    }

    private void fill(PlayerData d, ResultSet rs) throws SQLException {
        d.essence = Essence.parse(rs.getString("essence"));
        d.level = rs.getInt("level"); d.energy = rs.getInt("energy");
        d.kills = rs.getInt("kills"); d.deaths = rs.getInt("deaths"); d.power = rs.getInt("power");
    }

    public synchronized void save(PlayerData d) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT OR REPLACE INTO players VALUES(?,?,?,?,?,?,?,?)")) {
            ps.setString(1, d.uuid.toString()); ps.setString(2, d.name);
            ps.setString(3, d.essence == null ? null : d.essence.name());
            ps.setInt(4, d.level); ps.setInt(5, d.energy); ps.setInt(6, d.kills);
            ps.setInt(7, d.deaths); ps.setInt(8, d.power);
            ps.executeUpdate();
        }
    }

    public synchronized List<PlayerData> top(int n) throws SQLException {
        List<PlayerData> out = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM players ORDER BY power DESC, kills DESC LIMIT ?")) {
            ps.setInt(1, n);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PlayerData d = new PlayerData(UUID.fromString(rs.getString("uuid")), rs.getString("name"), 0);
                    fill(d, rs); out.add(d);
                }
            }
        }
        return out;
    }

    public synchronized void deleteAll() throws SQLException {
        try (Statement s = conn.createStatement()) { s.executeUpdate("DELETE FROM players"); }
    }

    public synchronized void close() {
        try { conn.close(); } catch (SQLException ignored) { }
    }
}
