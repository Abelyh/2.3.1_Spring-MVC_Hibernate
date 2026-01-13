package web.dao;

import jakarta.persistence.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import web.model.User;
import java.util.List;

@Repository
public class UserDaoImpl implements UserDao {

    @PersistenceContext
    private EntityManager manager;

    @Override
    @Transactional
    public User create(User user) {
        manager.persist(user);
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAll() {
        return manager.createQuery("From User", User.class).getResultList();
    }


    @Override
    @Transactional(readOnly = true)
    public User getById(Long id) {
        return manager.find(User.class, id);
    }

    @Override
    @Transactional
    public void update(Long id, User updateUser) {
        updateUser.setId(id);
        manager.merge(updateUser);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = manager.find(User.class, id);
        if (user != null) {
            manager.remove(user);
        }
    }

}
