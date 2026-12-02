plugins {
    // Pure Java module. It carries no production code: it exists for the test that guards the Java
    // test classpath, which `plugintemplate-java` has to provide. `modules/core` cannot host it, as
    // it applies `plugintemplate-kotlin`, whose `kotlin("test")` brings JUnit on its own.
    `plugintemplate-java`
}
