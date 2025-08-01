package com.lyrst;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class MainService {

    private final RestClientFoo restClientFoo;

   @Inject
    public MainService(@RestClient RestClientFoo restClientFoo) {
        this.restClientFoo = restClientFoo;
    }

    public void doWork() {
        restClientFoo.getById();
    }
}
