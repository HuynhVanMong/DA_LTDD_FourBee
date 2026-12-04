package vn.nhom

import io.ktor.server.application.*

fun Application.module() {
    configureSerialization()
    configureRouting()
}
