package yokwe.finance.fund.jp;

import java.math.RoundingMode;
import java.util.stream.Collectors;

import yokwe.finance.data.jita.StorageJITA;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.Makefile;
import yokwe.util.update.UpdateBase;

public class UpdateFundDivPrice extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	protected static Makefile MAKEFILE = Makefile.builder().
		input(StorageJITA.FundInfoJITA, StorageJITA.FundDiv, StorageJITA.FundPrice).
		output(StorageFundJP.FundDiv, StorageFundJP.FundPrice, StorageFundJP.FundNAV, StorageFundJP.FundUnit).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		update_mix();
	}

	public void update_mix() {
		var fundInfoList = StorageJITA.FundInfoJITA.getList();
		logger.info("fundInfoList  {}", fundInfoList.size());

		int count  = 0;

		for(var fundInfo: fundInfoList) {
			if ((count++ % 500) == 0) {
				logger.info("{}", count - 1);
			} else {
//				logger.info("{}", e.code);
			}

			var isinCode  = fundInfo.isinCode;

			var divList   = StorageJITA.FundDiv.getList(isinCode);

			var priceNavList = StorageJITA.FundPrice.getList(isinCode);
			var priceList = priceNavList.stream().map(o -> new DailyValue(o.date, o.price)).collect(Collectors.toList());
			var navList   = priceNavList.stream().map(o -> new DailyValue(o.date, o.nav)).collect(Collectors.toList());
			// FIXME value in unitList is not normalized with fund factor
			var unitList  = priceNavList.stream().map(o -> new DailyValue(o.date, o.nav.divide(o.price, 0, RoundingMode.HALF_EVEN))).collect(Collectors.toList());

			StorageFundJP.FundDiv.  save(isinCode, divList);
			StorageFundJP.FundPrice.save(isinCode, priceList);
			StorageFundJP.FundNAV.  save(isinCode, navList);
			StorageFundJP.FundUnit. save(isinCode, unitList);
		}

		StorageFundJP.FundDiv.touch();
		StorageFundJP.FundPrice.touch();
		StorageFundJP.FundNAV.touch();
		StorageFundJP.FundUnit.touch();
	}
}