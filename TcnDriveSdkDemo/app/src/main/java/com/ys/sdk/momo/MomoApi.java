package com.ys.sdk.momo;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Retrofit interface for MoMo v2 create payment.
 */
public interface MomoApi {

    @POST("v2/gateway/api/create")
    Call<MomoCreateResponse> create(@Body MomoCreateRequest body);
}
