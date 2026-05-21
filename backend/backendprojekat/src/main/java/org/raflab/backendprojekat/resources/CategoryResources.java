package org.raflab.backendprojekat.resources;

import org.raflab.backendprojekat.dtos.request.CategoryRequest;
import org.raflab.backendprojekat.dtos.response.CategoryResponse;
import org.raflab.backendprojekat.dtos.response.PageResponse;
import org.raflab.backendprojekat.model.User;
import org.raflab.backendprojekat.service.CategoryService;
import org.raflab.backendprojekat.service.UserService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResources {

    private static final String SESSION_COOKIE = "raf_news_user";

    @Inject
    private CategoryService categoryService;

    @Inject
    private UserService userService;

    // Javni endpoint - sve kategorije (za navigacioni meni platforme)
    @GET
    public Response findAll(@QueryParam("page") @DefaultValue("1") int page) {
        PageResponse<CategoryResponse> result = categoryService.findAll(page);
        return Response.ok(result).build();
    }

    @GET
    @Path("/by-name")
    public Response findByName(@QueryParam("name") String name) {
        if (name == null || name.trim().isEmpty()) {
            return badRequest("Parametar 'name' je obavezan");
        }
        try {
            return Response.ok(categoryService.findByName(name.trim())).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        try {
            return Response.ok(categoryService.findById(id)).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    // CMS endpointi - zahtevaju autentifikaciju
    @POST
    public Response create(@Valid CategoryRequest request,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isActive()) return forbidden();

        try {
            return Response.status(Response.Status.CREATED)
                    .entity(categoryService.create(request))
                    .build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id,
                           @Valid CategoryRequest request,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isActive()) return forbidden();

        try {
            return Response.ok(categoryService.update(id, request)).build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isActive()) return forbidden();

        try {
            categoryService.delete(id);
            return Response.noContent().build();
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
