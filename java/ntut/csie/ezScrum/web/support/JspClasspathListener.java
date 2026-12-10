package ntut.csie.ezScrum.web.support;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Pattern;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * Ensures Jasper's {@code org.apache.catalina.jsp_classpath} attribute contains
 * decoded filesystem paths so JSP compilation succeeds even when the
 * installation directory contains spaces (e.g., {@code C:\Program Files\ezScrum})
 * or other URL-encoded characters.
 */
public class JspClasspathListener implements ServletContextListener {
	static final String JSP_CLASSPATH_ATTR = "org.apache.catalina.jsp_classpath";

	@Override
	public void contextInitialized(ServletContextEvent event) {
		ServletContext context = event.getServletContext();
		if (context == null) {
			return;
		}
		String decodedClasspath = buildDecodedClasspath(
				context, Thread.currentThread().getContextClassLoader());
		if (!decodedClasspath.isEmpty()) {
			context.setAttribute(JSP_CLASSPATH_ATTR, decodedClasspath);
		}
	}

	@Override
	public void contextDestroyed(ServletContextEvent event) {
		// no-op
	}

	static String buildDecodedClasspath(ServletContext context, ClassLoader classLoader) {
		Set<String> entries = new LinkedHashSet<>();

		addIfExists(entries, context.getRealPath("/WEB-INF/classes"));
		addJarsInDirectory(entries, context.getRealPath("/WEB-INF/lib"));

		if (classLoader instanceof URLClassLoader) {
			URL[] urls = ((URLClassLoader) classLoader).getURLs();
			if (urls != null) {
				for (URL url : urls) {
					addIfExists(entries, decodeFileUrl(url));
				}
			}
		}

		Object existing = context.getAttribute(JSP_CLASSPATH_ATTR);
		if (existing instanceof String && !((String) existing).trim().isEmpty()) {
			String[] tokens = ((String) existing).split(Pattern.quote(File.pathSeparator));
			for (String token : tokens) {
				String decoded = decodePathEntry(token);
				if (decoded != null && !decoded.isEmpty()) {
					entries.add(decoded);
				}
			}
		}

		StringBuilder sb = new StringBuilder();
		for (String entry : entries) {
			if (sb.length() > 0) {
				sb.append(File.pathSeparatorChar);
			}
			sb.append(entry);
		}
		return sb.toString();
	}

	static String decodeFileUrl(URL url) {
		if (url == null || !"file".equalsIgnoreCase(url.getProtocol())) {
			return null;
		}
		try {
			return new File(url.toURI()).getAbsolutePath();
		} catch (URISyntaxException | IllegalArgumentException e) {
			return decodePathEntry(url.getPath());
		}
	}

	static String decodePathEntry(String rawPath) {
		if (rawPath == null) {
			return null;
		}
		String trimmed = rawPath.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		if (trimmed.indexOf('%') >= 0) {
			try {
				trimmed = URLDecoder.decode(trimmed.replace("+", "%2B"), "UTF-8");
			} catch (UnsupportedEncodingException | IllegalArgumentException ignored) {
				// keep original if not valid percent-encoding
			}
		}
		if (trimmed.length() >= 3 && trimmed.charAt(0) == '/'
				&& Character.isLetter(trimmed.charAt(1)) && trimmed.charAt(2) == ':') {
			trimmed = trimmed.substring(1);
		}
		return new File(trimmed).getAbsolutePath();
	}

	private static void addJarsInDirectory(Set<String> entries, String libDirPath) {
		if (libDirPath == null || libDirPath.trim().isEmpty()) {
			return;
		}
		File libDir = new File(libDirPath);
		if (!libDir.isDirectory()) {
			return;
		}
		File[] files = libDir.listFiles();
		if (files == null) {
			return;
		}
		Arrays.sort(files);
		for (File file : files) {
			if (file.isFile() && file.getName().toLowerCase().endsWith(".jar")) {
				entries.add(file.getAbsolutePath());
			}
		}
	}

	private static void addIfExists(Set<String> entries, String path) {
		if (path == null || path.trim().isEmpty()) {
			return;
		}
		File file = new File(path);
		if (file.exists()) {
			entries.add(file.getAbsolutePath());
		}
	}
}
