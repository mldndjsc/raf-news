package org.raflab.backendprojekat.resources;

import org.raflab.backendprojekat.model.User;
import org.raflab.backendprojekat.service.NewsService;
import org.raflab.backendprojekat.service.ReactionService;
import org.raflab.backendprojekat.service.UserService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;

@Path("/news")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NewsResource {

    private static final String SESSION_COOKIE = "raf_news_user";

    @Inject
    private NewsService newsService;

    @Inject
    private UserService userService;

    @Inject
    private ReactionService reactionService;

    // -------------------------------------------------------------------------
    // Javni endpointi (platforma za citanje)
    // -------------------------------------------------------------------------

    // GET /news?page=1 - sve vesti paginirano (CMS tabela)
    @GET
    public Response findAll(@QueryParam("page") @DefaultValue("1") int page,
                            @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();

        PageResponse<NewsResponse> result = newsService.findAll(page);
        return Response.ok(result).build();
    }

    // GET /news/latest - 10 najnovijih (pocetna stranica platforme)
    @GET
    @Path("/latest")
    public Response findLatest() {
        List<NewsResponse> result = newsService.findLatest();
        return Response.ok(result).build();
    }

    // GET /news/most-read - 10 najcitanijih u poslednjih 30 dana
    @GET
    @Path("/most-read")
    public Response findMostRead() {
        List<NewsResponse> result = newsService.findMostRead();
        return Response.ok(result).build();
    }

    // GET /news/most-reacted - 3 vesti sa najvise reakcija (sidebar)
    @GET
    @Path("/most-reacted")
    public Response findMostReacted() {
        List<NewsResponse> result = newsService.findMostReacted();
        return Response.ok(result).build();
    }

    // GET /news/search?query=...&page=1 - pretraga po naslovu i tekstu
    @GET
    @Path("/search")
    public Response search(@QueryParam("query") String query,
                           @QueryParam("page") @DefaultValue("1") int page) {
        if (query == null || query.trim().isEmpty()) {
            return badRequest("Parametar 'query' je obavezan");
        }
        PageResponse<NewsResponse> result = newsService.search(query.trim(), page);
        return Response.ok(result).build();
    }

    // GET /news/by-category/{categoryId}?page=1 - vesti po kategoriji
    @GET
    @Path("/by-category/{categoryId}")
    public Response findByCategory(@PathParam("categoryId") Long categoryId,
                                   @QueryParam("page") @DefaultValue("1") int page) {
        PageResponse<NewsResponse> result = newsService.findByCategory(categoryId, page);
        return Response.ok(result).build();
    }

    // GET /news/by-tag/{tagId}?page=1 - vesti po tagu
    @GET
    @Path("/by-tag/{tagId}")
    public Response findByTag(@PathParam("tagId") Long tagId,
                              @QueryParam("page") @DefaultValue("1") int page) {
        PageResponse<NewsResponse> result = newsService.findByTag(tagId, page);
        return Response.ok(result).build();
    }

    // GET /news/{id} - detalj vesti + belezi posjetu po sessionId
    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id,
                             @Context HttpServletRequest httpRequest) {
        try {
            NewsResponse news = newsService.findById(id);

            // Beleži posetu na osnovu session ID
            String sessionId = httpRequest.getSession(true).getId();
            reactionService.recordVisit(id, sessionId);

            return Response.ok(news).build();
        } catch (IllegalArgumentException e) {
            return notFound(e.getMessage());
        }
    }

    // GET /news/{id}/related - do 3 srodne vesti po tagovima
    @GET
    @Path("/{id}/related")
    public Response findRelated(@PathParam("id") Long id) {
        List<NewsResponse> result = newsService.findRelated(id);
        return Response.ok(result).build();
    }

    // -------------------------------------------------------------------------
    // CMS endpointi (zahtevaju autentifikaciju)
    // -------------------------------------------------------------------------

    @POST
    public Response create(@Valid NewsRequest request,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isActive()) return forbidden();

        try {
            return Response.status(Response.Status.CREATED)
                    .entity(newsService.create(request))
                    .build();
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id,
                           @Valid NewsRequest request,
                           @CookieParam(SESSION_COOKIE) Cookie sessionCookie) {
        User currentUser = resolveUser(sessionCookie);
        if (currentUser == null) return unauthorized();
        if (!currentUser.isActive()) return forbidden();

        try {
            return Response.ok(newsService.update(id, request, currentUser)).build();
        } catch (SecurityException e) {
            return forbidden();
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
            newsService.delete(id, currentUser);
            return Response.noContent().build();
        } catch (SecurityException e) {
            return forbidden();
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

