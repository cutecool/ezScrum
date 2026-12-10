package ntut.csie.ezScrum.web.support;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Proxy;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class JspClasspathListenerTest {

	@Rule
	public TemporaryFolder tempFolder = new TemporaryFolder();

	@Test
	public void testDecodesPathsWithSpacesAndPlusSigns() throws Exception {
		File root = tempFolder.newFolder("Program Files", "ezScrum 1.8+test");
		File classesDir = new File(root, "WebContent/WEB-INF/classes");
		File libDir = new File(root, "WebContent/WEB-INF/lib");
		assertTrue(classesDir.mkdirs());
		assertTrue(libDir.mkdirs());
		File strutsJar = new File(libDir, "struts.jar");
		assertTrue(strutsJar.createNewFile());

		Map<String, Object> attrs = new HashMap<>();
		attrs.put(JspClasspathListener.JSP_CLASSPATH_ATTR,
				strutsJar.toURI().toURL().getFile());

		ServletContext context = (ServletContext) Proxy.newProxyInstance(
				ServletContext.class.getClassLoader(),
				new Class<?>[] { ServletContext.class },
				(proxy, method, args) -> {
					switch (method.getName()) {
						case "getRealPath":
							String rel = (String) args[0];
							if ("/WEB-INF/classes".equals(rel)) {
								return classesDir.getAbsolutePath();
							}
							if ("/WEB-INF/lib".equals(rel)) {
								return libDir.getAbsolutePath();
							}
							return null;
						case "getAttribute":
							return attrs.get(args[0]);
						case "setAttribute":
							attrs.put((String) args[0], args[1]);
							return null;
						default:
							return null;
					}
				});

		URLClassLoader cl = new URLClassLoader(new URL[] {
				classesDir.toURI().toURL(),
				strutsJar.toURI().toURL()
		}, null);
		try {
			String cp = JspClasspathListener.buildDecodedClasspath(context, cl);
			assertTrue("Expected decoded classes dir in classpath: " + cp,
					cp.contains(classesDir.getAbsolutePath()));
			assertTrue("Expected decoded jar in classpath: " + cp,
					cp.contains(strutsJar.getAbsolutePath()));
			assertTrue("Expected '+' to be preserved in path: " + cp,
					cp.contains("ezScrum 1.8+test"));
			assertFalse("Classpath must not contain %20: " + cp, cp.contains("%20"));

			ClassLoader prev = Thread.currentThread().getContextClassLoader();
			try {
				Thread.currentThread().setContextClassLoader(cl);
				new JspClasspathListener().contextInitialized(new ServletContextEvent(context));
			} finally {
				Thread.currentThread().setContextClassLoader(prev);
			}
			String attrValue = (String) attrs.get(JspClasspathListener.JSP_CLASSPATH_ATTR);
			assertTrue(attrValue.contains(strutsJar.getAbsolutePath()));
			assertFalse(attrValue.contains("%20"));
		} finally {
			cl.close();
		}
	}
}
