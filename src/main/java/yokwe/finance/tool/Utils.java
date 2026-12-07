package yokwe.finance.tool;

import java.util.ArrayList;

import yokwe.util.Makefile;

public class Utils {
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static String toAntTarget(Makefile makefile) {

		var names = makefile.clazz.getTypeName().replace("yokwe.finance.", "").toLowerCase().split("\\.");
		var lastIndex = names.length - 1;

		var list = new ArrayList<String>(names.length);

		for(int i = 0; i < names.length; i++) {
			var name = names[i];

			if (i == lastIndex) {
				list.add(toHyphenName(name));
			} else {
				list.add(name);
			}
		}

		return String.join("-", list);
	}
	private static String toHyphenName(String name) {
		var buffer = new StringBuffer();

		for(;;) {
			var found = false;
			for(var token: tokens) {
				if (name.startsWith(token)) {
					if (!buffer.isEmpty()) {
						buffer.append("-");
					}
					buffer.append(token);
					name = name.substring(token.length());
					found = true;
					break;
				}
			}
			if (!found) {
				if (!buffer.isEmpty()) {
					buffer.append("-");
				}
				buffer.append(name);
				name = "";
			}
			if (name.isEmpty()) {
				break;
			}
		}

		return buffer.toString();
	}


	private static String[] tokens = {
		"update", "stock", "info", "fund", "div", "price", "nisa", "etf", "etn", "infra",
		"kessan", "reit", "code", "name", "detail", "json", "list", "ohlcv", "value", "jreit",
		"trading", "jpx", "jp", "us", "company", "all", "fx", "rate", "intra", "day", "report",
		"score", "quotes", "stats", "trade", "webpage", "prestia", "marketmaker",
		"history", "day", "week", "month"
	};

	public static String toMakeGroup(Makefile makefile) {
		return makefile.clazz.getPackageName().replace("yokwe.finance.", "").replace(".", "-");
	}
}
