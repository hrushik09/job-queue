package com.hrushi.jobqueue;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestBannerExtension implements BeforeEachCallback, AfterEachCallback {
    private static final Logger log = LoggerFactory.getLogger("TEST");
    private static final String LINE = "=".repeat(80);

    @Override
    public void beforeEach(ExtensionContext ctx) {
        log.info("\n\n{}\n>>> START  {}\n{}", LINE, name(ctx), LINE);
    }

    @Override
    public void afterEach(ExtensionContext ctx) {
        String result = ctx.getExecutionException().isPresent() ? "FAILED" : "PASSED";
        log.info("\n{}\n<<< {}  {}\n{}\n", LINE, result, name(ctx), LINE);
    }

    private String name(ExtensionContext ctx) {
        return ctx.getRequiredTestClass().getSimpleName() + " > " + ctx.getDisplayName();
    }
}
