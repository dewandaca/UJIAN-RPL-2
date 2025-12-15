package ujian.repository;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import ujian.entity.Task;

import java.util.List;

/**
 * Implementasi TaskRepository menggunakan Hibernate
 */
@Repository
public class TaskRepositoryImpl implements TaskRepository {

    private final SessionFactory sessionFactory;

    @Autowired
    public TaskRepositoryImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public Task save(Task task) {
        getCurrentSession().save(task);
        return task;
    }

    @Override
    public Task update(Task task) {
        getCurrentSession().update(task);
        return task;
    }

    @Override
    public void delete(Long id) {
        Task task = findById(id);
        if (task != null) {
            getCurrentSession().delete(task);
        }
    }

    @Override
    public Task findById(Long id) {
        return getCurrentSession().get(Task.class, id);
    }

    @Override
    public List<Task> findAll() {
        Query<Task> query = getCurrentSession().createQuery("FROM Task ORDER BY id", Task.class);
        return query.getResultList();
    }

    @Override
    public List<Task> findByQuadrant(Boolean isUrgent, Boolean isImportant) {
        Query<Task> query = getCurrentSession().createQuery(
                "FROM Task WHERE isUrgent = :urgent AND isImportant = :important ORDER BY id", 
                Task.class);
        query.setParameter("urgent", isUrgent);
        query.setParameter("important", isImportant);
        return query.getResultList();
    }
}
