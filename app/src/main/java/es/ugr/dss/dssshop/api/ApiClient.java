package es.ugr.dss.dssshop.api;

import es.ugr.dss.dssshop.BuildConfig;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.OkHttpClient;

import java.util.concurrent.TimeUnit;

public final class ApiClient {
    private static final ProductApi API = new Retrofit.Builder().baseUrl(BuildConfig.BASE_URL).client(new OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).followRedirects(false).followSslRedirects(false).build()).addConverterFactory(GsonConverterFactory.create()).build().create(ProductApi.class);

    public static ProductApi getProductApi() {
        return API;
    }
}
