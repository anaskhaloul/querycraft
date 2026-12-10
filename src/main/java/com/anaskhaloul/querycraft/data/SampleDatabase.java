package com.anaskhaloul.querycraft.data;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.Arrays;

@Configuration
public class SampleDatabase {
    @Bean
    public CommandLineRunner initializeSampleDatabase(JdbcTemplate jdbc) {
        return args -> {
            jdbc.execute("CREATE TABLE departments (department_id INT PRIMARY KEY, department_name VARCHAR(80) NOT NULL, city VARCHAR(80) NOT NULL)");
            jdbc.execute("CREATE TABLE employees (employee_id INT PRIMARY KEY, first_name VARCHAR(50) NOT NULL, last_name VARCHAR(50) NOT NULL, job_title VARCHAR(80) NOT NULL, salary DECIMAL(10,2) NOT NULL, hire_date DATE NOT NULL, department_id INT NOT NULL, manager_id INT, FOREIGN KEY (department_id) REFERENCES departments(department_id), FOREIGN KEY (manager_id) REFERENCES employees(employee_id))");
            jdbc.execute("CREATE TABLE projects (project_id INT PRIMARY KEY, project_name VARCHAR(100) NOT NULL, budget DECIMAL(12,2) NOT NULL, department_id INT NOT NULL, FOREIGN KEY (department_id) REFERENCES departments(department_id))");
            jdbc.execute("CREATE TABLE assignments (employee_id INT NOT NULL, project_id INT NOT NULL, hours_per_week INT NOT NULL, PRIMARY KEY (employee_id, project_id), FOREIGN KEY (employee_id) REFERENCES employees(employee_id), FOREIGN KEY (project_id) REFERENCES projects(project_id))");

            jdbc.batchUpdate("INSERT INTO departments VALUES (?, ?, ?)", Arrays.asList(new Object[][] {
                {10,"Engineering","Casablanca"},{20,"Product","Rabat"},{30,"Design","Casablanca"},{40,"People","Tangier"},{50,"Research","Marrakesh"}
            }));
            Object[][] employees = {
                {1001,"Lina","Bennani","Engineering Manager",18500,"2020-03-16",10,null},
                {1002,"Youssef","Amrani","Backend Engineer",14500,"2021-06-07",10,1001},
                {1003,"Salma","Idrissi","Data Engineer",15800,"2020-11-02",10,1001},
                {1004,"Omar","Tazi","Frontend Engineer",13200,"2022-02-14",10,1001},
                {1005,"Maya","El Fassi","Product Manager",17200,"2019-09-23",20,null},
                {1006,"Adam","Lahlou","Product Analyst",11900,"2022-08-01",20,1005},
                {1007,"Sara","Naciri","UX Designer",13800,"2021-01-18",30,null},
                {1008,"Rayan","Berrada","Product Designer",12600,"2023-04-03",30,1007},
                {1009,"Imane","Chraibi","People Partner",12100,"2020-07-27",40,null},
                {1010,"Mehdi","Alaoui","Research Scientist",16400,"2021-12-06",50,null},
                {1011,"Nour","Benjelloun","Research Analyst",12700,"2023-01-09",50,1010},
                {1012,"Karim","Fadili","Platform Engineer",15100,"2019-05-20",10,1001}
            };
            jdbc.batchUpdate("INSERT INTO employees VALUES (?, ?, ?, ?, ?, ?, ?, ?)", Arrays.asList(employees));
            jdbc.batchUpdate("INSERT INTO projects VALUES (?, ?, ?, ?)", Arrays.asList(new Object[][] {
                {201,"Atlas Platform",420000,10},{202,"Customer Insights",185000,50},{203,"Mobile Experience",260000,20},{204,"Design System",95000,30},{205,"People Portal",72000,40}
            }));
            jdbc.batchUpdate("INSERT INTO assignments VALUES (?, ?, ?)", Arrays.asList(new Object[][] {
                {1002,201,24},{1003,201,18},{1004,203,20},{1006,202,12},{1007,204,22},{1008,204,18},
                {1010,202,16},{1011,202,24},{1012,201,26},{1001,201,8},{1005,203,10},{1009,205,20},
                {1003,202,8},{1004,201,10},{1006,203,12},{1010,201,6},{1002,203,8},{1008,203,10}
            }));

            jdbc.execute("CREATE USER query_reader PASSWORD 'querycraft_reader'");
            jdbc.execute("GRANT SELECT ON departments TO query_reader");
            jdbc.execute("GRANT SELECT ON employees TO query_reader");
            jdbc.execute("GRANT SELECT ON projects TO query_reader");
            jdbc.execute("GRANT SELECT ON assignments TO query_reader");
        };
    }
}
