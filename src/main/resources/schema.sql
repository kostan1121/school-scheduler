CREATE TABLE IF NOT EXISTS school_classes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    student_count INT NOT NULL,
    CONSTRAINT chk_school_classes_student_count CHECK (student_count > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS classrooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    number VARCHAR(30) NOT NULL UNIQUE,
    capacity INT NOT NULL,
    specification VARCHAR(255) NOT NULL,
    CONSTRAINT chk_classrooms_capacity CHECK (capacity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    required_hours INT NOT NULL,
    CONSTRAINT chk_subjects_required_hours CHECK (required_hours > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS teachers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(180) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    email VARCHAR(120) NOT NULL,
    CONSTRAINT uq_teachers_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS teacher_subjects (
    teacher_id INT NOT NULL,
    subject_id INT NOT NULL,
    PRIMARY KEY (teacher_id, subject_id),
    CONSTRAINT fk_teacher_subjects_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_teacher_subjects_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS schedule_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    class_id INT NOT NULL,
    lesson_date DATE NOT NULL,
    lesson_number INT NOT NULL,
    subject_id INT NOT NULL,
    teacher_id INT NOT NULL,
    classroom_id INT NOT NULL,
    CONSTRAINT chk_schedule_lesson_number CHECK (lesson_number BETWEEN 1 AND 12),
    CONSTRAINT fk_schedule_class
        FOREIGN KEY (class_id) REFERENCES school_classes(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedule_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedule_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_schedule_classroom
        FOREIGN KEY (classroom_id) REFERENCES classrooms(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT uq_schedule_class_slot UNIQUE (class_id, lesson_date, lesson_number),
    CONSTRAINT uq_schedule_teacher_slot UNIQUE (teacher_id, lesson_date, lesson_number),
    CONSTRAINT uq_schedule_classroom_slot UNIQUE (classroom_id, lesson_date, lesson_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
