package ujian.repository;

import ujian.entity.Task;
import java.util.List;

/**
 * Interface Repository untuk operasi CRUD pada Task
 */
public interface TaskRepository {
    
    /**
     * Menyimpan task baru ke database
     * @param task Task yang akan disimpan
     * @return Task yang telah disimpan dengan ID
     */
    Task save(Task task);
    
    /**
     * Mengupdate task yang sudah ada
     * @param task Task dengan data yang diperbarui
     * @return Task yang telah diupdate
     */
    Task update(Task task);
    
    /**
     * Menghapus task berdasarkan ID
     * @param id ID task yang akan dihapus
     */
    void delete(Long id);
    
    /**
     * Mencari task berdasarkan ID
     * @param id ID task
     * @return Task jika ditemukan, null jika tidak
     */
    Task findById(Long id);
    
    /**
     * Mengambil semua task
     * @return List semua task
     */
    List<Task> findAll();
    
    /**
     * Mencari task berdasarkan kuadran (urgent dan important)
     * @param isUrgent status urgent
     * @param isImportant status important
     * @return List task dalam kuadran tertentu
     */
    List<Task> findByQuadrant(Boolean isUrgent, Boolean isImportant);
}
