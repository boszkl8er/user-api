package com.example.demo.repository;

import com.example.demo.model.User;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

// ponytail: in-memory store per requirement; data lost on restart, swap for JPA when a DB is needed
@Repository
public class UserRepository {
	private final Map<Long, User> users = new ConcurrentHashMap<>();
	private final AtomicLong nextId = new AtomicLong(1);

	public UserRepository() {
		save(new User(null, "Leanne Graham", "Bret", "Sincere@april.biz",
				"1-770-736-8031 x56442", "hildegard.org"));
		save(new User(null, "Ervin Howell", "Antonette", "Shanna@melissa.tv",
				"010-692-6593 x09125", "anastasia.net"));
		save(new User(null, "Clementine Bauch", "Samantha", "Nathan@yesenia.net",
				"1-463-123-4447", "ramiro.info"));
	}

	public List<User> findAll() {
		return users.values().stream().sorted((a, b) -> a.id().compareTo(b.id())).toList();
	}

	public Optional<User> findById(Long id) {
		return Optional.ofNullable(users.get(id));
	}

	public final User save(User user) {
		User stored = user.id() == null ? user.withId(nextId.getAndIncrement()) : user;
		users.put(stored.id(), stored);
		return stored;
	}

	public void deleteById(Long id) {
		users.remove(id);
	}
}
