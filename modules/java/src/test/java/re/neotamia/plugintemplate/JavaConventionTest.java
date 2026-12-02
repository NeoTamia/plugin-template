package re.neotamia.plugintemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Guards the Java test classpath of the convention: {@code plugintemplate-java} has to bring JUnit,
 * so a Java module can declare a {@code @Test} without adding a test framework of its own.
 *
 * <p>It lives in the {@code :modules} project, the only one that applies {@code plugintemplate-java}
 * and nothing else, on purpose: {@code modules/core} applies {@code plugintemplate-kotlin}, whose
 * {@code kotlin("test")} brings JUnit on its own and would hide a Java convention that forgets it.
 */
class JavaConventionTest {
    @Test
    void junitIsOnTheJavaTestClasspath() {
        assertEquals("re.neotamia.plugintemplate", JavaConventionTest.class.getPackageName());
    }
}
