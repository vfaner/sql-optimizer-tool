package com.qqmu.muopt.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 启动时打印配置库的实际存储位置，便于排查「换了启动方式 / 工作目录后配置不见了」：
 * H2 文件路径相对于进程工作目录解析，IDEA 运行、java -jar 在不同目录启动会各建一份库，
 * 可用环境变量 APP_DATA_DIR 固定为绝对路径。
 */
@Slf4j
@Component
public class StartupInfoLogger implements ApplicationRunner {

    @Value("${app.data.dir:./data}")
    private String dataDir;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${app.crypto.password:}")
    private String cryptoPassword;

    @Value("${app.crypto.salt:}")
    private String cryptoSalt;

    /** 与 application.yml 中的兜底值保持一致：命中说明部署者没覆盖，加密形同虚设 */
    private static final String DEFAULT_CRYPTO_PASSWORD = "sql-optimizer-default-key-change-me";
    private static final String DEFAULT_CRYPTO_SALT = "7d2f91a4c6b80e3f";

    @Override
    public void run(ApplicationArguments args) {
        String absDir = new File(dataDir).getAbsolutePath();
        log.info("配置库位置: {}（JDBC: {}）。数据源与 AI 模型配置保存在此，重启不丢；"
                + "如需固定位置请设置环境变量 APP_DATA_DIR", absDir, datasourceUrl);

        if (DEFAULT_CRYPTO_PASSWORD.equals(cryptoPassword) || DEFAULT_CRYPTO_SALT.equals(cryptoSalt)) {
            log.warn("正在使用源码内置的默认加密口令/盐值（随源码公开可知）：已保存的数据源密码与 AI Key "
                    + "静态加密形同虚设。生产环境务必通过环境变量 APP_CRYPTO_PASSWORD / APP_CRYPTO_SALT 覆盖；"
                    + "已有数据是用当前口令加密的，更换前请重新录入敏感配置");
        }
    }
}
