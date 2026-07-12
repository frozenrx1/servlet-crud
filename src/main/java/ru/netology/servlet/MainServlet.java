package ru.netology.servlet;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.netology.config.JavaConfig;
import ru.netology.controller.PostController;
import ru.netology.exception.NotFoundException;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

public class MainServlet extends HttpServlet {
  private static final String POSTS_PATH = "/api/posts";
  private static final Pattern POST_BY_ID_PATH = Pattern.compile("/api/posts/\\d+");
  private PostController controller;
  private AnnotationConfigApplicationContext context;

  @Override
  public void init() {
    context = new AnnotationConfigApplicationContext(JavaConfig.class);
    controller = context.getBean(PostController.class);
  }

  @Override
  public void destroy() {
    context.close();
  }

  @Override
  protected void service(HttpServletRequest request, HttpServletResponse response) throws IOException {
    try {
      final var path = request.getRequestURI().substring(request.getContextPath().length());
      final var method = request.getMethod();

      if ("GET".equals(method) && POSTS_PATH.equals(path)) {
        controller.all(response);
        return;
      }
      if ("POST".equals(method) && POSTS_PATH.equals(path)) {
        controller.save(request.getReader(), response);
        return;
      }
      if (POST_BY_ID_PATH.matcher(path).matches()) {
        final var id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
        if ("GET".equals(method)) {
          controller.getById(id, response);
          return;
        }
        if ("DELETE".equals(method)) {
          controller.removeById(id, response);
          return;
        }
      }
      response.setStatus(HttpServletResponse.SC_NOT_FOUND);
    } catch (NotFoundException exception) {
      response.setStatus(HttpServletResponse.SC_NOT_FOUND);
    } catch (IllegalArgumentException exception) {
      response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
    }
  }
}
