package com.lyrst;

import io.quarkus.rest.client.reactive.Url;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.io.InputStream;

@Path("/photos")
@RegisterRestClient
public interface RestClientFoo {

    @GET
    @ClientHeaderParam(name = "header-from-properties", value = "foo")
    @Produces("application/zip")
    Response getById();
}
