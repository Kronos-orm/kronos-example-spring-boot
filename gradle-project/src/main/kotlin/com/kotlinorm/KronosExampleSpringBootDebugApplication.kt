package com.kotlinorm

import com.kotlinorm.beans.config.Naming
import com.kotlinorm.enums.KLoggerType
import com.kotlinorm.interfaces.KronosDataSourceWrapper
import com.kotlinorm.kronosSpringDemo.util.JsonResolverUtil
import com.kotlinorm.orm.ddl.schema
import com.kotlinorm.pojo.User
import jakarta.annotation.PostConstruct
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication(
	scanBasePackages = [
        "com.kotlinorm.util",
	        "com.kotlinorm.common",
	        "com.kotlinorm.api",
	        "com.kotlinorm.transaction",
		]
)
@EnableScheduling
class KronosSpringDemoApplication(
    private val wrapper: KronosDataSourceWrapper
) {
	@PostConstruct
    fun init() {
        KronosLoggerApp.detectLoggerImplementation()
        with(Kronos) {
            dataSource = { wrapper }
            naming.column = Naming.LINE_HUMP
            naming.table = Naming.LINE_HUMP
            logging.type = KLoggerType.SLF4J_LOGGER
            registerValueCodec(JsonResolverUtil.codec)
        }
    }
}

fun main(args: Array<String>) {
    runApplication<KronosSpringDemoApplication>(*args)
    sync()
}

fun sync() {
    Kronos.dataSource().schema.syncTable<User>()
}
