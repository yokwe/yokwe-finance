#
#
#

DATA_PATH      := $(shell jq <data/storage.json -r '.path')
FINANCE_PATH   := $(DATA_PATH)finance


.PHONY: all build check-finance-path


all: check-finance-path
	@echo "DATA_PATH                 $(DATA_PATH)"
	@echo "FINANCE_PATH              $(FINANCE_PATH)"

check-finance-path:
#	@echo "DATA_PATH_FILE  !$(DATA_PATH_FILE)!"
#	@echo "DATA_PATH       !$(DATA_PATH)!"
	@if [ ! -d $(FINANCE_PATH) ]; then \
		echo "FINANCE_PATH  no directory  !$(FINANCE_PATH)!" ; \
		exit 1 ; \
	fi

update-crontab:
	crontab data/crontab


check-temp-file: check-finance-path
	find .. $(FINANCE_PATH) -regex '.*/\.DS.*'           -print
	find .. $(FINANCE_PATH) -regex '.*/\.[^a-zA-Z0-9].*' -print

delete-temp-file: check-finance-path
	find .. $(FINANCE_PATH) -regex '.*/\.DS.*'           -delete
	find .. $(FINANCE_PATH) -regex '.*/\.[^a-zA-Z0-9].*' -delete


#
# common task
#

log-start:
	@date +'%F %T LOG START $(LOG_TITLE)'

log-stop:
	@date +'%F %T LOG STOP  $(LOG_TITLE)'

log-time:
	@date +'%F %T LOG TIME'

# maintenance of save and log

#
# finance/save
#
maintain-save-file: check-finance-path
	find $(FINANCE_PATH)/save   -mtime +7d -print -delete
	find $(FINANCE_PATH)/report -mtime +7d -print -delete

maintain-log-file: check-finance-path
	@date +'%F %T TAR START'
	tar cfz $(FINANCE_PATH)/save/log_$$(date +%Y%m%d).taz tmp/*.log
	@date +'%F %T TAR STOP'
	echo -n >tmp/yokwe-finance.log
	echo -n >tmp/cron.log

save-all: check-finance-path make-tar rsync-to-Backup2T

make-tar: check-finance-path
	@date +'%F %T TAR START'
	cd $(FINANCE_PATH); tar cfz save/brokerage_$$(date +%Y%m%d).taz    brokerage
	cd $(FINANCE_PATH); tar cfz save/data_$$(date +%Y%m%d).taz         data
	cd $(FINANCE_PATH); tar cfz save/fund_$$(date +%Y%m%d).taz         fund
	cd $(FINANCE_PATH); tar cfz save/stock_$$(date +%Y%m%d).taz        stock
	cd $(FINANCE_PATH); tar cfz save/trade_$$(date +%Y%m%d).taz        trade
	@date +'%F %T TAR STOP'

rsync-to-Backup2T:
	@date +'%F %T RSYNC START'
	rsync -ah --delete /Volumes/SanDisk2T/* /Volumes/Backup2T/
	@date +'%F %T RSYNC STOP'


#
# tools
#
generate-makefile:
	ant generate-makefile

generate-dot:
	ant generate-dot
	dot -Kdot -Tpdf tmp/dot/a.dot >tmp/dot/a.pdf

tmp/dot/a.pdf: tmp/dot/a.dot
	dot -Kdot -Tpdf tmp/dot/a.dot >tmp/dot/a.pdf


#
# build full-build
#
build:
	( cd ../yokwe-util; make build )
	mvn ant:ant install
	
full-build:
	( cd ../yokwe-util; make full-build )
	mvn clean ant:ant install

#
# primary targets
#
update-all:
#	make -f tmp/update-all.make update-all
	( make -f tmp/update-all.make -n update-all ) | tee tmp/update-all.bash | cat -n
	( make -f tmp/update-all.make    update-all )

update-all-debug:
#	make -f tmp/update-all.make -n update-all
	( make -f tmp/update-all.make -n update-all ) | cat -n

update-report-jp:
	( make -f tmp/update-all.make -n update-report-stock-jp update-report-fund-jp update-report-etf ) | tee tmp/update-all.bash | cat -n
	( make -f tmp/update-all.make    update-report-stock-jp update-report-fund-jp update-report-etf )
	
update-report-us:
	( make -f tmp/update-all.make -n update-report-stock-us ) | tee tmp/update-all.bash | cat -n
	( make -f tmp/update-all.make    update-report-stock-us )
	

update-data-jp: \
	update-data-jpx \
	update-data-jita \
	update-data-moneybu \
	update-brokerage
	make update-report-jp

update-data-us: \
	update-us-exchange \
	update-quotes \
	update-rakuten-us
	make update-report-us

update-quotes:
	ant stock-us-update-quotes

update-fx:
	ant data-mizuho-update-fx-rate


#
# secondary targets
#

update-data-jpx:
	ant \
	data-jpx-update-stock-list \
	data-jpx-update-etf \
	data-jpx-update-etn data-jpx-update-infra \
	data-jpx-update-reit \
	data-jpx-update-stock-intra-json \
	data-jpx-update-marketmaker \
	data-jpx-update-price-history-day \
	data-jpx-update-price-history-week

update-data-jita:
	ant \
	data-jita-update-fund-info \
	data-jita-update-fund-div-price 

update-data-moneybu:
	ant \
	data-moneybu-update-stock-list \
	data-moneybu-update-stock-info

update-us-exchange:
	ant \
	data-bats-update-stock-code-name \
	data-nasdaq-update-stock-code-name \
	data-nyse-update-stock-code-name

update-brokerage:
	ant \
	brokerage-click-update-trading-fund-jp \
	brokerage-nikko-update-trading-fund-jp \
	brokerage-prestia-update-trading-fund-prestia \
	brokerage-rakuten-update-trading-fund-jp \
	brokerage-rakuten-update-trading-stock-us \
	brokerage-sony-update-trading-fund-jp \
	brokerage-smtb-update-trading-fund-jp


update-data-mizuho:
	ant data-mizuho-update-fx-rate
