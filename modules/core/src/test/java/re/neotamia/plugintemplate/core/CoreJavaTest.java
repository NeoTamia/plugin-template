package re.neotamia.plugintemplate.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Guards the Java test classpath of the convention: `plugintemplate-java` has to bring JUnit, so a
 * module can declare a {@code @Test} in Java without adding a test framework of its own.
 */
class CoreJavaTest {
    @Test
    void junitIsOnTheJavaTestClasspath() {
        assertEquals("re.neotamia.plugintemplate.core", CoreJavaTest.class.getPackageName());
    }
}
