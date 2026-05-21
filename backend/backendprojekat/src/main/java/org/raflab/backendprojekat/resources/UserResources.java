package org.raflab.backendprojekat.resources;

import org.raflab.backendprojekat.dtos.request.UserRequest;
import org.raflab.backendprojekat.dtos.response.PageResponse;
import org.raflab.backendprojekat.dtos.response.UserResponse;
import org.raflab.backendprojekat.model.User;
import org.raflab.backendprojekat.service.UserService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResources {

    private static final String SESSION_COOKIE = "raf_news_user";

    @Inject
    private UserService userService;

    @GET
    public Response findAll(@QueryParam("page") @DefaultValue("1") int page,
                            @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        PageResponse<UserResponse> result = userService.findAll(page);
        return Response.ok(result).build();
    }

    @GET
    @Path("/by-email")
    public Response findByEmail(@QueryParam("email") String email,
                                @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        if (email == null || email.trim().isEmpty()) {
            return badRequest("Parametar 'email' je obavezan");
        }

        try {
            return Response.ok(userService.findByEmail(email.trim())).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id,
                             @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        try {
            return Response.ok(userService.findById(id)).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    @POST
    public Response create(@Valid UserRequest request,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        try {
            return Response.status(Response.Status.CREATED)
                    .entity(userService.create(request))
                    .build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id,
                           @Valid UserRequest request,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        try {
            return Response.ok(userService.update(id, request)).build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    @PUT
    @Path("/{id}/status")
    public Response updateStatus(@PathParam("id") Long id,
                                 @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isAdmin()) return forbidden();

        try {
            return Response.ok(userService.updateStatus(id)).build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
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
