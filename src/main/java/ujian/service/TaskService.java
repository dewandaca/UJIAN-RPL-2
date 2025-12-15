package ujian.service;

import ujian.entity.Task;
import java.util.List;

/**
 * Interface Service Layer untuk logika bisnis Task
 */
public interface TaskService {
    
    /**
     * Membuat task baru
     * @param task Task yang akan dibuat
     * @return Task yang telah disimpan
     */
    Task createTask(Task task);
    
    /**
     * Mengupdate task yang sudah ada
     * @param task Task dengan data baru
     * @return Task yang telah diupdate
     */
    Task updateTask(Task task);
    
    /**
     * Menghapus task
     * @param id ID task yang akan dihapus
     */
    void deleteTask(Long id);
    
    /**
     * Mencari task berdasarkan ID
     * @param id ID task
     * @return Task jika ditemukan
     */
    Task getTaskById(Long id);
    
    /**
     * Mengambil semua task
     * @return List semua task
     */
    List<Task> getAllTasks();
    
    /**
     * Mengambil task Kuadran 1 (Urgent & Important) - LAKUKAN
     * @return List task kuadran 1
     */
    List<Task> getQuadrant1Tasks();
    
    /**
     * Mengambil task Kuadran 2 (Not Urgent & Important) - JADWALKAN
     * @return List task kuadran 2
     */
    List<Task> getQuadrant2Tasks();
    
    /**
     * Mengambil task Kuadran 3 (Urgent & Not Important) - DELEGASIKAN
     * @return List task kuadran 3
     */
    List<Task> getQuadrant3Tasks();
    
    /**
     * Mengambil task Kuadran 4 (Not Urgent & Not Important) - HAPUS
     * @return List task kuadran 4
     */
    List<Task> getQuadrant4Tasks();
    
    /**
     * Memindahkan task ke kuadran lain
     * @param taskId ID task
     * @param isUrgent status urgent baru
     * @param isImportant status important baru
     * @return Task yang telah dipindahkan
     */
    Task moveToQuadrant(Long taskId, Boolean isUrgent, Boolean isImportant);
}
