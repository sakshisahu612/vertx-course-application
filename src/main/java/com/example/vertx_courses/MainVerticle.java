package com.example.vertx_courses;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.json.Json;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;


public class MainVerticle extends VerticleBase {

  public static void main(String[] args){
    Vertx vertx = Vertx.vertx();
    vertx.deployVerticle(new MainVerticle());
  }
  private CourseService courseService = new CourseService();

  //private Map<Long, JsonObject> courses = new HashMap<>();
  //private AtomicLong idCounter = new AtomicLong(1);

  @Override
  public Future<?> start() {

    Router router = Router.router(vertx);
    router.route().handler(BodyHandler.create());

    router.get("/hello").handler(ctx -> {
      ctx.response()
        .putHeader("content-type", "text/plain")
        .end("Hello from Vert.x!!");
    });

    router.get("/ping").handler(ctx->{
      ctx.response()
        .putHeader("content-type", "application/json")
        .end("{\"status\":\"ok\"}");
    });

    router.post("/echo").handler(ctx ->{
      String body = ctx.body().asString();
      ctx.response()
        .putHeader("content-type", "application/json")
        .end(body);
    });

    router.post("/courses").handler(ctx -> {
      /*JsonObject body = ctx.body().asJsonObject();
      Long id = idCounter.getAndIncrement();
      body.put("id", id);
      courses.put(id,body); */      // add to the courses Map

      JsonObject body = ctx.body().asJsonObject();
      JsonObject created = courseService.createCourse(body);

      ctx.response()
        .setStatusCode(201)
        .putHeader("content-type", "application/json")
        .end(created.encode());
    });

    router.get("/courses").handler(ctx -> {
      ctx.response()
        .putHeader("content-type", "application/json")
        //.end(courses.values().toString());
        .end(courseService.getAllCourses().values().toString());
    });

    // mew handler
    router.get("/courses/:id").handler((ctx->{
      String idParam = ctx.pathParam("id");
      Long id = Long.parseLong(idParam);
      //JsonObject course = courses.get(id);
      JsonObject course = courseService.getCourse(id);

      if (course == null) {
        ctx.response()
          .setStatusCode(404)
          .end("Course not found");
      } else {
        ctx.response()
          .putHeader("content-type", "application/json")
          .end(course.encode());
      }
    }));

    router.delete("/courses/:id").handler(ctx -> {
      Long id = Long.parseLong(ctx.pathParam("id"));
      //JsonObject removed = courses.remove(id);
      boolean deleted = courseService.deleteCourse(id);

      if(!deleted){
        ctx.response()
          .setStatusCode(404)
          .end("Course not Found...!!");
      }
      else{
        ctx.response()
          .setStatusCode(204)
          .end("Course deleted successfully..!!");
      }
    });

    router.put("/courses/:id").handler(ctx->{
      Long id = Long.parseLong(ctx.pathParam("id"));
      JsonObject body = ctx.body().asJsonObject();
      JsonObject updated = courseService.updateCourse(id, body);

      if (updated == null) {
        ctx.response()
          .setStatusCode(404)
          .end("Course not found");
      }

      //JsonObject body = ctx.body().asJsonObject();
      //existing.put("title", body.getString("title"));
      //existing.put("instructor", body.getString("instructor"));
      //existing.put("duration", body.getInteger("duration"));

      else{
        ctx.response()
          .putHeader("content-type", "application/json")
          .end(updated.encode());
      }
    });

    // simulating blocking of event loop thread -> Handler
    router.get("/slow").handler(ctx -> {
      try{
        Thread.sleep(15000);
      }
      catch(InterruptedException e){
        e.printStackTrace();
      }
      ctx.response().end("Finished after 6 seconds...");
    });

    router.get("/slowdown").handler(ctx -> {
      vertx.executeBlocking(() -> {
        try{
          Thread.sleep(7000);
        }
        catch(InterruptedException e){
          e.printStackTrace();
        }
        return "Finished after 7 seconds..";

      }).onSuccess(result -> {
        ctx.response().end(result.toString());
      });
    });


   return vertx.createHttpServer()
     .requestHandler(router)
     .listen(8888)
     .onSuccess(http->{
       System.out.println("HTTP server started on port 8888");
     });

  }
}
