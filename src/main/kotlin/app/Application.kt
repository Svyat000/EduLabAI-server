package app

import di.AppContainer
import data.local.DatabaseConfig
import io.ktor.server.application.*
import io.ktor.server.netty.*

fun main(args: Array<String>) {
    EngineMain.main(args)
}

lateinit var appContainer: AppContainer

fun Application.module() {

    DatabaseConfig.init()

    appContainer = AppContainer()

    configureMonitoring()
    configureSecurity()
    configureSerialization()
    configureRouting()

    environment.monitor.subscribe(ApplicationStopping) {
        appContainer.dispose()
    }
}
