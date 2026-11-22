package com.rkg.medicinereminder.feature_family.data.remote

import com.google.gson.Gson
import com.rkg.medicinereminder.core.network.NetworkModule
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Type
import javax.inject.Singleton

private object UnitConverterFactory : Converter.Factory() {
    override fun responseBodyConverter(
        type: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<ResponseBody, *>? {
        return if (type == Unit::class.java) {
            Converter<ResponseBody, Unit> { value ->
                value.use {
                    it.string()
                    Unit
                }
            }
        } else null
    }
}

@Module
@InstallIn(SingletonComponent::class)
object FamilyNetworkModule {

    @Provides
    @Singleton
    fun provideFamilyApiService(
        baseClient: OkHttpClient,
        gson: Gson,
        authInterceptor: AuthInterceptor
    ): FamilyApiService {
        val client = baseClient.newBuilder().addInterceptor(authInterceptor).build()
        return Retrofit.Builder()
            .baseUrl(NetworkModule.BASE_URL)
            .client(client)
            .addConverterFactory(UnitConverterFactory)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(FamilyApiService::class.java)
    }
}