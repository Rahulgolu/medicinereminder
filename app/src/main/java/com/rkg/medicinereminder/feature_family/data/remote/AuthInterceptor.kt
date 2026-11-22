package com.rkg.medicinereminder.feature_family.data.remote

import com.rkg.medicinereminder.feature_family.data.local.FamilySessionStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val sessionStore: FamilySessionStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp interceptors run on a background thread, so a blocking read is safe here.
        val token = runBlocking { sessionStore.getSession()?.authToken }
        val request = if (token != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        } else chain.request()
        return chain.proceed(request)
    }
}