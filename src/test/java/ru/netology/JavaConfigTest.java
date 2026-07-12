package ru.netology;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.config.JavaConfig;
import ru.netology.model.Post;
import ru.netology.service.PostService;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JavaConfigTest {
  @Test
  void createsConnectedBeans() {
    try (var context = new AnnotationConfigApplicationContext(JavaConfig.class)) {
      final var service = context.getBean(PostService.class);
      final var post = service.save(new Post(0, "Spring post"));

      assertEquals("Spring post", service.getById(post.getId()).getContent());
    }
  }
}
