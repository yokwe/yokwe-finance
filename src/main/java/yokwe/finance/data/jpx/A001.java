package yokwe.finance.data.jpx;

import java.util.stream.Collectors;

import yokwe.finance.data.jpx.UpdateStockInfoJPX.StockDetail;
import yokwe.util.FileUtil;
import yokwe.util.StringUtil;
import yokwe.util.json.JSON;

public class A001 {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static void main(String[] args) {
		logger.info("START");

		int countA = 0;
		int countB = 0;

		// FIXME compare name in stock list and stock detail
		var list = StorageJPX.StockCodeName.getList();
		for(var e: list) {
			var code = e.code;
			var name = e.name;

			var file = StorageJPX.StockDetailJSON.getFile(code);

			var string = FileUtil.read().file(file);
			var json = JSON.unmarshal(StockDetail.class, string);
			var dataList = json.section1.data.values().stream().collect(Collectors.toList());
			var data = dataList.getFirst();

			var name2 = StringUtil.toFullWidth(data.FLLN).replace("　　", "　");
			if (!name.equals(name2)) {
				logger.info("XX  {}  {}  {}", code, name, name2);
			}

			if (data.A_HISTDAYL.length() == 0) {
				countA++;
			} else {
				countB++;
			}
		}

		logger.info("counaA  {}", countA);
		logger.info("counaB  {}", countB);


		logger.info("STOP");
	}
}
