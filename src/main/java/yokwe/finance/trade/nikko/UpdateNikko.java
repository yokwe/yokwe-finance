package yokwe.finance.trade.nikko;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.TreeSet;
import java.util.stream.Collectors;

import yokwe.finance.trade.ConverterBase;
import yokwe.finance.trade.type.Trade;
import yokwe.util.UnexpectedException;
import yokwe.util.update.UpdateBase;

public class UpdateNikko extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static void main(String[] args) {
		logger.info("START");

		var self = new UpdateNikko();
		self.update();

		logger.info("STOP");
	}

	@Override
	public void update() {
        var list = buildTrade();
        logger.info("save  {}  {}", list.size(), StorageNikko.TradeNikko.getFile());
        StorageNikko.TradeNikko.save(list);

        var set = StorageNikko.TradeHistoryNikko.getList().stream().collect(Collectors.toCollection(TreeSet::new));
        logger.info("load  {}  {}", set.size(), StorageNikko.TradeHistoryNikko.getFile());

        set.addAll(list);

        logger.info("save  {}  {}", set.size(), StorageNikko.TradeHistoryNikko.getFile());
        StorageNikko.TradeHistoryNikko.save(set);
	}

	private ArrayList<Trade> buildTrade() {
		var downloads = Paths.get(System.getProperty("user.home"), "Downloads");
		logger.info("downloads  {}", downloads);

		var list = new ArrayList<Trade>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(downloads)) {
            for(Path path: stream) {
//            	logger.info("path  {}", path.toString());
                for(var cv: converters) {
                	list.addAll(cv.convert(path));
                }
           }
        } catch (IOException e) {
			String exceptionName = e.getClass().getSimpleName();
			logger.error("{} {}", exceptionName, e);
			throw new UnexpectedException(exceptionName, e);
		}

        return list;
	}


	static ConverterBase[] converters = {
		new Torireki()
	};
}
