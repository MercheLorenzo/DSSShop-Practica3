package es.ugr.dss.dssshop.api;

import java.util.*;

import retrofit2.Call;
import retrofit2.http.*;
import es.ugr.dss.dssshop.model.*;

public interface ProductApi {
    @GET("api/products")
    Call<List<Product>> getProducts();

    @GET("api/stores")
    Call<List<Store>> getStores();

    @GET("api/admin/me")
    Call<Map<String, String>> admin(@Header("Authorization") String auth);

    @POST("api/products")
    Call<Product> add(@Header("Authorization") String auth, @Body Product product);

    @PUT("api/products/{id}")
    Call<Product> update(@Header("Authorization") String auth, @Path("id") long id, @Body Product product);

    @DELETE("api/products/{id}")
    Call<Void> delete(@Header("Authorization") String auth, @Path("id") long id);

    @POST("api/orders")
    Call<Receipt> order(@Header("Authorization") String auth, @Body OrderRequest order);
}
