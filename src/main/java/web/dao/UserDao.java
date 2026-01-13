package web.dao;

import web.model.User;

import java.util.List;

public interface UserDao {

    User create(User user);

    List<User> getAll();

    void update(Long id, User user);

    void delete(Long id);

    User getById(Long id);
}
