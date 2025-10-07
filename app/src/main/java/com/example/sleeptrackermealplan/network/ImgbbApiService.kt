package com.example.sleeptrackermealplan.network

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

data class ImgbbResponse(
    @SerializedName("data") val data: ImgbbData,
    @SerializedName("success") val success: Boolean
)

data class ImgbbData(
    @SerializedName("url") val url: String
)

interface ImgbbApiService {
    @Multipart
    @POST("1/upload")
    suspend fun uploadImage(
        @Part("key") key: RequestBody,
        @Part image: MultipartBody.Part
    ): Response<ImgbbResponse>
}

object RetrofitInstance {
    val api: ImgbbApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.imgbb.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ImgbbApiService::class.java)
    }
}
