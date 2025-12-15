package ujian.entity;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * Entity Task untuk Matriks Eisenhower
 * Menyimpan data tugas dengan klasifikasi urgent dan important
 */
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(name = "is_urgent", nullable = false)
    private Boolean isUrgent = false;

    @Column(name = "is_important", nullable = false)
    private Boolean isImportant = false;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.TODO;

    // Default Constructor
    public Task() {
    }

    // Constructor dengan parameter
    public Task(String title, String description, Boolean isUrgent, Boolean isImportant) {
        this.title = title;
        this.description = description;
        this.isUrgent = isUrgent;
        this.isImportant = isImportant;
        this.status = TaskStatus.TODO;
    }

    // Full Constructor
    public Task(String title, String description, Boolean isUrgent, Boolean isImportant, 
                LocalDate dueDate, TaskStatus status) {
        this.title = title;
        this.description = description;
        this.isUrgent = isUrgent;
        this.isImportant = isImportant;
        this.dueDate = dueDate;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsUrgent() {
        return isUrgent;
    }

    public void setIsUrgent(Boolean urgent) {
        isUrgent = urgent;
    }

    public Boolean getIsImportant() {
        return isImportant;
    }

    public void setIsImportant(Boolean important) {
        isImportant = important;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    /**
     * Mengembalikan nama kuadran berdasarkan nilai urgent dan important
     * @return String nama kuadran
     */
    public String getQuadrantName() {
        if (isUrgent && isImportant) {
            return "Kuadran 1: LAKUKAN";
        } else if (!isUrgent && isImportant) {
            return "Kuadran 2: JADWALKAN";
        } else if (isUrgent && !isImportant) {
            return "Kuadran 3: DELEGASIKAN";
        } else {
            return "Kuadran 4: HAPUS";
        }
    }

    /**
     * Mengembalikan nomor kuadran (1-4)
     * @return int nomor kuadran
     */
    public int getQuadrantNumber() {
        if (isUrgent && isImportant) return 1;
        if (!isUrgent && isImportant) return 2;
        if (isUrgent && !isImportant) return 3;
        return 4;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", isUrgent=" + isUrgent +
                ", isImportant=" + isImportant +
                ", status=" + status +
                '}';
    }
}
