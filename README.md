# Task Manager – Java, JDBC, Servlet and MySQL

A simple full-stack task management application implementing create, read, update, delete, title search, status/priority filters, and delete confirmation.

## Technology
- Java 17+ (tested design for Java 17+)
- Jakarta Servlet 6 / Apache Tomcat 10.1
- JDBC / MySQL 8+
- HTML, CSS, JavaScript
- Maven WAR project

## Requirements
- JDK 17 or newer
- Eclipse IDE for Enterprise Java and Web Developers (or Eclipse with Maven support)
- Apache Tomcat 10.1
- MySQL Server
- Maven (or Eclipse Maven integration)

## Database setup
1. Open MySQL Workbench.
2. Open `database/schema.sql`.
3. Execute the complete script.
4. Update the database credentials in `DBUtil.java`, or set environment variables:
   - `TASK_DB_URL` (optional; default is localhost task_manager)
   - `TASK_DB_USER` (default root)
   - `TASK_DB_PASSWORD` (your MySQL password)

Never commit real database passwords to a public repository.

## Import into Eclipse
1. Extract the ZIP.
2. Eclipse: File > Import > Maven > Existing Maven Projects.
3. Browse to the extracted `TaskManager-Java-JDBC` folder.
4. Select `pom.xml`, then Finish.
5. Wait for Maven dependencies to download.
6. Right-click project > Run As > Maven build... and enter `clean package`.
7. Confirm `target/TaskManager.war` is created.
8. Add Tomcat 10.1 in the Servers view (Window > Show View > Servers; New > Server).
9. Add the TaskManager project to Tomcat and start the server.
10. Open `http://localhost:8080/TaskManager/`.

If Eclipse reports a Java compiler level mismatch, set Project > Properties > Java Compiler to 17 or newer and ensure the installed JDK is selected.

## API endpoints
Base URL: `/TaskManager/api/tasks`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/tasks` | List tasks |
| GET | `/api/tasks?search=java` | Search by title |
| GET | `/api/tasks?status=Pending` | Filter by status |
| GET | `/api/tasks?priority=High` | Filter by priority |
| GET | `/api/tasks/{id}` | Retrieve one task |
| POST | `/api/tasks` | Create task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |

### JSON example for POST/PUT
```json
{
  "title": "Prepare for interview",
  "description": "Revise Java and SQL",
  "status": "Pending",
  "priority": "High",
  "dueDate": "2026-12-07"
}
```

Allowed statuses: `Pending`, `In Progress`, `Completed`.
Allowed priorities: `Low`, `Medium`, `High`.

## Important notes
- Database connection defaults are in `DBUtil.java`; change the password before running locally.
- The app uses Jakarta Servlet (`jakarta.servlet.*`), so use Tomcat 10.1, not Tomcat 9.
- The project requires internet once to download Maven dependencies.
- The dashboard counts are calculated from the currently returned filtered list.
- Test all features locally before submitting. Add your own screenshots and explain the code in your own words.
