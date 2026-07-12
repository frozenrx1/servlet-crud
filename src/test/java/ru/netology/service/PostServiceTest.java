package ru.netology.service;

import org.junit.jupiter.api.Test;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.repository.InMemoryPostRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostServiceTest {
  @Test
  void getsPostById() {
    final var service = new PostService(new InMemoryPostRepository());
    final var post = service.save(new Post(0, "Content"));

    assertEquals("Content", service.getById(post.getId()).getContent());
  }

  @Test
  void throwsWhenPostIsMissing() {
    final var service = new PostService(new InMemoryPostRepository());

    assertThrows(NotFoundException.class, () -> service.getById(1));
  }
}
