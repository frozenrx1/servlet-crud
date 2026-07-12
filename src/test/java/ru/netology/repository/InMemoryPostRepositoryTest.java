package ru.netology.repository;

import org.junit.jupiter.api.Test;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;

import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryPostRepositoryTest {
  @Test
  void createsAndUpdatesPosts() {
    final var repository = new InMemoryPostRepository();

    final var created = repository.save(new Post(0, "First post"));
    final var updated = repository.save(new Post(created.getId(), "Updated post"));

    assertEquals(1, created.getId());
    assertEquals("Updated post", updated.getContent());
    assertEquals("Updated post", repository.getById(created.getId()).orElseThrow().getContent());
  }

  @Test
  void doesNotUpdateMissingPost() {
    final var repository = new InMemoryPostRepository();

    assertThrows(NotFoundException.class, () -> repository.save(new Post(1, "Missing")));
  }

  @Test
  void createsPostsConcurrently() throws Exception {
    final var repository = new InMemoryPostRepository();
    final var executor = Executors.newFixedThreadPool(8);
    final var tasks = IntStream.range(0, 100)
        .<Callable<Post>>mapToObj(index -> () -> repository.save(new Post(0, "Post " + index)))
        .toList();

    executor.invokeAll(tasks);
    executor.shutdown();

    assertEquals(100, repository.all().size());
    assertEquals(100, repository.all().get(99).getId());
  }
}
