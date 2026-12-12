package yokwe.finance.data.jpx;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import yokwe.util.Makefile;
import yokwe.util.json.JSON;
import yokwe.util.update.UpdateBase;

public class UpdatePriceHistoryIntra extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName, StorageJPX.PriceHistoryIntraJSON).
		output(StorageJPX.PriceHistoryIntraCSV).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		this.gracePeriod = Duration.ofHours(20);

		var codeList = StorageJPX.StockCodeName.getList().stream().map(o -> o.code).collect(Collectors.toList());
		logger.info("codeList {}", codeList.size());

		update(codeList);
	}

	void update(List<String> codeList) {
		logger.info("update    {}", codeList.size());

		var loadSaveJSON = StorageJPX.PriceHistoryIntraJSON;
		var loadSaveCSV  = StorageJPX.PriceHistoryIntraCSV;

		int count = 0;
		for(var code: codeList) {
			if ((++count % 500) == 1) {
				logger.info("{}  /  {}", count, codeList.size());
			} else {
//				logger.info("{}  /  {}", count, codeList.size());
			}

			var string = loadSaveJSON.load(code);
			if (string != null) {
				var priceHistory = JSON.unmarshal(JSONType.Intra.class, string);
				loadSaveCSV.save(code, priceHistory.toStockPriceIntraList());
			} else {
				logger.warn("load failed  {}", code);
			}
		}

		loadSaveCSV.touch();
	}
}
