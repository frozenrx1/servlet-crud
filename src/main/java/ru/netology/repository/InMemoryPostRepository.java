package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryPostRepository implements PostRepository {
  private final ConcurrentMap<Long, Post> posts = new ConcurrentHashMap<>();
  private final AtomicLong idGenerator = new AtomicLong();

  @Override
  public List<Post> all() {
    return posts.values().stream()
        .map(this::copy)
        .sorted(Comparator.comparingLong(Post::getId))
        .collect(Collectors.toList());
  }

  @Override
  public Optional<Post> getById(long id) {
    return Optional.ofNullable(posts.get(id)).map(this::copy);
  }

  @Override
  public Post save(Post post) {
    if (post.getId() == 0) {
      final var saved = new Post(idGenerator.incrementAndGet(), post.getContent());
      posts.put(saved.getId(), saved);
      return copy(saved);
    }

    final var updated = posts.computeIfPresent(post.getId(),
        (id, ignored) -> new Post(id, post.getContent()));
    if (updated == null) {
      throw new NotFoundException("Post with id " + post.getId() + " not found");
    }
    return copy(updated);
  }

  @Override
  public void removeById(long id) {
    if (posts.remove(id) == null) {
      throw new NotFoundException("Post with id " + id + " not found");
    }
  }

  private Post copy(Post post) {
    return new Post(post.getId(), post.getContent());
  }
}
