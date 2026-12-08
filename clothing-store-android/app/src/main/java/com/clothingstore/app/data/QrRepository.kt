package com.clothingstore.app.data

class QrRepository(private val api: AuthApi) {

    suspend fun scan(ticket: String, device: String): QrScanResponse =
        unwrap { api.scan(ticket, QrScanRequest(device)) }

    suspend fun confirm(ticket: String) = unwrapUnit { api.confirm(ticket) }

    suspend fun cancel(ticket: String) = unwrapUnit { api.cancel(ticket) }
}
