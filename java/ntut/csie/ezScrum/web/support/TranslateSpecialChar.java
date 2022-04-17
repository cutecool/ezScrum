package ntut.csie.ezScrum.web.support;

public class TranslateSpecialChar {
	/*
	 * replace: CharSequence target to CharSequence replacement replaceAll: String
	 * "regex" to String replacement
	 */

	private TranslateSpecialChar() {
	}

	public static String TranslateDBChar(String tagName) {
		if (tagName != null) {
			if (tagName.contains("\\")) {
				tagName = tagName.replace("\\", "\\\\");
			}

			if (tagName.contains("'")) {
				tagName = tagName.replace("'", "\\\\\'");
			}
		}
		return tagName;
	}

	public static String translateXMLChar(String tagName) {
		if (tagName != null) {
			if (tagName.contains("&")) {
				tagName = tagName.replace("&", "&amp;");
			}

			if (tagName.contains("\"")) {
				tagName = tagName.replace("\"", "&quot;");
			}

			if (tagName.contains("'")) {
				tagName = tagName.replace("'", "&apos;");
			}

			if (tagName.contains("<")) {
				tagName = tagName.replace("<", "&lt;");
			}

			if (tagName.contains(">")) {
				tagName = tagName.replace(">", "&gt;");
			}
		}
		return tagName;
	}

	public static String translateJSONChar(String tagName) {
		if (tagName != null) {

			if (tagName.contains("\\")) {
				tagName = tagName.replace("\\", "\\\\");
			}

			if (tagName.contains("\"")) {
				tagName = tagName.replace("\"", "\\\"");
			}

			if (tagName.contains("\r")) {
				tagName = tagName.replace("\r", "\\\\r");
			}

			if (tagName.contains("\n")) {
				tagName = tagName.replace("\n", "\\\\n");
			}

			if (tagName.contains("<")) {
				tagName = tagName.replace("<", "&lt;");
			}

			if (tagName.contains(">")) {
				tagName = tagName.replace(">", "&gt;");
			}
		}
		return tagName;
	}

	public static String HandleNullString(String str) {
		if (str.equals("") || str.equals("0") || str.equals("-1")) {
			return "None";
		}

		return str;
	}
}
