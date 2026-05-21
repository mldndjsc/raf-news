package org.raflab.backendprojekat.resources;

import org.raflab.backendprojekat.dtos.request.CommentRequest;
import org.raflab.backendprojekat.dtos.request.ReactionRequest;
import org.raflab.backendprojekat.dtos.response.CommentResponse;
import org.raflab.backendprojekat.dtos.response.PageResponse;
import org.raflab.backendprojekat.dtos.response.ReactionResponse;
import org.raflab.backendprojekat.model.User;
import org.raflab.backendprojekat.service.CommentService;
import org.raflab.backendprojekat.service.ReactionService;
import org.raflab.backendprojekat.service.UserService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

@Path("/news/{newsId}/comments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CommentResource {

    private static final String SESSION_COOKIE = "raf_news_user";

    @Inject
    private CommentService commentService;

    @Inject
    private ReactionService reactionService;

    @Inject
    private UserService userService;

    // GET /news/{newsId}/comments?page=1 - komentari za vest
    @GET
    public Response findByNews(@PathParam("newsId") Long newsId,
                               @QueryParam("page") @DefaultValue("1") int page) {
        try {
            PageResponse<CommentResponse> result = commentService.findByNews(newsId, page);
            return Response.ok(result).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    // POST /news/{newsId}/comments - dodaj komentar (javno, bez login-a)
    @POST
    public Response create(@PathParam("newsId") Long newsId,
                           @Valid CommentRequest request) {
        try {
            CommentResponse comment = commentService.create(newsId, request);
            return Response.status(Response.Status.CREATED).entity(comment).build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    // DELETE /news/{newsId}/comments/{commentId} - brisanje komentara (samo admin)
    @DELETE
    @Path("/{commentId}")
    public Response delete(@PathParam("newsId") Long newsId,
                           @PathParam("commentId") Long commentId,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        try {
            commentService.delete(commentId);
            return Response.noContent().build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    // POST /news/{newsId}/comments/{commentId}/reactions - like/dislike komentara
    @POST
    @Path("/{commentId}/reactions")
    public Response react(@PathParam("newsId") Long newsId,
                          @PathParam("commentId") Long commentId,
                          @Valid ReactionRequest request,
                          @Context HttpServletRequest httpRequest) {
        String sessionId = httpRequest.getSession(true).getId();
        try {
            ReactionResponse response = reactionService.reactToComment(commentId, sessionId, request);
            return Response.ok(response).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    // GET /news/{newsId}/comments/{commentId}/reactions - broj reakcija komentara
    @GET
    @Path("/{commentId}/reactions")
    public Response getReactions(@PathParam("newsId") Long newsId,
                                 @PathParam("commentId") Long commentId,
                                 @Context HttpServletRequest httpRequest) {
        String sessionId = httpRequest.getSession(true).getId();
        try {
            ReactionResponse response = reactionService.getCommentReactions(commentId, sessionId);
            return Response.ok(response).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private User resolveUser(Cookie cookie) {
        if (cookie == null) return null;
        try {
            Long userId = Long.parseLong(cookie.getValue());
            return userService.findEntityById(userId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Response unauthorized() {
        return Response.status(Response.Status.UNAUTHORIZED)
                .entity(Map.of("message", "Niste prijavljeni"))
                .build();
    }

    private Response forbidden() {
        return Response.status(Response.Status.FORBIDDEN)
                .entity(Map.of("message", "Nemate dozvolu za ovu akciju"))
                .build();
    }

    private Response notFound(String message) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("message", message))
                .build();
    }

    private Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("message", message))
                .build();
    }
}
