package org.raflab.backendprojekat.resources;

import org.raflab.backendprojekat.dtos.request.LoginRequest;
import org.raflab.backendprojekat.dtos.response.UserResponse;
import org.raflab.backendprojekat.service.UserService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.NewCookie;
import javax.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResources {

    private static final String SESSION_COOKIE = "raf_news_user";

    @Inject
    private UserService userService;

    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        try {
            UserResponse user = userService.login(request);

            // Koristimo JWT-like vrednost: userId upisujemo u cookie
            // Za produkciju - zameniti pravim JWT tokenom
            NewCookie cookie = new NewCookie(
                    SESSION_COOKIE,
                    String.valueOf(user.getId()),
                    "/",
                    null,
                    "RAF News Session",
                    -1,     // Session cookie - traje dok je browser otvoren
                    false
            );

            return Response.ok(user).cookie(cookie).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        }
    }

    @POST
    @Path("/logout")
    public Response logout() {
        // Brisemo cookie postavljanjem max-age=0
        NewCookie expiredCookie = new NewCookie(
                SESSION_COOKIE,
                "",
                "/",
                null,
                "logout",
                0,
                false
        );
        return Response.ok().cookie(expiredCookie).build();
    }

    // Inner klasa za greske - moze da se izvuce u poseban fajl
    public static class ErrorResponse {
        private String message;
        public ErrorResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}
