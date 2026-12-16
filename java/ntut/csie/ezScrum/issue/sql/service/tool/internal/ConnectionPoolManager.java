package ntut.csie.ezScrum.issue.sql.service.tool.internal;

import java.beans.PropertyVetoException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mchange.v2.c3p0.ComboPooledDataSource;

public class ConnectionPoolManager {
	private static final Logger logger = LoggerFactory.getLogger(ConnectionPoolManager.class);
	private static volatile ConnectionPoolManager mInstance = null;
	private final Map<String, DataSource> mPoolMap;

	private ConnectionPoolManager() {
		mPoolMap = new ConcurrentHashMap<String, DataSource>();
	}

	public static ConnectionPoolManager getInstance() {
		if (mInstance == null) {
			synchronized (ConnectionPoolManager.class) {
				if (mInstance == null) {
					mInstance = new ConnectionPoolManager();
				}
			}
		}
		return mInstance;
	}

	public DataSource getConnectionPool(String driverClass, String url, String account, String password) {
		DataSource dataSource = mPoolMap.get(url);
		if (dataSource == null) {
			synchronized (this) {
				dataSource = mPoolMap.get(url);
				if (dataSource == null) {
					dataSource = createDataSource(driverClass, url, account, password);
				}
			}
		}
		return dataSource;
	}

	public void RemoveConnectionPool(String url) {
		DataSource removed = mPoolMap.remove(url);
		if (removed instanceof ComboPooledDataSource) {
			try {
				((ComboPooledDataSource) removed).close();
			} catch (Exception e) {
				logger.warn("Failed to close removed c3p0 DataSource for url={}: {}", url, e.getMessage());
			}
		}
	}

	private DataSource createDataSource(String driverClass, String url, String account, String password) {
		ComboPooledDataSource dataSource = new ComboPooledDataSource();
		try {
			dataSource.setDriverClass(driverClass);
			dataSource.setJdbcUrl(url);
			dataSource.setUser(account);
			dataSource.setPassword(password);

			dataSource.setMinPoolSize(5);
			dataSource.setMaxPoolSize(35);
			dataSource.setAcquireIncrement(3);
			dataSource.setMaxStatements(0);
			
			/** 最大允許的閒置時間(秒) */
			dataSource.setMaxIdleTime(300);
			/** 對閒置的連線進行Query測試設置(秒) */
			dataSource.setIdleConnectionTestPeriod(120);
			
			/** Checkin connection時不檢查連線是否有效 */
			dataSource.setTestConnectionOnCheckin(false);
			/** Checkout connection時不重複檢查（由 idleConnectionTestPeriod 定期驗證） */
			dataSource.setTestConnectionOnCheckout(false);
			/** 進行test時使用的 Query設定*/
			dataSource.setPreferredTestQuery("SELECT 1;");
			/** Connection的最大有效時數(秒)*/
			dataSource.setMaxConnectionAge(28800);
			/** Connection checkout 等待上限(毫秒) */
			dataSource.setCheckoutTimeout(30000);
		} catch (PropertyVetoException e) {
			logger.error("Failed to configure c3p0 DataSource for url={}", url, e);
		}
		mPoolMap.put(url, dataSource);
		return dataSource;
	}
}
