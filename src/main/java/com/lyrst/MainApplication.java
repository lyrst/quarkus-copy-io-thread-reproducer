package com.lyrst;

import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.jandex.Main;

@QuarkusMain
@ApplicationScoped
public class MainApplication implements QuarkusApplication {

    private final MainService mainService;

    @Inject
    public MainApplication(MainService mainService) {
        this.mainService = mainService;
    }

    @Override
    public int run(String... args) {
        this.mainService.doWork();
        return 0;
    }
}
