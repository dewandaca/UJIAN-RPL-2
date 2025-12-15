package ujian.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ujian.entity.Task;
import ujian.repository.TaskRepository;

import java.util.List;

/**
 * Implementasi Service Layer untuk logika bisnis Task
 * Menggunakan @Transactional untuk manajemen transaksi
 */
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public Task createTask(Task task) {
        validateTask(task);
        return taskRepository.save(task);
    }

    @Override
    @Transactional
    public Task updateTask(Task task) {
        validateTask(task);
        if (task.getId() == null) {
            throw new IllegalArgumentException("Task ID tidak boleh null untuk update");
        }
        return taskRepository.update(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Task ID tidak boleh null");
        }
        taskRepository.delete(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Task getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getQuadrant1Tasks() {
        // Kuadran 1: Urgent & Important - LAKUKAN
        return taskRepository.findByQuadrant(true, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getQuadrant2Tasks() {
        // Kuadran 2: Not Urgent & Important - JADWALKAN
        return taskRepository.findByQuadrant(false, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getQuadrant3Tasks() {
        // Kuadran 3: Urgent & Not Important - DELEGASIKAN
        return taskRepository.findByQuadrant(true, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getQuadrant4Tasks() {
        // Kuadran 4: Not Urgent & Not Important - HAPUS
        return taskRepository.findByQuadrant(false, false);
    }

    @Override
    @Transactional
    public Task moveToQuadrant(Long taskId, Boolean isUrgent, Boolean isImportant) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task dengan ID " + taskId + " tidak ditemukan");
        }
        task.setIsUrgent(isUrgent);
        task.setIsImportant(isImportant);
        return taskRepository.update(task);
    }

    /**
     * Validasi task sebelum disimpan
     * @param task Task yang akan divalidasi
     */
    private void validateTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task tidak boleh null");
        }
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Judul task tidak boleh kosong");
        }
        if (task.getIsUrgent() == null) {
            task.setIsUrgent(false);
        }
        if (task.getIsImportant() == null) {
            task.setIsImportant(false);
        }
    }
}
