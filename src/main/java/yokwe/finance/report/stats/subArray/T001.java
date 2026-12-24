package yokwe.finance.report.stats.subArray;

public class T001 {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static void main(String[] args) {
		logger.info("START");

		testObject(new int[0]);
		testObject(new int[2]);

		logger.info("STOP");
	}

	static void testObject(Object object) {
		var clazz = object.getClass();
		logger.info("type  {}", clazz.getTypeName());

		if (clazz.isArray()) {

			logger.info("array length  {}", java.lang.reflect.Array.getLength(object));
			logger.info("array element {}", clazz.componentType().getTypeName());

			var elementType = clazz.componentType();
			var a = elementType.arrayType();
			logger.info("a  {}", a.getTypeName());

			logger.info("a  {}", a.equals(clazz));
		}

		for(var e: clazz.getFields()) {
			logger.info("field  {}  {}", e.getName(), e.getClass().getTypeName());
		}
	}
}
