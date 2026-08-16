package ru.hackathon.lottery;

import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import ru.hackathon.lottery.repository.*;
import ru.hackathon.lottery.service.*;
import java.util.List;

public class LotteryApplication {
    public static void main(String[] args) {
        String url = env("DB_URL", "jdbc:postgresql://db:5432/lottery");
        JdbcDatabase db = new JdbcDatabase(url, env("DB_USER", "lottery"), env("DB_PASSWORD", "lottery"));
        LotteryService service = new LotteryService(new JdbcDrawRepository(db), new JdbcTicketRepository(db), new RandomWinningNumberGenerator(), db);
        Javalin app = Javalin.create(config -> config.http.defaultContentType = "application/json");
        app.post("/draws", ctx -> ctx.status(HttpStatus.CREATED).json(service.createDraw()));
        app.get("/draws", ctx -> ctx.json(service.getActiveDraws()));
        app.post("/draws/{id}/tickets", ctx -> {
            TicketRequest request = ctx.bodyAsClass(TicketRequest.class);
            ctx.status(HttpStatus.CREATED).json(service.createTicket(id(ctx.pathParam("id")), request.userId(), request.numbers()));
        });
        app.post("/draws/{id}/complete", ctx -> ctx.json(service.completeDraw(id(ctx.pathParam("id")))));
        app.get("/tickets/{id}", ctx -> ctx.json(service.getTicket(id(ctx.pathParam("id")))));
        app.exception(ValidationException.class, (e, ctx) -> error(ctx, HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", e.getMessage()));
        app.exception(io.javalin.http.BadRequestResponse.class, (e, ctx) -> error(ctx, HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Invalid request body"));
        app.exception(NotFoundException.class, (e, ctx) -> error(ctx, HttpStatus.NOT_FOUND, "NOT_FOUND", e.getMessage()));
        app.exception(ConflictException.class, (e, ctx) -> error(ctx, HttpStatus.CONFLICT, "CONFLICT", e.getMessage()));
        app.exception(Exception.class, (e, ctx) -> error(ctx, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected server error"));
        app.start(Integer.parseInt(env("PORT", "8080")));
    }
    private static long id(String value) { try { return Long.parseLong(value); } catch (NumberFormatException e) { throw new ValidationException("Id must be a number"); } }
    private static String env(String name, String fallback) { String value = System.getenv(name); return value == null || value.isBlank() ? fallback : value; }
    private static void error(io.javalin.http.Context ctx, HttpStatus status, String code, String message) { ctx.status(status).json(new ErrorResponse(code, message)); }
    public record TicketRequest(String userId, List<Integer> numbers) { }
    public record ErrorResponse(String code, String message) { }
}
