package db;

import model.Task;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Unit VI - JDBC
public class DBConnection {
    // Using SQLite (no server needed — perfect for college projects)
    private static final String URL = "jdbc:sqlite:studytasks.db";
    private Connection conn;

    public void connect() {
        try {
            conn = DriverManager.getConnection(URL);
            System.out.println("Database connected.");
            createTables();
        } catch (SQLException e) {
            System.out.println("DB connection failed: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY,
                    title TEXT NOT NULL,
                    subject TEXT,
                    due_date TEXT,
                    priority TEXT,
                    completed INTEGER DEFAULT 0
                )""";
        conn.createStatement().execute(sql);
    }

    // JDBC - Insert task
    public void insertTask(Task task) {
        String sql = "INSERT OR REPLACE INTO tasks VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, task.getId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getSubject());
            ps.setString(4, task.getDueDate().toString());
            ps.setString(5, task.getPriority());
            ps.setInt(6, task.isCompleted() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Insert failed: " + e.getMessage());
        }
    }

    // JDBC - Read all tasks
    public List<Task> fetchAllTasks() {
        List<Task> tasks = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM tasks")) {
            while (rs.next()) {
                Task t = new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("subject"),
                        LocalDate.parse(rs.getString("due_date")),
                        rs.getString("priority")
                );
                t.setCompleted(rs.getInt("completed") == 1);
                tasks.add(t);
            }
        } catch (SQLException e) {
            System.out.println("Fetch failed: " + e.getMessage());
        }
        return tasks;
    }

    public void close() {
        try { if (conn != null) conn.close(); }
        catch (SQLException e) { System.out.println("Close failed."); }
    }
}