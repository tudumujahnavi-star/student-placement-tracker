-- Creating the database manually
CREATE DATABASE IF NOT EXISTS placement_db;
USE placement_db;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(255) UNIQUE,
            password VARCHAR(255),
                role VARCHAR(50)
                );

                -- 2. Students Table
                CREATE TABLE IF NOT EXISTS students (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                        user_id INT,
                            name VARCHAR(255),
                                roll_number VARCHAR(100),
                                    branch VARCHAR(100),
                                        batch_year VARCHAR(10),
                                            cgpa DOUBLE,
                                                email VARCHAR(255),
                                                    phone VARCHAR(20),
                                                        placed VARCHAR(10),
                                                            FOREIGN KEY(user_id) REFERENCES users(id)
                                                            );

                                                            -- 3. Jobs Table
                                                            CREATE TABLE IF NOT EXISTS jobs (
                                                                id INT AUTO_INCREMENT PRIMARY KEY,
                                                                    company_name VARCHAR(255),
                                                                        job_role VARCHAR(255),
                                                                            salary VARCHAR(100),
                                                                                location VARCHAR(255),
                                                                                    min_cgpa DOUBLE,
                                                                                        branches VARCHAR(255),
                                                                                            interview_process TEXT,
                                                                                                interview_date VARCHAR(100),
                                                                                                    mode VARCHAR(100),
                                                                                                        description TEXT
                                                                                                        );

                                                                                                        -- 4. Applications Table
                                                                                                        CREATE TABLE IF NOT EXISTS applications (
                                                                                                            id INT AUTO_INCREMENT PRIMARY KEY,
                                                                                                                student_id INT,
                                                                                                                    job_id INT,
                                                                                                                        status VARCHAR(50),
                                                                                                                            FOREIGN KEY(student_id) REFERENCES users(id),
                                                                                                                                FOREIGN KEY(job_id) REFERENCES jobs(id)
                                                                                                                                );

                                                                                                                                -- Insert Default Administrator
                                                                                                                                INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin', 'ADMIN');
