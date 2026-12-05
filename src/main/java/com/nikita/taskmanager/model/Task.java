package com.nikita.taskmanager.model;

public class Task {
    private int id;
    private String title, description, status, priority, dueDate;
    public Task() {}
    public int getId(){ return id; } public void setId(int id){ this.id=id; }
    public String getTitle(){ return title; } public void setTitle(String title){ this.title=title; }
    public String getDescription(){ return description; } public void setDescription(String description){ this.description=description; }
    public String getStatus(){ return status; } public void setStatus(String status){ this.status=status; }
    public String getPriority(){ return priority; } public void setPriority(String priority){ this.priority=priority; }
    public String getDueDate(){ return dueDate; } public void setDueDate(String dueDate){ this.dueDate=dueDate; }
}