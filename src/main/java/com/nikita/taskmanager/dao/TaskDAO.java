package com.nikita.taskmanager.dao;

import com.nikita.taskmanager.model.Task;
import com.nikita.taskmanager.util.DBUtil;
import java.sql.*;
import java.util.*;
//import java.util.Date;
import java.sql.Date;


public class TaskDAO {
    private Task map(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setId(rs.getInt("id")); t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description")); t.setStatus(rs.getString("status"));
        t.setPriority(rs.getString("priority")); t.setDueDate(rs.getDate("due_date").toString());
        return t;
    }
    public List<Task> findAll(String search, String status, String priority) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM tasks WHERE 1=1");
        List<String> args = new ArrayList<>();
        if (search != null && !search.isBlank()) { sql.append(" AND title LIKE ?"); args.add("%"+search.trim()+"%"); }
        if (status != null && !status.isBlank()) { sql.append(" AND status=?"); args.add(status); }
        if (priority != null && !priority.isBlank()) { sql.append(" AND priority=?"); args.add(priority); }
        sql.append(" ORDER BY id DESC");
        try (Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql.toString())) {
            for(int i=0;i<args.size();i++) ps.setString(i+1,args.get(i));
            try(ResultSet rs=ps.executeQuery()) { List<Task> list=new ArrayList<>(); while(rs.next()) list.add(map(rs)); return list; }
        }
    }
    public Task findById(int id) throws SQLException {
        try(Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM tasks WHERE id=?")) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){ return rs.next()?map(rs):null; }
        }
    }
    public int insert(Task t) throws SQLException {
        String sql="INSERT INTO tasks(title,description,status,priority,due_date) VALUES(?,?,?,?,?)";
        try(Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            bind(ps,t); ps.executeUpdate(); try(ResultSet keys=ps.getGeneratedKeys()){ if(keys.next()) return keys.getInt(1); }
        } return 0;
    }
    public boolean update(int id, Task t) throws SQLException {
        String sql="UPDATE tasks SET title=?,description=?,status=?,priority=?,due_date=? WHERE id=?";
        try(Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            bind(ps,t); ps.setInt(6,id); return ps.executeUpdate()>0;
        }
    }
    public boolean delete(int id) throws SQLException {
        try(Connection c=DBUtil.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM tasks WHERE id=?")) {
            ps.setInt(1,id); return ps.executeUpdate()>0;
        }
    }
    private void bind(PreparedStatement ps, Task t) throws SQLException {
        ps.setString(1,t.getTitle().trim()); ps.setString(2,t.getDescription());
        ps.setString(3,t.getStatus()); ps.setString(4,t.getPriority()); ps.setDate(5,Date.valueOf(t.getDueDate()));
    }
}