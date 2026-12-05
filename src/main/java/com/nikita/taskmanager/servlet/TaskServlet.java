package com.nikita.taskmanager.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nikita.taskmanager.dao.TaskDAO;
import com.nikita.taskmanager.model.Task;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@WebServlet("/api/tasks/*")
public class TaskServlet extends HttpServlet {
    private final TaskDAO dao = new TaskDAO();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path=req.getPathInfo();
            if(path==null || "/".equals(path)) {
                String status=req.getParameter("status"), priority=req.getParameter("priority");
                if(!validFilter(status, new String[]{"Pending","In Progress","Completed"}) ||
                   !validFilter(priority, new String[]{"Low","Medium","High"})) { error(resp,400,"Invalid filter value"); return; }
                mapper.writeValue(resp.getOutputStream(), dao.findAll(req.getParameter("search"),status,priority));
            } else {
                int id=parseId(path); Task t=dao.findById(id);
                if(t==null){ error(resp,404,"Task not found"); return; }
                mapper.writeValue(resp.getOutputStream(),t);
            }
        } catch(IllegalArgumentException e){ error(resp,400,"Invalid task ID"); }
          catch(SQLException e){ getServletContext().log("Database error",e); error(resp,500,"Database error. Check database configuration."); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Task t=mapper.readValue(req.getInputStream(),Task.class);
            String problem=validate(t); if(problem!=null){error(resp,400,problem);return;}
            int id=dao.insert(t); resp.setStatus(201); mapper.writeValue(resp.getOutputStream(),Map.of("id",id,"message","Task created"));
        } catch(Exception e){ handle(e,resp); }
    }
    @Override protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int id=parseId(req.getPathInfo()); Task t=mapper.readValue(req.getInputStream(),Task.class);
            String problem=validate(t); if(problem!=null){error(resp,400,problem);return;}
            if(!dao.update(id,t)){error(resp,404,"Task not found");return;}
            mapper.writeValue(resp.getOutputStream(),Map.of("message","Task updated"));
        } catch(Exception e){ handle(e,resp); }
    }
    @Override protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int id=parseId(req.getPathInfo());
            if(!dao.delete(id)){error(resp,404,"Task not found");return;}
            mapper.writeValue(resp.getOutputStream(),Map.of("message","Task deleted"));
        } catch(Exception e){ handle(e,resp); }
    }
    private int parseId(String path){ if(path==null || !path.matches("/\\d+")) throw new IllegalArgumentException(); return Integer.parseInt(path.substring(1)); }
    private boolean validFilter(String value,String[] allowed){ return value==null || value.isBlank() || Arrays.asList(allowed).contains(value); }
    private String validate(Task t) {
        if(t==null || t.getTitle()==null || t.getTitle().isBlank()) return "Title is required";
        if(t.getTitle().trim().length()>120) return "Title must be 120 characters or less";
        if(t.getStatus()==null || !Arrays.asList("Pending","In Progress","Completed").contains(t.getStatus())) return "Invalid status";
        if(t.getPriority()==null || !Arrays.asList("Low","Medium","High").contains(t.getPriority())) return "Invalid priority";
        try { LocalDate.parse(t.getDueDate()); } catch(Exception e){ return "Due date must be in YYYY-MM-DD format"; }
        return null;
    }
    private void handle(Exception e,HttpServletResponse resp) throws IOException {
        if(e instanceof IllegalArgumentException){error(resp,400,"Invalid task ID or request data");}
        else if(e instanceof SQLException){getServletContext().log("Database error",e);error(resp,500,"Database error. Check database configuration.");}
        else {getServletContext().log("Request error",e);error(resp,400,"Invalid JSON or request");}
    }
    private void error(HttpServletResponse resp,int code,String message) throws IOException {
        resp.setStatus(code); mapper.writeValue(resp.getOutputStream(),Map.of("error",message));
    }
    @Override public void init(){ getServletContext().log("Task Manager API initialized"); }
}