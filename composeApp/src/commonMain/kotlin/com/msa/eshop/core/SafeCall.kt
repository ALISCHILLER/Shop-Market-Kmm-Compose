package com.msa.eshop.core

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.bodyAsText
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private val errorJson = Json { ignoreUnknownKeys = true; isLenient = true }

suspend inline fun <T> safeCall(crossinline block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: ClientRequestException) {
        AppResult.Error(e.backendMessage() ?: "درخواست نامعتبر است (${e.response.status.value})", e)
    } catch (e: ServerResponseException) {
        AppResult.Error(e.backendMessage() ?: "خطای سرور (${e.response.status.value})؛ لطفاً دوباره تلاش کنید", e)
    } catch (e: RedirectResponseException) {
        AppResult.Error("پاسخ نامعتبر از سرور دریافت شد", e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        AppResult.Error("اتصال اینترنت یا سرور در دسترس نیست", e)
    } catch (e: Throwable) {
        AppResult.Error(e.message ?: "خطای پیش‌بینی‌نشده", e)
    }

suspend fun ResponseException.backendMessage(): String? = runCatching {
    val text = response.bodyAsText()
    val root = errorJson.parseToJsonElement(text).jsonObject
    root["message"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
}.getOrNull()
