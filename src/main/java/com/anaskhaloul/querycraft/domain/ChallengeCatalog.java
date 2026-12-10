package com.anaskhaloul.querycraft.domain;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class ChallengeCatalog {
    private final List<Challenge> challenges;
    public ChallengeCatalog() {
        List<Challenge> items=new ArrayList<>();
        items.add(new Challenge("select-starter",1,"Meet the team","Foundations","Starter",5,
            "Show the first name, last name, role and salary for every employee. Sort the highest salary first.","SELECT · ORDER BY",Challenge.tables("employees"),
            "SELECT first_name, last_name, job_title, salary\nFROM employees","Add the requested columns, then order by salary in descending order.",
            "SELECT first_name, last_name, job_title, salary FROM employees ORDER BY salary DESC"));
        items.add(new Challenge("where-clause",2,"Find senior earners","Foundations","Starter",6,
            "Find employees earning at least 15,000. Show their name, role and salary, with the newest hire first.","WHERE · comparison · sorting",Challenge.tables("employees"),
            "SELECT first_name, last_name, job_title, salary\nFROM employees\nWHERE salary >= 15000","Filter on salary, then sort by hire_date from newest to oldest.",
            "SELECT first_name, last_name, job_title, salary FROM employees WHERE salary >= 15000 ORDER BY hire_date DESC"));
        items.add(new Challenge("department-join",3,"Put names to teams","Joins","Starter",8,
            "List each employee with the name of their department. Sort by department, then employee last name.","INNER JOIN · table aliases",Challenge.tables("employees","departments"),
            "SELECT e.first_name, e.last_name, d.department_name\nFROM employees e\nJOIN departments d ON e.department_id = d.department_id","Match department_id in employees with department_id in departments.",
            "SELECT e.first_name, e.last_name, d.department_name FROM employees e JOIN departments d ON e.department_id = d.department_id ORDER BY d.department_name, e.last_name"));
        items.add(new Challenge("team-snapshot",4,"A team snapshot","Aggregates","Intermediate",9,
            "For every department, show its name, number of employees and average salary (rounded to 2 decimals). Sort by average salary, highest first.","COUNT · AVG · GROUP BY",Challenge.tables("employees","departments"),
            "SELECT d.department_name, COUNT(*) AS team_size,\n       ROUND(AVG(e.salary), 2) AS average_salary\nFROM departments d\nJOIN employees e ON e.department_id = d.department_id\nGROUP BY d.department_name","Group employee rows by department before calculating COUNT and AVG.",
            "SELECT d.department_name, COUNT(*) AS team_size, ROUND(AVG(e.salary), 2) AS average_salary FROM departments d JOIN employees e ON e.department_id = d.department_id GROUP BY d.department_name ORDER BY average_salary DESC"));
        items.add(new Challenge("project-load",5,"Where the hours go","Joins","Intermediate",10,
            "Show project name, employee full name and weekly hours for every assignment. Sort by project, then hours from high to low.","Three-table JOIN · concatenation",Challenge.tables("assignments","employees","projects"),
            "SELECT p.project_name, e.first_name, e.last_name, a.hours_per_week\nFROM assignments a\nJOIN employees e ON e.employee_id = a.employee_id\nJOIN projects p ON p.project_id = a.project_id","Start from assignments; join employees and projects through their IDs.",
            "SELECT p.project_name, e.first_name, e.last_name, a.hours_per_week FROM assignments a JOIN employees e ON e.employee_id = a.employee_id JOIN projects p ON p.project_id = a.project_id ORDER BY p.project_name, a.hours_per_week DESC"));
        items.add(new Challenge("budget-check",6,"Departments with momentum","Aggregates","Intermediate",10,
            "Find departments with at least 3 employees. Show department name and headcount, largest teams first; break ties alphabetically.","GROUP BY · HAVING",Challenge.tables("employees","departments"),
            "SELECT d.department_name, COUNT(*) AS headcount\nFROM employees e\nJOIN departments d ON d.department_id = e.department_id\nGROUP BY d.department_name","HAVING filters groups after GROUP BY; WHERE filters individual rows.",
            "SELECT d.department_name, COUNT(*) AS headcount FROM employees e JOIN departments d ON d.department_id = e.department_id GROUP BY d.department_name HAVING COUNT(*) >= 3 ORDER BY headcount DESC, d.department_name ASC"));
        items.add(new Challenge("manager-map",7,"Build the reporting map","Joins","Intermediate",11,
            "For each employee who has a manager, show the employee name and their manager's name. Sort by manager, then employee.","Self join · LEFT/INNER JOIN",Challenge.tables("employees"),
            "SELECT e.first_name AS employee, m.first_name AS manager\nFROM employees e\nJOIN employees m ON e.manager_id = m.employee_id","Join employees to itself: e.manager_id points to m.employee_id.",
            "SELECT e.first_name AS employee, m.first_name AS manager FROM employees e JOIN employees m ON e.manager_id = m.employee_id ORDER BY manager, employee"));
        items.add(new Challenge("above-average",8,"Above the company average","Subqueries","Advanced",12,
            "Find employees whose salary is above the company-wide average. Show name, salary and the average, highest salary first.","Scalar subquery · AVG",Challenge.tables("employees"),
            "SELECT first_name, last_name, salary,\n       (SELECT ROUND(AVG(salary), 2) FROM employees) AS company_average\nFROM employees\nWHERE salary > (SELECT AVG(salary) FROM employees)","Use a scalar subquery to calculate the average once for each comparison.",
            "SELECT first_name, last_name, salary, (SELECT ROUND(AVG(salary), 2) FROM employees) AS company_average FROM employees WHERE salary > (SELECT AVG(salary) FROM employees) ORDER BY salary DESC"));
        items.add(new Challenge("department-rank",9,"Rank pay within each team","Window functions","Advanced",14,
            "Rank employees by salary inside each department. Show employee name, department and rank; highest-paid employees get rank 1.","ROW_NUMBER · PARTITION BY",Challenge.tables("employees","departments"),
            "SELECT e.first_name, e.last_name, d.department_name,\n       ROW_NUMBER() OVER (PARTITION BY d.department_name ORDER BY e.salary DESC) AS pay_rank\nFROM employees e\nJOIN departments d ON d.department_id = e.department_id","PARTITION BY restarts the ranking for each department.",
            "SELECT e.first_name, e.last_name, d.department_name, ROW_NUMBER() OVER (PARTITION BY d.department_name ORDER BY e.salary DESC) AS pay_rank FROM employees e JOIN departments d ON d.department_id = e.department_id ORDER BY d.department_name, pay_rank"));
        this.challenges=Collections.unmodifiableList(items);
    }
    public List<Challenge> all(){return challenges;}
    public Optional<Challenge> find(String id){return challenges.stream().filter(c->c.getId().equals(id)).findFirst();}
}
