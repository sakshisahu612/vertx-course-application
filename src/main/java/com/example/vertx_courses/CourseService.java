package com.example.vertx_courses;

import io.vertx.core.json.JsonObject;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class CourseService {
  private Map<Long, JsonObject> courses = new HashMap<>();
  private AtomicLong idCounter = new AtomicLong(1);

  public JsonObject createCourse(JsonObject body) {
    Long id = idCounter.getAndIncrement();
    body.put("id", id);
    courses.put(id, body);
    return body;
  } public Map<Long, JsonObject> getAllCourses() {
    return courses;
  }

  public JsonObject getCourse(Long id) {
    return courses.get(id);
  }

  public JsonObject updateCourse(Long id, JsonObject body) {
    JsonObject existing = courses.get(id);
    if (existing == null) return null;

    existing.put("title", body.getString("title"));
    existing.put("instructor", body.getString("instructor"));
    existing.put("duration", body.getInteger("duration"));

    return existing;
  }

  public boolean deleteCourse(Long id) {
    return courses.remove(id) != null;
  }
}
